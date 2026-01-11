package com.engagement.config;

import com.engagement.model.enums.Role;
import com.engagement.model.entity.User;
import com.engagement.model.entity.Reward;
import com.engagement.repository.UserRepository;
import com.engagement.repository.RewardRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

/**
 * Database initialization configuration using Spring Boot best practices.
 * 
 * ═══════════════════════════════════════════════════════════════════════════════
 * INSTRUCTOR NOTES - See Module 309: Spring Boot
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * Why use a Bean-based approach instead of data.sql?
 * 
 * 1. CONDITIONAL INITIALIZATION
 *    - Only runs when database is empty (prevents duplicate data)
 *    - Can be controlled via configuration properties
 *    - Works reliably across different database types
 * 
 * 2. PASSWORD ENCODING
 *    - Passwords are encoded at runtime using PasswordEncoder bean
 *    - No need to pre-compute BCrypt hashes for seed data
 *    - Easier to change default passwords
 * 
 * 3. VALIDATION
 *    - Entities go through JPA validation before persistence
 *    - Catches data issues early with meaningful errors
 * 
 * 4. AUDITING
 *    - @CreatedDate and @LastModifiedDate work correctly
 *    - Timestamps are consistent with application timezone
 * 
 * 5. TESTABILITY
 *    - Can be disabled for integration tests
 *    - Tests can set up their own specific data
 * 
 * Pattern: CommandLineRunner
 * - Runs after ApplicationContext is fully initialized
 * - Has access to all Spring beans
 * - Can be ordered with @Order annotation if multiple runners exist
 * 
 * @see CommandLineRunner
 * @see Profile
 * ═══════════════════════════════════════════════════════════════════════════════
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class DatabaseInitializer {

    private final UserRepository userRepository;
    private final RewardRepository rewardRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.database.initialize:false}")
    private boolean shouldInitialize;

    @Value("${app.database.seed-data:false}")
    private boolean shouldSeedData;

    /**
     * Initialize the database with required data on application startup.
     * 
     * This bean runs after Spring context is fully initialized, ensuring
     * all dependencies (repositories, password encoder) are available.
     * 
     * @return CommandLineRunner that seeds the database if empty
     */
    @Bean
    @Profile({"local", "dev"})  // Only run in local and dev profiles
    public CommandLineRunner initializeDatabase() {
        return args -> {
            if (!shouldInitialize) {
                log.info("Database initialization disabled via configuration");
                return;
            }

            log.info("═══════════════════════════════════════════════════════════");
            log.info("Database Initialization Starting...");
            log.info("═══════════════════════════════════════════════════════════");

            // Check if database is already populated
            if (userRepository.count() > 0) {
                log.info("Database already contains data - skipping initialization");
                log.info("Users: {}, Rewards: {}", userRepository.count(), rewardRepository.count());
                return;
            }

            // Create admin users
            createAdminUsers();
            
            // Create employee users
            createEmployeeUsers();
            
            // Create reward catalog (if seed data enabled)
            if (shouldSeedData) {
                createRewardsCatalog();
            }

            log.info("═══════════════════════════════════════════════════════════");
            log.info("Database Initialization Complete!");
            log.info("Users created: {}", userRepository.count());
            log.info("Rewards created: {}", rewardRepository.count());
            log.info("═══════════════════════════════════════════════════════════");
        };
    }

    /**
     * Create default admin accounts.
     * These accounts are required for system administration.
     */
    private void createAdminUsers() {
        log.info("Creating admin users...");

        // System Administrator
        User admin = User.builder()
                .email("admin@company.com")
                .passwordHash(passwordEncoder.encode("admin123"))
                .firstName("System")
                .lastName("Administrator")
                .role(Role.ADMIN)
                .pointsBalance(0)
                .isActive(true)
                .build();
        userRepository.save(admin);
        log.debug("Created admin: {}", admin.getEmail());

        // HR Administrator
        User hrAdmin = User.builder()
                .email("hr.admin@company.com")
                .passwordHash(passwordEncoder.encode("admin123"))
                .firstName("Sarah")
                .lastName("Johnson")
                .role(Role.ADMIN)
                .pointsBalance(0)
                .isActive(true)
                .build();
        userRepository.save(hrAdmin);
        log.debug("Created admin: {}", hrAdmin.getEmail());
    }

    /**
     * Create sample employee accounts for testing.
     */
    private void createEmployeeUsers() {
        log.info("Creating employee users...");

        // Employee accounts with varying point balances
        createEmployee("john.doe@company.com", "John", "Doe", 1500);
        createEmployee("jane.smith@company.com", "Jane", "Smith", 2500);
        createEmployee("bob.wilson@company.com", "Bob", "Wilson", 750);
        createEmployee("alice.brown@company.com", "Alice", "Brown", 3200);
        createEmployee("charlie.davis@company.com", "Charlie", "Davis", 0);
        createEmployee("diana.evans@company.com", "Diana", "Evans", 1800);
        createEmployee("edward.garcia@company.com", "Edward", "Garcia", 4500);
        createEmployee("fiona.harris@company.com", "Fiona", "Harris", 950);
        createEmployee("george.jackson@company.com", "George", "Jackson", 2100);
        createEmployee("hannah.kim@company.com", "Hannah", "Kim", 1350);

        // Inactive user for testing
        User inactive = User.builder()
                .email("inactive.user@company.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .firstName("Inactive")
                .lastName("User")
                .role(Role.EMPLOYEE)
                .pointsBalance(500)
                .isActive(false)
                .build();
        userRepository.save(inactive);
    }

    /**
     * Helper method to create an employee user.
     */
    private void createEmployee(String email, String firstName, String lastName, int points) {
        User user = User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode("password123"))
                .firstName(firstName)
                .lastName(lastName)
                .role(Role.EMPLOYEE)
                .pointsBalance(points)
                .isActive(true)
                .build();
        userRepository.save(user);
        log.debug("Created employee: {} with {} points", email, points);
    }

    /**
     * Create the rewards catalog with sample items.
     */
    private void createRewardsCatalog() {
        log.info("Creating rewards catalog...");

        // Electronics
        createReward("Wireless Earbuds", "Premium wireless earbuds with noise cancellation", 
                500, 25, "Electronics", "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?w=400");
        createReward("Portable Charger", "10000mAh portable battery pack", 
                300, 50, "Electronics", "https://images.unsplash.com/photo-1609091839311-d5365f9ff1c5?w=400");
        createReward("Smart Watch", "Fitness tracker with heart rate monitor", 
                800, 15, "Electronics", "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400");
        createReward("Bluetooth Speaker", "Waterproof portable speaker", 
                400, 30, "Electronics", "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=400");
        createReward("Webcam HD", "1080p webcam for video calls", 
                350, 20, "Electronics", "https://images.unsplash.com/photo-1587826080692-f439cd0b70da?w=400");

        // Office Supplies
        createReward("Ergonomic Mouse", "Vertical ergonomic wireless mouse", 
                200, 40, "Office", "https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?w=400");
        createReward("Desk Organizer Set", "Bamboo desk organizer with drawers", 
                150, 35, "Office", "https://images.unsplash.com/photo-1544816155-12df9643f363?w=400");
        createReward("Standing Desk Converter", "Adjustable standing desk riser", 
                600, 10, "Office", "https://images.unsplash.com/photo-1593642632559-0c6d3fc62b89?w=400");
        createReward("Notebook Set", "Premium leather-bound notebook set", 
                100, 100, "Office", "https://images.unsplash.com/photo-1531346878377-a5be20888e57?w=400");
        createReward("Desk Lamp", "LED desk lamp with adjustable brightness", 
                175, 45, "Office", "https://images.unsplash.com/photo-1507473885765-e6ed057f782c?w=400");

        // Experience
        createReward("Movie Tickets", "Two premium cinema tickets", 
                250, 100, "Experience", "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=400");
        createReward("Spa Voucher", "60-minute spa treatment voucher", 
                450, 20, "Experience", "https://images.unsplash.com/photo-1544161515-4ab6ce6db874?w=400");
        createReward("Restaurant Gift Card", "$50 restaurant gift card", 
                500, 50, "Experience", "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=400");
        createReward("Coffee Subscription", "3-month premium coffee subscription", 
                350, 30, "Experience", "https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?w=400");
        createReward("Cooking Class", "Virtual cooking class with celebrity chef", 
                400, 15, "Experience", "https://images.unsplash.com/photo-1556910103-1c02745aae4d?w=400");

        // Wellness
        createReward("Yoga Mat", "Premium non-slip yoga mat", 
                150, 40, "Wellness", "https://images.unsplash.com/photo-1601925260368-ae2f83cf8b7f?w=400");
        createReward("Fitness Bands Set", "Resistance bands set with carry bag", 
                100, 60, "Wellness", "https://images.unsplash.com/photo-1598289431512-b97b0917affc?w=400");
        createReward("Meditation App", "1-year premium meditation app subscription", 
                200, 80, "Wellness", "https://images.unsplash.com/photo-1506126613408-eca07ce68773?w=400");
        createReward("Water Bottle", "Smart water bottle with hydration tracking", 
                125, 75, "Wellness", "https://images.unsplash.com/photo-1602143407151-7111542de6e8?w=400");
        createReward("Gym Bag", "Premium gym duffle bag", 
                175, 35, "Wellness", "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=400");

        // Gift Cards
        createReward("Amazon Gift Card $25", "$25 Amazon gift card", 
                250, 100, "Gift Cards", "https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?w=400");
        createReward("Amazon Gift Card $50", "$50 Amazon gift card", 
                500, 75, "Gift Cards", "https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?w=400");
        createReward("Amazon Gift Card $100", "$100 Amazon gift card", 
                1000, 40, "Gift Cards", "https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?w=400");
        createReward("Starbucks Gift Card", "$25 Starbucks gift card", 
                250, 80, "Gift Cards", "https://images.unsplash.com/photo-1453614512568-c4024d13c247?w=400");
        createReward("Target Gift Card", "$50 Target gift card", 
                500, 50, "Gift Cards", "https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?w=400");
    }

    /**
     * Helper method to create a reward item.
     */
    private void createReward(String name, String description, int pointCost, 
                              int quantity, String category, String imageUrl) {
        Reward reward = Reward.builder()
                .name(name)
                .description(description)
                .pointCost(pointCost)
                .quantity(quantity)
                .category(category)
                .imageUrl(imageUrl)
                .isActive(true)
                .build();
        rewardRepository.save(reward);
        log.debug("Created reward: {} ({} points)", name, pointCost);
    }
}
