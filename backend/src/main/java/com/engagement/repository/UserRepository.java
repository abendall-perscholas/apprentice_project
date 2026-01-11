package com.engagement.repository;

import com.engagement.model.entity.User;
import com.engagement.model.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for User entity operations.
 * 
 * ═══════════════════════════════════════════════════════════════════════════════
 * INSTRUCTOR NOTES - See Module 305.4: CRUD with Spring Data JPA
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * This interface demonstrates Spring Data JPA repository patterns.
 * 
 * Key Concepts:
 * 
 * 1. JpaRepository<User, Long> (Lesson 305.4)
 *    - User: Entity type this repository manages
 *    - Long: Type of the entity's primary key
 *    - Inherits: save(), findById(), findAll(), delete(), count(), etc.
 * 
 * 2. Query Derivation (Lesson 305.4)
 *    - Spring Data parses method name to generate query
 *    - findByEmailIgnoreCase → SELECT * FROM users WHERE UPPER(email) = UPPER(?)
 *    - existsByEmailIgnoreCase → SELECT COUNT(*) > 0 FROM users WHERE ...
 *    - Keywords: By, And, Or, Like, OrderBy, IgnoreCase, etc.
 * 
 * 3. @Query Annotation (Lesson 305.6 - Query Methods)
 *    - Custom JPQL or native SQL queries
 *    - JPQL: Object-oriented, uses entity names (User, not users table)
 *    - Native: SQL, uses table/column names
 * 
 * 4. Pagination (Lesson 305.4)
 *    - Methods accepting Pageable return Page<T>
 *    - Includes: content, totalElements, totalPages, size, number
 * 
 * Query Method Naming Convention:
 *   findBy{Property}         → WHERE property = ?
 *   findBy{Property}IgnoreCase → Case-insensitive match
 *   existsBy{Property}       → Returns boolean
 *   countBy{Property}        → Returns Long
 *   deleteBy{Property}       → Delete matching records
 * 
 * @see User the entity managed by this repository
 * ═══════════════════════════════════════════════════════════════════════════════
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Find a user by their email address (case-insensitive).
     * 
     * Query Derivation: findBy + Email + IgnoreCase
     * Generated: WHERE UPPER(email) = UPPER(:email)
     * 
     * @param email User's email
     * @return Optional containing the user if found
     */
    Optional<User> findByEmailIgnoreCase(String email);
    
    /**
     * Check if a user exists with the given email.
     * 
     * Query Derivation: existsBy + Email + IgnoreCase
     * More efficient than findBy - doesn't load entire entity.
     * 
     * @param email Email to check
     * @return true if a user with this email exists
     */
    boolean existsByEmailIgnoreCase(String email);
    
    /**
     * Find all users with a specific role.
     * 
     * @param role Role to filter by (ADMIN or EMPLOYEE)
     * @return List of users with the specified role
     */
    List<User> findByRole(Role role);
    
    /**
     * Find all users with a specific role (paginated).
     * 
     * @param role Role to filter by
     * @param pageable Pagination parameters (page, size, sort)
     * @return Page of users with the specified role
     */
    Page<User> findByRole(Role role, Pageable pageable);
    
    /**
     * Find all active employees using custom JPQL.
     * 
     * JPQL uses entity/field names (User, isActive)
     * NOT table/column names (users, is_active)
     * 
     * @return List of active employees
     */
    @Query("SELECT u FROM User u WHERE u.role = 'EMPLOYEE' AND u.isActive = true")
    List<User> findAllActiveEmployees();
    
    /**
     * Find all active employees (paginated).
     * 
     * Same query with pagination support.
     * 
     * @param pageable Pagination parameters
     * @return Page of active employees
     */
    @Query("SELECT u FROM User u WHERE u.role = 'EMPLOYEE' AND u.isActive = true")
    Page<User> findAllActiveEmployees(Pageable pageable);
    
    /**
     * Find employees with points balance above a threshold.
     * Useful for identifying active participants.
     * 
     * @param minPoints Minimum points balance
     * @return List of employees meeting the criteria
     */
    @Query("SELECT u FROM User u WHERE u.role = 'EMPLOYEE' AND u.isActive = true AND u.pointsBalance >= :minPoints ORDER BY u.pointsBalance DESC")
    List<User> findEmployeesWithMinimumPoints(@Param("minPoints") int minPoints);
    
    /**
     * Get total points in the system across all employees.
     * Useful for dashboard analytics.
     * 
     * @return Sum of all employee points balances
     */
    @Query("SELECT COALESCE(SUM(u.pointsBalance), 0) FROM User u WHERE u.role = 'EMPLOYEE'")
    Long getTotalEmployeePoints();
    
    /**
     * Count active employees.
     * 
     * @return Number of active employees
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = 'EMPLOYEE' AND u.isActive = true")
    Long countActiveEmployees();
}
