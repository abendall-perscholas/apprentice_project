package com.engagement.service;

import com.engagement.dto.request.LoginRequest;
import com.engagement.dto.request.RegisterRequest;
import com.engagement.dto.response.AuthResponse;
import com.engagement.dto.response.UserResponse;
import com.engagement.exception.DuplicateEmailException;
import com.engagement.exception.UnauthorizedException;
import com.engagement.model.entity.User;
import com.engagement.model.enums.Role;
import com.engagement.repository.UserRepository;
import com.engagement.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service layer for Authentication operations.
 * 
 * Responsibilities:
 * - User login (validate credentials, generate JWT)
 * - User registration
 * - Token management
 * 
 * @see AuthResponse
 * @see JwtService
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    
    /**
     * Authenticate user and generate JWT token.
     * 
     * @param request Login credentials
     * @return JWT token with user info
     * @throws UnauthorizedException if credentials are invalid
     */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        log.info("Login attempt for email: {}", request.email());
        
        // Find user by email
        User user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));
        
        // Validate password
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            log.warn("Failed login attempt for email: {}", request.email());
            throw new UnauthorizedException("Invalid email or password");
        }
        
        // Check if user is active
        if (!user.getIsActive()) {
            log.warn("Login attempt for inactive user: {}", request.email());
            throw new UnauthorizedException("Account is deactivated");
        }
        
        // Generate JWT
        String token = jwtService.generateToken(user);
        long expiresIn = jwtService.getExpirationSeconds();
        
        log.info("Successful login for user: {} (id: {})", request.email(), user.getId());
        
        return AuthResponse.of(token, expiresIn, UserResponse.from(user));
    }
    
    /**
     * Register a new employee account.
     * 
     * Note: In production, this might be admin-only.
     * For demo purposes, it allows self-registration as EMPLOYEE.
     * 
     * @param request Registration details
     * @return JWT token with new user info
     * @throws DuplicateEmailException if email already exists
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("Registration attempt for email: {}", request.email());
        
        // Check if email already exists
        if (userRepository.findByEmailIgnoreCase(request.email()).isPresent()) {
            throw new DuplicateEmailException(request.email());
        }
        
        // Create new user
        User user = User.builder()
                .email(request.email().toLowerCase().trim())
                .passwordHash(passwordEncoder.encode(request.password()))
                .firstName(request.firstName().trim())
                .lastName(request.lastName().trim())
                .role(Role.EMPLOYEE)  // Default to EMPLOYEE role
                .pointsBalance(0)
                .isActive(true)
                .build();
        
        User saved = userRepository.save(user);
        
        // Generate JWT
        String token = jwtService.generateToken(saved);
        long expiresIn = jwtService.getExpirationSeconds();
        
        log.info("Successful registration for user: {} (id: {})", request.email(), saved.getId());
        
        return AuthResponse.of(token, expiresIn, UserResponse.from(saved));
    }
    
    /**
     * Validate a token and return associated user info.
     * 
     * Used for token refresh or validation endpoints.
     */
    @Transactional(readOnly = true)
    public UserResponse validateToken(String token) {
        if (!jwtService.isTokenValid(token)) {
            throw new UnauthorizedException("Invalid or expired token");
        }
        
        Long userId = jwtService.extractUserId(token);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("User not found"));
        
        if (!user.getIsActive()) {
            throw new UnauthorizedException("Account is deactivated");
        }
        
        return UserResponse.from(user);
    }
}
