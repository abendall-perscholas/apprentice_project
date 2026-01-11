package com.engagement.security;

import com.engagement.model.entity.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Date;

/**
 * Service for JWT token operations.
 * 
 * Responsibilities:
 * - Generate JWT tokens for authenticated users
 * - Validate JWT tokens
 * - Extract claims (userId, role) from tokens
 * 
 * Token structure:
 * - Header: Algorithm (HS256), Type (JWT)
 * - Payload: sub (userId), email, role, iat, exp
 * - Signature: HMAC-SHA256 with secret key
 * 
 * @see JwtAuthenticationFilter
 */
@Service
@Slf4j
public class JwtService {
    
    private static final String DEFAULT_SECRET = "defaultSecretKeyForDevelopmentOnlyMustBeAtLeast32Bytes";
    
    private final Environment environment;
    
    /*
     * ⚠️ SECURITY WARNING: The default value below is for DEVELOPMENT ONLY.
     * In production, this MUST be set via environment variable or secure vault:
     *   - Set app.jwt.secret in application-prod.properties
     *   - Or use: export JWT_SECRET=your-secure-random-key
     * 
     * Key requirements:
     *   - Minimum 32 bytes (256 bits) for HS256
     *   - Use cryptographically secure random value
     *   - Never commit production secrets to source control
     * 
     * The application will FAIL TO START in production if using the default secret.
     */
    @Value("${app.jwt.secret:" + DEFAULT_SECRET + "}")
    private String secretKey;
    
    @Value("${app.jwt.expiration-ms:3600000}")  // 1 hour in milliseconds
    private long expirationMs;
    
    public JwtService(Environment environment) {
        this.environment = environment;
    }
    
    /**
     * Validate JWT secret configuration on startup.
     * 
     * CRITICAL: Prevents application from starting in production with 
     * the default development secret key.
     * 
     * @throws IllegalStateException if default secret is used in production
     */
    @PostConstruct
    public void validateSecretConfiguration() {
        String[] activeProfiles = environment.getActiveProfiles();
        boolean isProduction = Arrays.asList(activeProfiles).contains("prod");
        
        if (isProduction && DEFAULT_SECRET.equals(secretKey)) {
            log.error("═══════════════════════════════════════════════════════════");
            log.error("CRITICAL SECURITY ERROR: Using default JWT secret in production!");
            log.error("Set JWT_SECRET environment variable or app.jwt.secret property.");
            log.error("═══════════════════════════════════════════════════════════");
            throw new IllegalStateException(
                "JWT secret must be configured for production. " +
                "Set JWT_SECRET environment variable or app.jwt.secret property."
            );
        }
        
        if (DEFAULT_SECRET.equals(secretKey)) {
            log.warn("═══════════════════════════════════════════════════════════");
            log.warn("⚠️  Using default JWT secret - FOR DEVELOPMENT ONLY!");
            log.warn("═══════════════════════════════════════════════════════════");
        } else {
            log.info("JWT secret configured (length: {} characters)", secretKey.length());
        }
    }
    
    /**
     * Generate JWT token for authenticated user.
     * 
     * Token payload includes:
     * - sub: User ID (as string)
     * - email: User's email
     * - role: User's role (ADMIN or EMPLOYEE)
     * - iat: Issued at timestamp
     * - exp: Expiration timestamp
     * 
     * @param user Authenticated user
     * @return JWT token string
     */
    public String generateToken(User user) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);
        
        String token = Jwts.builder()
                .subject(user.getId().toString())
                .claim("email", user.getEmail())
                .claim("role", user.getRole().name())
                .claim("name", user.getFullName())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(getSigningKey())
                .compact();
        
        log.debug("Generated token for user: {} (expires: {})", user.getEmail(), expiry);
        return token;
    }
    
    /**
     * Extract user ID from token.
     * 
     * @param token JWT token
     * @return User ID
     */
    public Long extractUserId(String token) {
        Claims claims = extractAllClaims(token);
        return Long.parseLong(claims.getSubject());
    }
    
    /**
     * Extract role from token.
     * 
     * @param token JWT token
     * @return Role name (ADMIN or EMPLOYEE)
     */
    public String extractRole(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("role", String.class);
    }
    
    /**
     * Extract email from token.
     * 
     * @param token JWT token
     * @return User email
     */
    public String extractEmail(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("email", String.class);
    }
    
    /**
     * Validate token signature and expiration.
     * 
     * @param token JWT token
     * @return true if token is valid
     */
    public boolean isTokenValid(String token) {
        try {
            extractAllClaims(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.debug("Token expired: {}", e.getMessage());
            return false;
        } catch (JwtException e) {
            log.debug("Invalid token: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Get token expiration time in seconds.
     * 
     * Used for AuthResponse.expiresIn field.
     */
    public long getExpirationSeconds() {
        return expirationMs / 1000;
    }
    
    /**
     * Extract all claims from token.
     * 
     * Uses jjwt 0.12.x API.
     * 
     * @throws JwtException if token is invalid or expired
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
    
    /**
     * Get signing key from secret.
     * 
     * Key must be at least 32 bytes for HS256.
     * Uses UTF-8 encoding explicitly for consistency across platforms.
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
