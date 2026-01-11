package com.engagement.repository;

import com.engagement.model.entity.User;
import com.engagement.model.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Repository layer tests for UserRepository.
 * 
 * Uses @DataJpaTest for slice testing - only loads JPA components.
 * Uses H2 in-memory database via 'test' profile.
 * 
 * Teaching points:
 * - Slice testing vs full context testing
 * - TestEntityManager for test data setup
 * - AssertJ for fluent assertions
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("UserRepository Tests")
class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    private User adminUser;
    private User employee1;
    private User employee2;
    private User inactiveEmployee;

    @BeforeEach
    void setUp() {
        // Create test users
        adminUser = User.builder()
                .email("admin@test.com")
                .passwordHash("hashedpassword")
                .firstName("Admin")
                .lastName("User")
                .role(Role.ADMIN)
                .pointsBalance(0)
                .isActive(true)
                .build();

        employee1 = User.builder()
                .email("employee1@test.com")
                .passwordHash("hashedpassword")
                .firstName("John")
                .lastName("Doe")
                .role(Role.EMPLOYEE)
                .pointsBalance(1000)
                .isActive(true)
                .build();

        employee2 = User.builder()
                .email("employee2@test.com")
                .passwordHash("hashedpassword")
                .firstName("Jane")
                .lastName("Smith")
                .role(Role.EMPLOYEE)
                .pointsBalance(500)
                .isActive(true)
                .build();

        inactiveEmployee = User.builder()
                .email("inactive@test.com")
                .passwordHash("hashedpassword")
                .firstName("Inactive")
                .lastName("Employee")
                .role(Role.EMPLOYEE)
                .pointsBalance(200)
                .isActive(false)
                .build();

        // Persist test data
        entityManager.persist(adminUser);
        entityManager.persist(employee1);
        entityManager.persist(employee2);
        entityManager.persist(inactiveEmployee);
        entityManager.flush();
    }

    // ==========================================
    // findByEmailIgnoreCase Tests
    // ==========================================

    @Test
    @DisplayName("findByEmailIgnoreCase - should find user with exact email")
    void findByEmailIgnoreCase_ExactMatch_ReturnsUser() {
        Optional<User> result = userRepository.findByEmailIgnoreCase("admin@test.com");

        assertThat(result).isPresent();
        assertThat(result.get().getFirstName()).isEqualTo("Admin");
    }

    @Test
    @DisplayName("findByEmailIgnoreCase - should find user with different case")
    void findByEmailIgnoreCase_DifferentCase_ReturnsUser() {
        Optional<User> result = userRepository.findByEmailIgnoreCase("ADMIN@TEST.COM");

        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo("admin@test.com");
    }

    @Test
    @DisplayName("findByEmailIgnoreCase - should return empty for non-existent email")
    void findByEmailIgnoreCase_NotFound_ReturnsEmpty() {
        Optional<User> result = userRepository.findByEmailIgnoreCase("nonexistent@test.com");

        assertThat(result).isEmpty();
    }

    // ==========================================
    // existsByEmailIgnoreCase Tests
    // ==========================================

    @Test
    @DisplayName("existsByEmailIgnoreCase - should return true for existing email")
    void existsByEmailIgnoreCase_Exists_ReturnsTrue() {
        boolean exists = userRepository.existsByEmailIgnoreCase("employee1@test.com");

        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("existsByEmailIgnoreCase - should return false for non-existent email")
    void existsByEmailIgnoreCase_NotExists_ReturnsFalse() {
        boolean exists = userRepository.existsByEmailIgnoreCase("nobody@test.com");

        assertThat(exists).isFalse();
    }

    // ==========================================
    // findByRole Tests
    // ==========================================

    @Test
    @DisplayName("findByRole - should return all admins")
    void findByRole_Admin_ReturnsAdmins() {
        List<User> admins = userRepository.findByRole(Role.ADMIN);

        assertThat(admins).hasSize(1);
        assertThat(admins.get(0).getEmail()).isEqualTo("admin@test.com");
    }

    @Test
    @DisplayName("findByRole - should return all employees including inactive")
    void findByRole_Employee_ReturnsAllEmployees() {
        List<User> employees = userRepository.findByRole(Role.EMPLOYEE);

        assertThat(employees).hasSize(3);
    }

    // ==========================================
    // findAllActiveEmployees Tests
    // ==========================================

    @Test
    @DisplayName("findAllActiveEmployees - should return only active employees")
    void findAllActiveEmployees_ReturnsOnlyActive() {
        List<User> activeEmployees = userRepository.findAllActiveEmployees();

        assertThat(activeEmployees).hasSize(2);
        assertThat(activeEmployees).allMatch(User::getIsActive);
        assertThat(activeEmployees).noneMatch(u -> u.getEmail().equals("inactive@test.com"));
    }

    // ==========================================
    // findEmployeesWithMinimumPoints Tests
    // ==========================================

    @Test
    @DisplayName("findEmployeesWithMinimumPoints - should filter by points threshold")
    void findEmployeesWithMinimumPoints_ReturnsQualifying() {
        List<User> highPointsEmployees = userRepository.findEmployeesWithMinimumPoints(750);

        assertThat(highPointsEmployees).hasSize(1);
        assertThat(highPointsEmployees.get(0).getEmail()).isEqualTo("employee1@test.com");
    }

    @Test
    @DisplayName("findEmployeesWithMinimumPoints - should order by points descending")
    void findEmployeesWithMinimumPoints_OrderedByPoints() {
        List<User> employees = userRepository.findEmployeesWithMinimumPoints(0);

        assertThat(employees).hasSize(2); // Only active employees
        assertThat(employees.get(0).getPointsBalance())
                .isGreaterThanOrEqualTo(employees.get(1).getPointsBalance());
    }

    // ==========================================
    // Aggregate Query Tests
    // ==========================================

    @Test
    @DisplayName("getTotalEmployeePoints - should sum all employee points")
    void getTotalEmployeePoints_ReturnsSum() {
        Long totalPoints = userRepository.getTotalEmployeePoints();

        // 1000 + 500 + 200 = 1700 (includes inactive)
        assertThat(totalPoints).isEqualTo(1700L);
    }

    @Test
    @DisplayName("countActiveEmployees - should count only active employees")
    void countActiveEmployees_ReturnsCorrectCount() {
        Long count = userRepository.countActiveEmployees();

        assertThat(count).isEqualTo(2L);
    }

    // ==========================================
    // Entity Behavior Tests
    // ==========================================

    @Test
    @DisplayName("User entity - getFullName should concatenate names")
    void userEntity_GetFullName_ReturnsCorrectFormat() {
        User user = userRepository.findByEmailIgnoreCase("employee1@test.com").orElseThrow();

        assertThat(user.getFullName()).isEqualTo("John Doe");
    }

    @Test
    @DisplayName("User entity - isAdmin should return correct role check")
    void userEntity_IsAdmin_ReturnsCorrectly() {
        User admin = userRepository.findByEmailIgnoreCase("admin@test.com").orElseThrow();
        User employee = userRepository.findByEmailIgnoreCase("employee1@test.com").orElseThrow();

        assertThat(admin.isAdmin()).isTrue();
        assertThat(employee.isAdmin()).isFalse();
    }

    @Test
    @DisplayName("User entity - canAfford should check points balance")
    void userEntity_CanAfford_ChecksBalance() {
        User user = userRepository.findByEmailIgnoreCase("employee1@test.com").orElseThrow();

        assertThat(user.canAfford(500)).isTrue();
        assertThat(user.canAfford(1000)).isTrue();
        assertThat(user.canAfford(1001)).isFalse();
    }
}
