package vm.Show.MyShow.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vm.Show.MyShow.DTO.RequestDTOs.LoginRequestDTO;
import vm.Show.MyShow.DTO.RequestDTOs.UserRequestDTO;
import vm.Show.MyShow.DTO.ResponseDTOs.LoginResponseDTO;
import vm.Show.MyShow.Enum.Roles;
import vm.Show.MyShow.Models.RefreshToken;
import vm.Show.MyShow.Models.Users;
import vm.Show.MyShow.Repositories.RefreshTokenRepository;
import vm.Show.MyShow.Repositories.UserRepository;
import vm.Show.MyShow.Security.jwtUtil;

import java.util.Collection;
import java.util.Set;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final jwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;
    // The RefreshTokenRepository is no longer strictly needed here, but kept if other services use it.
    private final RefreshTokenRepository refreshTokenRepository;

    @Autowired
    public AuthService(UserRepository userRepository, jwtUtil jwtUtil, PasswordEncoder passwordEncoder, RefreshTokenService refreshTokenService, RefreshTokenRepository refreshTokenRepository) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenService = refreshTokenService;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    /**
     * Handles the refresh token flow. This endpoint is called when the client's access token expires.
     * It revokes the old refresh token, creates a new one (Token Rotation), and issues a new access token.
     */
    @Transactional
    public LoginResponseDTO refreshAccessToken(String refreshTokenString ){
        RefreshToken oldRefreshToken = refreshTokenService.findByToken(refreshTokenString)
                .orElseThrow(()-> new RuntimeException("Invalid Refresh Token. Please login again."));

        // 1. Validate the old token
        if (!refreshTokenService.isRefreshTokenValid(oldRefreshToken)){
            refreshTokenService.revokeRefreshToken(oldRefreshToken);
            throw new RuntimeException("Refresh Token is Invalid or Expired. Please login again.");
        }

        Users user = userRepository.findById(oldRefreshToken.getUserId())
                .orElseThrow(()->new  RuntimeException("User not found corresponding to the token"));

        // 2. Revoke the old refresh token (Token Rotation)
        refreshTokenService.revokeRefreshToken(oldRefreshToken);

        // 3. Issue new tokens
        RefreshToken newRefreshToken = refreshTokenService.createRefreshToken(user.getId());
        String newAccessToken = jwtUtil.generateToken(user.getEmail(), user.getRoles());

        return new LoginResponseDTO(
                newAccessToken,
                newRefreshToken.getToken(),
                "Token refreshed successfully with rotation"
        );
    }

    /**
     * Handles the primary login mechanism using user credentials.
     * It issues brand new access and refresh tokens upon successful authentication.
     */
    public LoginResponseDTO login(LoginRequestDTO request) {

        Users user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User Not Found"));

        // 1. Validate password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        // 2. Create brand new tokens
        String newAT = jwtUtil.generateToken(user.getEmail(), user.getRoles());
        RefreshToken newRT = refreshTokenService.createRefreshToken(user.getId());

        return new LoginResponseDTO(
                newAT,
                newRT.getToken(),
                "Login successful, new tokens issued"
        );
    }


    private UserDetails convertToUserDetails(Users users) {
        if(users == null){
            return null;
        }
        Collection<? extends GrantedAuthority> authorities = users.getRoles().stream()

                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.name()))
                .toList();
        return new User(
                users.getEmail(),          // Username (used as email for login)
                users.getPassword(),       // Password (already hashed)
                authorities                // Collection of GrantedAuthorities
        );
    }


    @Transactional
    public void logout(String refreshTokenString) {
        RefreshToken refreshToken = refreshTokenService.findByToken(refreshTokenString)
                .orElseThrow(() -> new RuntimeException("Invalid Refresh Token provided for logout"));

        refreshTokenService.revokeRefreshToken(refreshToken);
    }

    @Transactional
    public String logoutAllDevices(String email) {
        Users user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        refreshTokenService.revokeAllUserTokens(user.getId());
        return "Logged out from all devices successfully";
    }


    /**
     * Registers a new user and issues initial access and refresh tokens.
     * CRITICAL: Passwords must be hashed before saving.
     */
    @Transactional
    public LoginResponseDTO signup(UserRequestDTO request){
        if (userRepository.existsByEmail(request.getEmail())){
            throw new RuntimeException("Email already in use");
        }

        Users user = new Users();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        Set<Roles> roles = (request.getRoles() != null && !request.getRoles().isEmpty())
                ? request.getRoles()
                : Set.of(Roles.USER);
        user.setRoles(roles);

        // CRITICAL FIX: Hash the password before saving to the database
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        Users savedUser = userRepository.save(user);

        String accessToken = jwtUtil.generateToken(savedUser.getEmail(), savedUser.getRoles());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(savedUser.getId());

        return new LoginResponseDTO(
                accessToken,
                refreshToken.getToken(),
                "User registered successfully"
        );
    }
}