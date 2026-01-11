# Module 306 - JUnit Testing
## Applied Learning: Employee Engagement Platform

> **Teaching Philosophy:** Testing isn't an afterthought - it's how we prove our code works. Students write tests for real platform components they've already built.

---

## Module Overview

| Lesson | Topic | Platform Application |
|--------|-------|---------------------|
| 306.1 | Fundamentals of JUnit | Testing repository and service layers |

---

## Lesson 306.1 - Fundamentals of JUnit Testing

### Learning Objectives
- Understand the importance of automated testing
- Write unit tests with JUnit 5
- Apply Test-Driven Development (TDD) concepts
- Use Mockito for mocking dependencies
- Write integration tests with Spring Boot Test

### Lecture Content

#### Why Testing Matters

In the Employee Engagement Platform:
- **Correctness**: Does awarding points actually add to balance?
- **Regression**: Will my new feature break existing order processing?
- **Documentation**: Tests show how code is supposed to work
- **Confidence**: Deploy to production without fear

#### The Testing Pyramid

```
         ┌────────────────┐
         │    E2E Tests   │  ← Few, slow, fragile
         │   (Selenium)   │
         └────────────────┘
        ┌──────────────────┐
        │ Integration Tests │  ← Some, test components together
        │  (Spring Boot)    │
        └──────────────────┘
       ┌────────────────────┐
       │     Unit Tests     │  ← Many, fast, focused
       │  (JUnit + Mockito) │
       └────────────────────┘
```

#### JUnit 5 Basics

```java
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Basic JUnit 5 test structure
 */
class CalculatorTest {
    
    private Calculator calculator;
    
    @BeforeEach  // Runs before EACH test method
    void setUp() {
        calculator = new Calculator();
    }
    
    @AfterEach  // Runs after EACH test method
    void tearDown() {
        // Cleanup if needed
    }
    
    @Test
    @DisplayName("Adding two positive numbers returns correct sum")
    void add_PositiveNumbers_ReturnsSum() {
        // Arrange
        int a = 5;
        int b = 3;
        
        // Act
        int result = calculator.add(a, b);
        
        // Assert
        assertEquals(8, result);
    }
    
    @Test
    @DisplayName("Division by zero throws exception")
    void divide_ByZero_ThrowsException() {
        assertThrows(ArithmeticException.class, () -> {
            calculator.divide(10, 0);
        });
    }
}
```

#### Test Naming Convention: Method_Scenario_ExpectedBehavior

```java
// Pattern: methodName_scenario_expectedBehavior

void findByEmail_ExistingUser_ReturnsUser()
void findByEmail_NonExistentUser_ReturnsEmpty()
void awardPoints_ValidAmount_UpdatesBalance()
void awardPoints_NegativeAmount_ThrowsException()
void createOrder_InsufficientPoints_ThrowsException()
```

---

### Platform Example: Testing the User Entity

