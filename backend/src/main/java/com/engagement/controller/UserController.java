package com.engagement.controller;

import com.engagement.dto.request.CreateUserRequest;
import com.engagement.dto.request.UpdateUserRequest;
import com.engagement.dto.response.UserResponse;
import com.engagement.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * User management controller.
 * 
 * Endpoints:
 * - GET    /api/users          - List all employees (ADMIN)
 * - GET    /api/users/me       - Get current user profile
 * - GET    /api/users/{id}     - Get user by ID (ADMIN)
 * - POST   /api/users          - Create new employee (ADMIN)
 * - PUT    /api/users/{id}     - Update user profile (owner or ADMIN)
 * - DELETE /api/users/{id}     - Deactivate user (ADMIN)
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    /**
     * Get all active employees.
     * 
     * GET /api/users
     * Role: ADMIN only
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> getAllEmployees() {
        return userService.getAllActiveEmployees();
    }
    
    /**
     * Get current user's profile.
     * 
     * GET /api/users/me
     * Role: Any authenticated user
     * 
     * @param userId Extracted from JWT by Spring Security
     */
    @GetMapping("/me")
    public UserResponse getCurrentUser(@AuthenticationPrincipal Long userId) {
        return userService.getUserById(userId);
    }
    
    /**
     * Get user by ID.
     * 
     * GET /api/users/{id}
     * Role: ADMIN only
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }
    
    /**
     * Create new employee.
     * 
     * POST /api/users
     * Role: ADMIN only
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> createEmployee(
            @Valid @RequestBody CreateUserRequest request) {
        UserResponse created = userService.createEmployee(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    /**
     * Update user profile.
     * 
     * PUT /api/users/{id}
     * Role: User themselves OR ADMIN
     * 
     * The @PreAuthorize expression checks:
     * 1. If user has ADMIN role, allow
     * 2. If the path variable {id} matches the authenticated user's ID, allow
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == #userId")
    public UserResponse updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request,
            @AuthenticationPrincipal Long userId) {
        return userService.updateUser(id, request);
    }
    
    /**
     * Deactivate user (soft delete).
     * 
     * DELETE /api/users/{id}
     * Role: ADMIN only
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateUser(@PathVariable Long id) {
        userService.deactivateUser(id);
    }
    
    /**
     * Reactivate a previously deactivated user.
     * 
     * POST /api/users/{id}/reactivate
     * Role: ADMIN only
     */
    @PostMapping("/{id}/reactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse reactivateUser(@PathVariable Long id) {
        return userService.reactivateUser(id);
    }
}
