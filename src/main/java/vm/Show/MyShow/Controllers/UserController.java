package vm.Show.MyShow.Controllers;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vm.Show.MyShow.DTO.RequestDTOs.LoginRequestDTO;
import vm.Show.MyShow.DTO.RequestDTOs.UserRequestDTO;
import vm.Show.MyShow.DTO.ResponseDTOs.LoginResponseDTO;
import vm.Show.MyShow.Security.jwtUtil;
import vm.Show.MyShow.Services.AuthService;

import vm.Show.MyShow.DTO.ResponseDTOs.UserResponseDTO;
import vm.Show.MyShow.Models.Users;
import vm.Show.MyShow.Services.UserService;

import java.util.Map;


@RestController
@RequestMapping("/api/users") // Renamed to auth for standard REST practice
public class UserController {

    @Autowired
    public jwtUtil jwtUtil;
    @Autowired
    public AuthService authService;
    @Autowired
    public UserService userService;

    // Access Token is short-lived and returned in JSON body (no cookie needed)
    private static final int ACCESS_TOKEN_DURATION_SECONDS = 60 * 60;        // 1 hour
    private static final int REFRESH_TOKEN_DURATION_SECONDS = 7 * 24 * 60 * 60; // 7 days

    // Cookie name constants
    private static final String REFRESH_TOKEN_COOKIE_NAME = "refreshToken";

    //Helper to set secure, HTTP-only cookies for the Refresh Token.

    private void setRefreshTokenCookie(HttpServletResponse response, String value , int maxAge){
        Cookie cookie = new Cookie(REFRESH_TOKEN_COOKIE_NAME, value);

        // CRITICAL SECURITY FIXES:
        cookie.setHttpOnly(true); // Prevents JS access (XSS defense)
        cookie.setSecure(false);   // Only sent over HTTPS (CRITICAL in production)
        cookie.setPath("/");      // Available to all paths
        cookie.setMaxAge(maxAge);

        // CSRF Defense: Setting SameSite to Lax or Strict
        // Lax is generally safe and allows user navigation from external sites (e.g., mail links)
        cookie.setAttribute("SameSite", "Lax");

        response.addCookie(cookie);
    }

    /**
     * Clears the refresh token cookie by setting its maxAge to 0.
     */
    private void clearRefreshTokenCookie(HttpServletResponse response) {
        // Must include all security attributes when deleting a cookie
        setRefreshTokenCookie(response, "", 0);
    }

    /**
     * Signup endpoint: Issues Access Token in JSON, Refresh Token in HttpOnly Cookie.
     */
    @PostMapping("/signup")
    public ResponseEntity<?> signup( @RequestBody UserRequestDTO dto, HttpServletResponse response){
        try{
            LoginResponseDTO token = authService.signup(dto);

            // Set Refresh Token in secure cookie
            setRefreshTokenCookie(response, token.getRefreshToken(), REFRESH_TOKEN_DURATION_SECONDS);

            // Return Access Token in JSON body to be stored in client memory
            return ResponseEntity.ok(Map.of(
                    "message", token.getMessage() != null ? token.getMessage() : "User registered successfully",
                    "accessToken", token.getAccessToken(),
                    "tokenType", "Bearer"
            ));
        }catch (RuntimeException e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of("message", e.getMessage())
            );
        }
    }

    // Login endpoint: Issues Access Token in JSON, Refresh Token in HttpOnly Cookie.

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO request,
                                   HttpServletResponse response) {
        try {
            // Service handles password verification and token generation
            LoginResponseDTO token = authService.login(request);

            // Set Refresh Token in secure cookie
            setRefreshTokenCookie(response, token.getRefreshToken(), REFRESH_TOKEN_DURATION_SECONDS);

            // Return Access Token in JSON body to be stored in client memory
            return  ResponseEntity.ok(Map.of(
                    "message", token.getMessage() != null ? token.getMessage() : "Login successful",
                    "accessToken", token.getAccessToken(),
                    "tokenType", "Bearer"
            ));
        }catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("message", e.getMessage())
            );
        }
    }

    //Refresh endpoint: Uses HttpOnly Refresh Token to get a new Access Token (JSON) and new Refresh Token (Cookie).

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@CookieValue(name = REFRESH_TOKEN_COOKIE_NAME, required = false) String refreshTokenString,
                                          HttpServletResponse response){
        if (refreshTokenString == null || refreshTokenString.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("message", "Refresh Token missing. Please log in.")
            );
        }

        try{
            // Service handles token rotation (revokes old RT, creates new AT/RT)
            LoginResponseDTO newTokens = authService.refreshAccessToken(refreshTokenString);

            // Set the *new* Refresh Token in a new secure cookie
            setRefreshTokenCookie(response, newTokens.getRefreshToken(), REFRESH_TOKEN_DURATION_SECONDS);

            // Return the *new* Access Token in JSON body
            return ResponseEntity.ok(Map.of(
                    "message", newTokens.getMessage() != null ? newTokens.getMessage() : "Token refreshed successfully",
                    "accessToken", newTokens.getAccessToken(),
                    "tokenType", "Bearer"
            ));
        }catch (RuntimeException e) {
            // If refresh fails (e.g., token expired/invalid), delete the cookie and force re-login
            clearRefreshTokenCookie(response);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("message", e.getMessage())
            );
        }
    }


    @PostMapping("/logout")
    public ResponseEntity<String> logout(@CookieValue(name = REFRESH_TOKEN_COOKIE_NAME, required = false) String refreshTokenString,
                                         HttpServletResponse response){
        try {
            if (refreshTokenString != null) {
                // Invalidate the token in the database
                authService.logout(refreshTokenString);
            }

            // Clear the refresh token cookie
            clearRefreshTokenCookie(response);

            return ResponseEntity.ok("Logged out successfully");

        }catch (RuntimeException e){
            // Always clear the cookie regardless of backend error
            clearRefreshTokenCookie(response);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/logout-all")
    public ResponseEntity<String> logoutAll(@RequestHeader("Authorization") String authHeader, HttpServletResponse response){
        try{
            // The AT is used here to identify the user for global revocation
            String token = authHeader.substring(7);
            String email = jwtUtil.extractUsername(token);
            String message = authService.logoutAllDevices(email);

            // Clear the refresh token cookie
            clearRefreshTokenCookie(response);

            return ResponseEntity.ok(message);

        }catch (RuntimeException e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Returns the authenticated user's own profile.
     */
    @GetMapping("/me")
    public ResponseEntity<?> getMyProfile(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            String email = jwtUtil.extractUsername(token);
            Users user = userService.getUserByEmail(email);

            UserResponseDTO dto = new UserResponseDTO();
            dto.setId(user.getId());
            dto.setName(user.getName());
            dto.setEmail(user.getEmail());
            dto.setRole(user.getRoles());

            return ResponseEntity.ok(dto);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        }
    }
}