```java
package com.engagement.model.entity;

import com.engagement.model.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for User entity business logic.
 * 
 * Note: These are pure unit tests - no Spring context needed!
 */
@DisplayName("User Entity Tests")
class UserTest {
    
    private User employee;
    private User admin;
    
    @BeforeEach
    void setUp() {
        employee = User.builder()
                .id(1L)
                .email("john.doe@company.com")
                .firstName("John")
                .lastName("Doe")
                .role(Role.EMPLOYEE)
                .pointsBalance(1000)
                .isActive(true)
                .build();
        
        admin = User.builder()
                .id(2L)
                .email("admin@company.com")
                .firstName("Admin")
                .lastName("User")
                .role(Role.ADMIN)
                .pointsBalance(0)
                .isActive(true)
                .build();
    }
    
    @Nested
    @DisplayName("getFullName()")
    class GetFullName {
        
        @Test
        @DisplayName("returns first and last name concatenated")
        void getFullName_ReturnsCorrectFormat() {
            assertThat(employee.getFullName()).isEqualTo("John Doe");
        }
    }
    
    @Nested
    @DisplayName("isAdmin()")
    class IsAdmin {
        
        @Test
        @DisplayName("returns true for admin role")
        void isAdmin_AdminRole_ReturnsTrue() {
            assertThat(admin.isAdmin()).isTrue();
        }
        
        @Test
        @DisplayName("returns false for employee role")
        void isAdmin_EmployeeRole_ReturnsFalse() {
            assertThat(employee.isAdmin()).isFalse();
        }
    }
    
    @Nested
    @DisplayName("canAfford()")
    class CanAfford {
        
        @Test
        @DisplayName("returns true when balance is sufficient")
        void canAfford_SufficientBalance_ReturnsTrue() {
            assertThat(employee.canAfford(500)).isTrue();
            assertThat(employee.canAfford(1000)).isTrue();  // Exact amount
        }
        
        @Test
        @DisplayName("returns false when balance is insufficient")
        void canAfford_InsufficientBalance_ReturnsFalse() {
            assertThat(employee.canAfford(1001)).isFalse();
            assertThat(employee.canAfford(5000)).isFalse();
        }
        
        @Test
        @DisplayName("returns true for zero points")
        void canAfford_ZeroPoints_ReturnsTrue() {
            assertThat(employee.canAfford(0)).isTrue();
        }
    }
    
    @Nested
    @DisplayName("deductPoints()")
    class DeductPoints {
        
        @Test
        @DisplayName("reduces balance by specified amount")
        void deductPoints_ValidAmount_ReducesBalance() {
            employee.deductPoints(300);
            
            assertThat(employee.getPointsBalance()).isEqualTo(700);
        }
        
        @Test
        @DisplayName("allows deducting entire balance")
        void deductPoints_EntireBalance_SetsBalanceToZero() {
            employee.deductPoints(1000);
            
            assertThat(employee.getPointsBalance()).isEqualTo(0);
        }
        
        @Test
        @DisplayName("throws exception when insufficient balance")
        void deductPoints_InsufficientBalance_ThrowsException() {
            assertThatThrownBy(() -> employee.deductPoints(1500))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Insufficient points");
        }
    }
    
    @Nested
    @DisplayName("addPoints()")
    class AddPoints {
        
        @Test
        @DisplayName("increases balance by specified amount")
        void addPoints_ValidAmount_IncreasesBalance() {
            employee.addPoints(500);
            
            assertThat(employee.getPointsBalance()).isEqualTo(1500);
        }
        
        @Test
        @DisplayName("throws exception for negative points")
        void addPoints_NegativeAmount_ThrowsException() {
            assertThatThrownBy(() -> employee.addPoints(-100))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Cannot add negative");
        }
    }
}
```

---

### Platform Example: Testing the Repository Layer

