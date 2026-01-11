package com.engagement.controller;

import com.engagement.dto.request.LoginRequest;
import com.engagement.dto.request.RegisterRequest;
import com.engagement.dto.response.AuthResponse;
import com.engagement.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication controller for login and registration.
 * 
 * ═══════════════════════════════════════════════════════════════════════════════
 * INSTRUCTOR NOTES - See Module 309.4: REST Controllers
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * This controller demonstrates REST controller patterns for authentication.
 * 
 * Key Concepts:
 * 
 * 1. @RestController (Lesson 309.4)
 *    - Combines @Controller + @ResponseBody
 *    - All methods return data, not view names
 *    - Response automatically serialized to JSON
 * 
 * 2. @RequestMapping (Lesson 309.4)
 *    - Class-level sets base path for all methods
 *    - All endpoints start with /api/auth/
 * 
 * 3. @Valid (Lesson 309.2 - DTOs & Validation)
 *    - Triggers Bean Validation on request body
 *    - Validation errors throw MethodArgumentNotValidException
 *    - GlobalExceptionHandler converts to ErrorResponse
 * 
 * 4. Public Endpoints (Lesson 309.7)
 *    - These endpoints are explicitly permitAll() in SecurityConfig
 *    - No JWT token required
 *    - Returns JWT token for subsequent authenticated requests
 * 
 * REST Best Practices Shown:
 * - POST for login (credentials in body, not URL)
 * - 200 OK for successful login
 * - 201 CREATED for successful registration
 * - Consistent response format (AuthResponse)
 * 
 * @see AuthService
 * @see AuthResponse
 * ═══════════════════════════════════════════════════════════════════════════════
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;
    
    /**
     * Login with email and password.
     * 
     * POST /api/auth/login
     * 
     * Request:
     * {
     *   "email": "user@company.com",
     *   "password": "password123"
     * }
     * 
     * Response:
     * {
     *   "token": "eyJ...",
     *   "tokenType": "Bearer",
     *   "expiresIn": 3600,
     *   "user": { ... }
     * }
     */
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
    
    /**
     * Register a new employee account.
     * 
     * POST /api/auth/register
     * 
     * Note: In production, registration might be admin-only.
     * For demo purposes, allows self-registration as EMPLOYEE.
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
