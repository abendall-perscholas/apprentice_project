# STORY-025: Create User Entity and Repository

**Module:** JDBC and Hibernate (305)  
**Date Range:** 3/13 - 3/18  
**Story Points:** 3

---

## What You're Building

The JPA User entity that maps to the `users` database table, plus a Spring Data JPA repository for data access. This entity will be used for authentication and throughout the application.

---

## Deliverables

| File | Purpose |
|------|---------|
| `entity/User.java` | JPA entity mapping to users table |
| `entity/Role.java` | Enum for user roles |
| `repository/UserRepository.java` | Data access interface |

---

## Entity-to-Table Mapping

```
┌─────────────────────────────────────────────────────────────────────┐
│                    User.java ←→ users table                         │
├─────────────────────┬───────────────────────────────────────────────┤
│ Java Field          │ Database Column                               │
├─────────────────────┼───────────────────────────────────────────────┤
│ Long id             │ id BIGINT AUTO_INCREMENT                      │
│ String email        │ email VARCHAR(255) UNIQUE                     │
│ String passwordHash │ password_hash VARCHAR(255)                    │
│ String firstName    │ first_name VARCHAR(100)                       │
│ String lastName     │ last_name VARCHAR(100)                        │
│ Role role           │ role ENUM('ADMIN','EMPLOYEE')                 │
│ Integer pointsBalance│ points_balance INT                           │
│ Boolean isActive    │ is_active BOOLEAN                             │
│ LocalDateTime createdAt│ created_at TIMESTAMP                       │
│ LocalDateTime updatedAt│ updated_at TIMESTAMP                       │
└─────────────────────┴───────────────────────────────────────────────┘
```

---

## Acceptance Criteria

```gherkin
Given a User entity is created
When I save it to the database
Then the id should be auto-generated
And createdAt should be auto-populated
And updatedAt should be auto-populated

Given a user exists with email "alice@company.com"
When I call userRepository.findByEmail("alice@company.com")
Then I should get an Optional containing the user

Given I try to save two users with the same email
When the second save executes
Then a DataIntegrityViolationException should be thrown

Given users exist with role ADMIN
When I call userRepository.findByRole(Role.ADMIN)
Then I should get a list of admin users
```

---

## Your Task

### Step 1: Create the Role Enum

**File:** `entity/Role.java`

```java
package com.company.engagement.entity;

/**
 * User roles in the system.
 * Maps to the ENUM column in the users table.
 */
public enum Role {
    ADMIN,
    EMPLOYEE
}
```

### Step 2: Create the User Entity

**File:** `entity/User.java`

```java
package com.company.engagement.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // TODO: Add @Column annotation with unique and nullable constraints
    // TODO: Add @Email validation
    // TODO: Add @NotBlank validation
    @Column(name = "email", unique = true, nullable = false, length = 255)
    @Email(message = "Email must be valid")
    @NotBlank(message = "Email is required")
    private String email;

    // TODO: Map to password_hash column
    // TODO: Add @NotBlank validation
    @Column(name = "password_hash", nullable = false, length = 255)
    @NotBlank(message = "Password is required")
    private String passwordHash;

    // TODO: Map to first_name column with length constraint
    @Column(name = "first_name", nullable = false, length = 100)
    @NotBlank(message = "First name is required")
    @Size(max = 100)
    private String firstName;

    // TODO: Map to last_name column with length constraint
    @Column(name = "last_name", nullable = false, length = 100)
    @NotBlank(message = "Last name is required")
    @Size(max = 100)
    private String lastName;

    // TODO: Map enum to database ENUM using @Enumerated
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    @NotNull
    private Role role = Role.EMPLOYEE;

    // TODO: Map to points_balance with default 0
    @Column(name = "points_balance", nullable = false)
    private Integer pointsBalance = 0;

    // TODO: Map to is_active with default true
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    // TODO: Add timestamp columns with auto-generation
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Lifecycle callbacks for automatic timestamps
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Constructors
    public User() {}

    public User(String email, String passwordHash, String firstName, String lastName) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = Role.EMPLOYEE;
        this.pointsBalance = 0;
        this.isActive = true;
    }

    // TODO: Generate getters and setters for all fields
    // (Use IDE generation or Lombok @Data)
    
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Integer getPointsBalance() {
        return pointsBalance;
    }

    public void setPointsBalance(Integer pointsBalance) {
        this.pointsBalance = pointsBalance;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    // Helper method for full name
    public String getFullName() {
        return firstName + " " + lastName;
    }
}
```