```java
package com.engagement.repository;

import com.engagement.model.entity.User;
import com.engagement.model.enums.Role;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

/**
 * Repository integration tests using @DataJpaTest
 * 
 * @DataJpaTest:
 * - Uses Testcontainers to spin up real MySQL
 * - Scans for @Entity classes
 * - Configures Spring Data JPA repositories
 * - Each test runs in a transaction that's rolled back
 * 
 * NOTE: Requires Docker running for Testcontainers
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("UserRepository Integration Tests")
class UserRepositoryTest {
    
    @Autowired
    private TestEntityManager entityManager;  // For test data setup
    
    @Autowired
    private UserRepository userRepository;   // System under test
    
    private User savedEmployee;
    private User savedAdmin;
    
    @BeforeEach
    void setUp() {
        // Create test data using TestEntityManager (bypasses repository)
        User employee = User.builder()
                .email("employee@test.com")
                .passwordHash("hashedpw")
                .firstName("Test")
                .lastName("Employee")
                .role(Role.EMPLOYEE)
                .pointsBalance(500)
                .isActive(true)
                .build();
        
        User admin = User.builder()
                .email("admin@test.com")
                .passwordHash("hashedpw")
                .firstName("Test")
                .lastName("Admin")
                .role(Role.ADMIN)
                .pointsBalance(0)
                .isActive(true)
                .build();
        
        savedEmployee = entityManager.persistAndFlush(employee);
        savedAdmin = entityManager.persistAndFlush(admin);
    }
    
    @Nested
    @DisplayName("findByEmailIgnoreCase()")
    class FindByEmailIgnoreCase {
        
        @Test
        @DisplayName("finds user with exact email match")
        void findByEmailIgnoreCase_ExactMatch_ReturnsUser() {
            Optional<User> result = userRepository.findByEmailIgnoreCase("employee@test.com");
            
            assertThat(result)
                    .isPresent()
                    .hasValueSatisfying(user -> {
                        assertThat(user.getFirstName()).isEqualTo("Test");
                        assertThat(user.getRole()).isEqualTo(Role.EMPLOYEE);
                    });
        }
        
        @Test
        @DisplayName("finds user with different case")
        void findByEmailIgnoreCase_DifferentCase_ReturnsUser() {
            Optional<User> result = userRepository.findByEmailIgnoreCase("EMPLOYEE@TEST.COM");
            
            assertThat(result).isPresent();
            assertThat(result.get().getEmail()).isEqualTo("employee@test.com");
        }
        
        @Test
        @DisplayName("returns empty for non-existent email")
        void findByEmailIgnoreCase_NotFound_ReturnsEmpty() {
            Optional<User> result = userRepository.findByEmailIgnoreCase("nobody@test.com");
            
            assertThat(result).isEmpty();
        }
    }
    
    @Nested
    @DisplayName("findByRole()")
    class FindByRole {
        
        @Test
        @DisplayName("returns all users with matching role")
        void findByRole_ExistingRole_ReturnsMatchingUsers() {
            List<User> employees = userRepository.findByRole(Role.EMPLOYEE);
            
            assertThat(employees)
                    .hasSize(1)
                    .allMatch(u -> u.getRole() == Role.EMPLOYEE);
        }
        
        @Test
        @DisplayName("returns empty list when no users have role")
        void findByRole_NoMatches_ReturnsEmptyList() {
            // Delete the admin
            entityManager.remove(savedAdmin);
            entityManager.flush();
            
            List<User> admins = userRepository.findByRole(Role.ADMIN);
            
            assertThat(admins).isEmpty();
        }
    }
    
    @Nested
    @DisplayName("save()")
    class Save {
        
        @Test
        @DisplayName("persists new user and generates ID")
        void save_NewUser_PersistsAndGeneratesId() {
            User newUser = User.builder()
                    .email("new@test.com")
                    .passwordHash("pw")
                    .firstName("New")
                    .lastName("User")
                    .role(Role.EMPLOYEE)
                    .pointsBalance(0)
                    .isActive(true)
                    .build();
            
            User saved = userRepository.save(newUser);
            
            assertThat(saved.getId()).isNotNull();
            assertThat(entityManager.find(User.class, saved.getId())).isNotNull();
        }
        
        @Test
        @DisplayName("updates existing user")
        void save_ExistingUser_Updates() {
            savedEmployee.setPointsBalance(1000);
            
            userRepository.save(savedEmployee);
            entityManager.flush();
            entityManager.clear();  // Clear cache to force reload
            
            User reloaded = entityManager.find(User.class, savedEmployee.getId());
            assertThat(reloaded.getPointsBalance()).isEqualTo(1000);
        }
    }
    
    @Nested
    @DisplayName("Custom Queries")
    class CustomQueries {
        
        @Test
        @DisplayName("findAllActiveEmployees returns only active employees")
        void findAllActiveEmployees_ReturnsOnlyActiveEmployees() {
            // Add inactive employee
            User inactive = User.builder()
                    .email("inactive@test.com")
                    .passwordHash("pw")
                    .firstName("Inactive")
                    .lastName("User")
                    .role(Role.EMPLOYEE)
                    .pointsBalance(100)
                    .isActive(false)
                    .build();
            entityManager.persistAndFlush(inactive);
            
            List<User> activeEmployees = userRepository.findAllActiveEmployees();
            
            assertThat(activeEmployees)
                    .hasSize(1)
                    .allMatch(User::getIsActive)
                    .allMatch(u -> u.getRole() == Role.EMPLOYEE);
        }
        
        @Test
        @DisplayName("getTotalEmployeePoints sums all employee balances")
        void getTotalEmployeePoints_ReturnsSum() {
            Long total = userRepository.getTotalEmployeePoints();
            
            assertThat(total).isEqualTo(500L);  // Only our test employee
        }
    }
}
```

---

### Platform Example: Testing the Service Layer with Mocks

