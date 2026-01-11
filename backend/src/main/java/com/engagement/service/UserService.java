package com.engagement.service;

import com.engagement.dto.request.CreateUserRequest;
import com.engagement.dto.request.UpdateUserRequest;
import com.engagement.dto.response.UserResponse;
import com.engagement.exception.DuplicateEmailException;
import com.engagement.exception.ResourceNotFoundException;
import com.engagement.model.entity.User;
import com.engagement.model.enums.Role;
import com.engagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service layer for User operations.
 * 
 * ═══════════════════════════════════════════════════════════════════════════════
 * INSTRUCTOR NOTES - See Module 309.3: Service Layer
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * The Service Layer is the heart of business logic in a layered architecture.
 * 
 * Key Concepts:
 * 
 * 1. @Service Annotation (Lesson 309.3)
 *    - Specialization of @Component for service beans
 *    - Spring auto-detects and registers as a bean
 *    - Semantic meaning: "This class contains business logic"
 * 
 * 2. @RequiredArgsConstructor (Lesson 309.1 - DI)
 *    - Lombok generates constructor for final fields
 *    - Enables constructor injection (preferred over @Autowired)
 *    - Final fields = immutable dependencies = thread-safe
 * 
 * 3. @Transactional (Lesson 305.4 - CRUD Operations)
 *    - Class-level: applies to all public methods
 *    - readOnly=true: optimization for read-only queries
 *    - Write methods override with @Transactional (readOnly=false)
 * 
 * Service Layer Responsibilities:
 * - Business logic and validation
 * - Transaction management
 * - DTO <-> Entity conversion
 * - Coordinating between repositories
 * - Security checks (when not in controller)
 * 
 * What Should NOT Be Here:
 * - HTTP-related code (controllers handle this)
 * - Direct database queries (repositories handle this)
 * - Framework-specific concerns
 * 
 * @see UserResponse
 * @see CreateUserRequest
 * ═══════════════════════════════════════════════════════════════════════════════
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)  // Default: read-only transactions for queries
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    /**
     * Get all active employees.
     * 
     * @return List of active employees (excludes admins and inactive users)
     */
    public List<UserResponse> getAllActiveEmployees() {
        log.debug("Fetching all active employees");
        return userRepository.findAllActiveEmployees()
                .stream()
                .map(UserResponse::from)
                .toList();
    }
    
    /**
     * Get all users (both admins and employees).
     * 
     * @return List of all users regardless of role or status
     */
    public List<UserResponse> getAllUsers() {
        log.debug("Fetching all users");
        return userRepository.findAll()
                .stream()
                .map(UserResponse::from)
                .toList();
    }
    
    /**
     * Get user by ID.
     * 
     * @param id User ID to find
     * @return User data
     * @throws ResourceNotFoundException if user doesn't exist
     */
    public UserResponse getUserById(Long id) {
        log.debug("Fetching user with id: {}", id);
        User user = findUserOrThrow(id);
        return UserResponse.from(user);
    }
    
    /**
     * Get user entity by ID.
     * 
     * Internal method for other services that need the entity.
     * Returns entity instead of DTO for service-to-service calls.
     * 
     * @param id User ID to find
     * @return User entity
     * @throws ResourceNotFoundException if user doesn't exist
     */
    public User getUserEntityById(Long id) {
        return findUserOrThrow(id);
    }
    
    /**
     * Get user by email.
     * 
     * @param email Email to search for (case-insensitive)
     * @return User data
     * @throws ResourceNotFoundException if user doesn't exist
     */
    public UserResponse getUserByEmail(String email) {
        log.debug("Fetching user with email: {}", email);
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", email));
        return UserResponse.from(user);
    }
    
    /**
     * Create a new employee.
     * 
     * Business rules:
     * - Email must be unique (case-insensitive)
     * - Password is encoded before storing
     * - Default role is EMPLOYEE
     * - Initial points balance is 0
     * 
     * @throws DuplicateEmailException if email already exists
     */
    @Transactional
    public UserResponse createEmployee(CreateUserRequest request) {
        log.info("Creating new employee with email: {}", request.email());
        
        validateEmailNotTaken(request.email());
        
        User user = User.builder()
                .email(request.email().toLowerCase().trim())
                .passwordHash(passwordEncoder.encode(request.password()))
                .firstName(request.firstName().trim())
                .lastName(request.lastName().trim())
                .role(Role.EMPLOYEE)
                .pointsBalance(0)
                .isActive(true)
                .build();
        
        User saved = userRepository.save(user);
        log.info("Created employee with id: {}", saved.getId());
        
        return UserResponse.from(saved);
    }
    
    /**
     * Create a new admin user.
     * 
     * Typically called during initial setup.
     */
    @Transactional
    public UserResponse createAdmin(CreateUserRequest request) {
        log.info("Creating new admin with email: {}", request.email());
        
        validateEmailNotTaken(request.email());
        
        User user = User.builder()
                .email(request.email().toLowerCase().trim())
                .passwordHash(passwordEncoder.encode(request.password()))
                .firstName(request.firstName().trim())
                .lastName(request.lastName().trim())
                .role(Role.ADMIN)
                .pointsBalance(0)
                .isActive(true)
                .build();
        
        User saved = userRepository.save(user);
        log.info("Created admin with id: {}", saved.getId());
        
        return UserResponse.from(saved);
    }
    
    /**
     * Update user profile.
     * 
     * Only updates fields that are provided (non-null).
     */
    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        log.info("Updating user with id: {}", id);
        
        User user = findUserOrThrow(id);
        
        if (request.firstName() != null && !request.firstName().isBlank()) {
            user.setFirstName(request.firstName().trim());
        }
        if (request.lastName() != null && !request.lastName().isBlank()) {
            user.setLastName(request.lastName().trim());
        }
        
        // JPA automatically persists changes in @Transactional method
        log.info("Updated user with id: {}", id);
        return UserResponse.from(user);
    }
    
    /**
     * Deactivate user (soft delete).
     * 
     * User data is preserved but marked as inactive.
     */
    @Transactional
    public void deactivateUser(Long id) {
        log.info("Deactivating user with id: {}", id);
        
        User user = findUserOrThrow(id);
        user.setIsActive(false);
        
        log.info("Deactivated user with id: {}", id);
    }
    
    /**
     * Reactivate a previously deactivated user.
     */
    @Transactional
    public UserResponse reactivateUser(Long id) {
        log.info("Reactivating user with id: {}", id);
        
        User user = findUserOrThrow(id);
        user.setIsActive(true);
        
        log.info("Reactivated user with id: {}", id);
        return UserResponse.from(user);
    }
    
    // ========== Helper Methods ==========
    
    private User findUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }
    
    private void validateEmailNotTaken(String email) {
        if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new DuplicateEmailException(email);
        }
    }
}