### Step 3: Create the UserRepository

**File:** `repository/UserRepository.java`

```java
package com.company.engagement.repository;

import com.company.engagement.entity.Role;
import com.company.engagement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find user by email address.
     * Used for login authentication.
     * 
     * @param email the email to search for
     * @return Optional containing user if found
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if a user exists with this email.
     * Used for registration validation.
     * 
     * @param email the email to check
     * @return true if email exists
     */
    boolean existsByEmail(String email);

    /**
     * Find all users with a specific role.
     * Used for admin queries.
     * 
     * @param role the role to filter by
     * @return list of users with that role
     */
    List<User> findByRole(Role role);

    /**
     * Find all active users.
     * 
     * @return list of active users
     */
    List<User> findByIsActiveTrue();

    // TODO: Add a method to find users by role and active status
    // Hint: Spring Data JPA will generate the query from the method name
    List<User> findByRoleAndIsActiveTrue(Role role);
}
```

---

## How This Connects to Frontend

The User entity will be converted to DTOs that match your frontend types:

```typescript
// Frontend type (from STORY-004)
interface User {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  role: 'ADMIN' | 'EMPLOYEE';
  pointsBalance: number;
  isActive: boolean;
  createdAt: string;
}
```

```java
// Backend DTO (to be created in STORY-034)
public record UserResponse(
    Long id,
    String email,
    String firstName,
    String lastName,
    String role,
    Integer pointsBalance,
    Boolean isActive,
    LocalDateTime createdAt
) {}
```

Jackson will automatically convert `firstName` to `first_name` if configured, or use `@JsonProperty`.

---

## Verification

- [ ] User entity compiles without errors
- [ ] Role enum has ADMIN and EMPLOYEE values
- [ ] UserRepository extends JpaRepository
- [ ] Application starts without JPA mapping errors
- [ ] H2 console shows users table with correct columns

---

## Test Your Work

Create a simple test to verify the entity works:

```java
// src/test/java/.../repository/UserRepositoryTest.java
@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldSaveAndFindUser() {
        // Given
        User user = new User(
            "test@company.com",
            "hashedPassword",
            "Test",
            "User"
        );

        // When
        User saved = userRepository.save(user);
        Optional<User> found = userRepository.findByEmail("test@company.com");

        // Then
        assertThat(saved.getId()).isNotNull();
        assertThat(found).isPresent();
        assertThat(found.get().getFirstName()).isEqualTo("Test");
    }

    @Test
    void shouldNotAllowDuplicateEmails() {
        // Given
        User user1 = new User("same@company.com", "hash1", "First", "User");
        User user2 = new User("same@company.com", "hash2", "Second", "User");
        
        userRepository.save(user1);

        // When/Then
        assertThrows(DataIntegrityViolationException.class, () -> {
            userRepository.save(user2);
            userRepository.flush(); // Force the constraint check
        });
    }
}
```

---

## Learning Objectives

After completing this story, you should understand:
- [ ] JPA @Entity and @Table annotations
- [ ] @Id and @GeneratedValue for primary keys
- [ ] @Column for mapping and constraints
- [ ] @Enumerated for enum mapping
- [ ] @PrePersist and @PreUpdate lifecycle callbacks
- [ ] Spring Data JPA repository interfaces
- [ ] Query method naming conventions
