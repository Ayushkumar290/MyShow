package vm.Show.MyShow.Security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import vm.Show.MyShow.Enum.Roles;

import java.security.Key;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

@Component
public class jwtUtil {

    // 1. We ONLY use the secret from application.properties
    @Value("${jwt.secret}")
    private String secret;

    // 2. Helper method to convert the secret String into a Key object
    private Key getSigningKey() {
        // Ensure your secret in properties is at least 32 characters long
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    // Generate JWT Token
    public String generateToken(String username, Set<Roles> roles){
        List<String> roleNames = roles.stream().map(Enum::name).toList();

        return Jwts.builder()
                .setSubject(username)
                .claim("roles", roleNames)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60)) // 1 hour
                .signWith(getSigningKey(), SignatureAlgorithm.HS256) // <--- Uses the secret key
                .compact();
    }

    // Extract username
    public String extractUsername(String token){
        return extractClaim(token, Claims::getSubject);
    }

    // Extract expiration
    public Date extractExpiration(String token){
        return extractClaim(token, Claims::getExpiration);
    }

    // Generic extractor
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // Extract all claims
    private Claims extractAllClaims(String token){
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey()) // <--- Uses the SAME secret key for validation
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // Check if token is expired
    private boolean isTokenExpired(String token){
        return extractExpiration(token).before(new Date());
    }

    // Validate token
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String usernameFromToken = extractUsername(token);
        // Returns true if username matches AND token is NOT expired
        return (usernameFromToken.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }
}