```java
package com.engagement.service;

import com.engagement.exception.InsufficientPointsException;
import com.engagement.exception.ResourceNotFoundException;
import com.engagement.model.entity.PointsLedger;
import com.engagement.model.entity.User;
import com.engagement.model.enums.Role;
import com.engagement.repository.PointsLedgerRepository;
import com.engagement.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Service layer unit tests using Mockito
 * 
 * @ExtendWith(MockitoExtension.class): Initializes mocks
 * @Mock: Creates mock objects
 * @InjectMocks: Injects mocks into service
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PointsService Unit Tests")
class PointsServiceTest {
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private PointsLedgerRepository ledgerRepository;
    
    @InjectMocks
    private PointsService pointsService;
    
    @Captor
    private ArgumentCaptor<PointsLedger> ledgerCaptor;
    
    private User employee;
    private User admin;
    
    @BeforeEach
    void setUp() {
        employee = User.builder()
                .id(1L)
                .email("employee@company.com")
                .firstName("John")
                .lastName("Doe")
                .role(Role.EMPLOYEE)
                .pointsBalance(1000)
                .isActive(true)
                .build();
        
        admin = User.builder()
                .id(99L)
                .email("admin@company.com")
                .firstName("Admin")
                .lastName("User")
                .role(Role.ADMIN)
                .pointsBalance(0)
                .isActive(true)
                .build();
    }
    
    @Nested
    @DisplayName("awardPoints()")
    class AwardPoints {
        
        @Test
        @DisplayName("successfully awards points to employee")
        void awardPoints_ValidRequest_UpdatesBalanceAndCreatesLedger() {
            // Arrange
            when(userRepository.findById(1L)).thenReturn(Optional.of(employee));
            when(userRepository.findById(99L)).thenReturn(Optional.of(admin));
            when(ledgerRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            
            // Act
            User result = pointsService.awardPoints(1L, 500, "Performance bonus", 99L);
            
            // Assert
            assertThat(result.getPointsBalance()).isEqualTo(1500);
            
            // Verify repository interactions
            verify(userRepository).findById(1L);
            verify(userRepository).findById(99L);
            verify(ledgerRepository).save(ledgerCaptor.capture());
            
            // Verify ledger entry
            PointsLedger savedLedger = ledgerCaptor.getValue();
            assertThat(savedLedger.getPointsChange()).isEqualTo(500);
            assertThat(savedLedger.getReason()).isEqualTo("Performance bonus");
            assertThat(savedLedger.getAdminUser()).isEqualTo(admin);
        }
        
        @Test
        @DisplayName("throws exception when user not found")
        void awardPoints_UserNotFound_ThrowsException() {
            // Arrange
            when(userRepository.findById(999L)).thenReturn(Optional.empty());
            
            // Act & Assert
            assertThatThrownBy(() -> pointsService.awardPoints(999L, 100, "Bonus", 99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("User")
                    .hasMessageContaining("999");
            
            // Verify no ledger was saved
            verify(ledgerRepository, never()).save(any());
        }
        
        @Test
        @DisplayName("throws exception for non-positive points")
        void awardPoints_NonPositivePoints_ThrowsException() {
            assertThatThrownBy(() -> pointsService.awardPoints(1L, 0, "Bonus", 99L))
                    .isInstanceOf(IllegalArgumentException.class);
            
            assertThatThrownBy(() -> pointsService.awardPoints(1L, -100, "Bonus", 99L))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }
    
    @Nested
    @DisplayName("deductPoints()")
    class DeductPoints {
        
        @Test
        @DisplayName("successfully deducts points for order")
        void deductPoints_SufficientBalance_DeductsAndCreatesLedger() {
            // Arrange
            when(userRepository.findById(1L)).thenReturn(Optional.of(employee));
            when(ledgerRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            
            // Act
            pointsService.deductPointsForOrder(1L, 500, 123L);
            
            // Assert
            assertThat(employee.getPointsBalance()).isEqualTo(500);
            
            verify(ledgerRepository).save(ledgerCaptor.capture());
            PointsLedger ledger = ledgerCaptor.getValue();
            assertThat(ledger.getPointsChange()).isEqualTo(-500);
            assertThat(ledger.getReferenceId()).isEqualTo(123L);
        }
        
        @Test
        @DisplayName("throws exception when insufficient balance")
        void deductPoints_InsufficientBalance_ThrowsException() {
            // Arrange
            when(userRepository.findById(1L)).thenReturn(Optional.of(employee));
            
            // Act & Assert
            assertThatThrownBy(() -> pointsService.deductPointsForOrder(1L, 5000, 123L))
                    .isInstanceOf(InsufficientPointsException.class)
                    .hasMessageContaining("5000")
                    .hasMessageContaining("1000");  // Current balance
            
            // Verify balance unchanged
            assertThat(employee.getPointsBalance()).isEqualTo(1000);
            verify(ledgerRepository, never()).save(any());
        }
    }
}
```

---

### AssertJ vs JUnit Assertions

```java
// JUnit Assertions (basic)
assertEquals(expected, actual);
assertTrue(condition);
assertNotNull(object);
assertThrows(Exception.class, () -> code());

// AssertJ (fluent, more readable) - PREFERRED
assertThat(actual).isEqualTo(expected);
assertThat(condition).isTrue();
assertThat(object).isNotNull();
assertThatThrownBy(() -> code()).isInstanceOf(Exception.class);

// AssertJ advantages
assertThat(users)
    .hasSize(3)
    .extracting(User::getEmail)
    .containsExactly("a@test.com", "b@test.com", "c@test.com");

assertThat(user)
    .isNotNull()
    .satisfies(u -> {
        assertThat(u.getEmail()).contains("@");
        assertThat(u.getPointsBalance()).isPositive();
    });
```

---

### Test-Driven Development (TDD) Workflow

```
1. RED    - Write a failing test
2. GREEN  - Write minimal code to pass
3. REFACTOR - Improve code, keep tests green
```

#### TDD Example: Adding Order Cancellation

```java
// Step 1: RED - Write the test first
@Test
@DisplayName("cancelling order refunds points to user")
void cancelOrder_ValidOrder_RefundsPoints() {
    // Arrange
    Order order = createPendingOrder(employee, 500);
    when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
    
    // Act
    orderService.cancelOrder(1L, admin.getId(), "Customer request");
    
    // Assert
    assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    assertThat(employee.getPointsBalance()).isEqualTo(1500);  // 1000 + 500 refund
    verify(ledgerRepository).save(any());  // Refund ledger entry
}

// Step 2: GREEN - Implement the method
@Transactional
public void cancelOrder(Long orderId, Long adminId, String reason) {
    Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
    
    if (!order.canBeCancelled()) {
        throw new InvalidOrderStateException("Cannot cancel order in state: " + order.getStatus());
    }
    
    User user = order.getUser();
    int refundPoints = order.getTotalPoints();
    
    // Refund points
    user.addPoints(refundPoints);
    
    // Update order
    order.transitionTo(OrderStatus.CANCELLED);
    order.setNotes(order.getNotes() + "\nCancelled: " + reason);
    
    // Audit trail
    User admin = userRepository.findById(adminId).orElseThrow();
    PointsLedger ledger = PointsLedger.forRefund(user, refundPoints, orderId, admin);
    ledgerRepository.save(ledger);
}

// Step 3: REFACTOR - Clean up, add edge cases
```

---

## Guided Lab 306.1.1 - Test-Driven Development

### Objective
Implement the OrderStatus validation using TDD

### Tasks

1. **Write failing test** for `OrderStatus.canTransitionTo()`
2. **Implement** the method to pass tests
3. **Add edge case tests** (terminal states, invalid transitions)
4. **Refactor** if needed

### Starter Test

```java
@Test
void canTransitionTo_PendingToApproved_ReturnsTrue() {
    OrderStatus status = OrderStatus.PENDING;
    
    assertThat(status.canTransitionTo(OrderStatus.APPROVED)).isTrue();
}

@Test
void canTransitionTo_DeliveredToAny_ReturnsFalse() {
    OrderStatus status = OrderStatus.DELIVERED;
    
    assertThat(status.canTransitionTo(OrderStatus.CANCELLED)).isFalse();
    assertThat(status.canTransitionTo(OrderStatus.PENDING)).isFalse();
}
```

---

## Module 306 Assessments

### Knowledge-Based Assessment (KBA 306)

1. What is the difference between unit tests and integration tests?
2. Explain the Arrange-Act-Assert pattern
3. When should you use mocks vs real dependencies?
4. What does @DataJpaTest configure automatically?
5. Describe the TDD red-green-refactor cycle

### Skills-Based Assessment (SBA 306)

Write comprehensive tests for the RewardService:

1. Test `createReward()` with valid and invalid inputs
2. Test `updateStock()` for adding and removing inventory
3. Test `findAvailableRewards()` filtering logic
4. Mock repository dependencies
5. Achieve 80%+ code coverage
