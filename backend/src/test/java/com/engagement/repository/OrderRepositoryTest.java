package com.engagement.repository;

import com.engagement.model.entity.Order;
import com.engagement.model.entity.OrderItem;
import com.engagement.model.entity.Reward;
import com.engagement.model.entity.User;
import com.engagement.model.enums.OrderStatus;
import com.engagement.model.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Repository layer tests for OrderRepository.
 * 
 * ═══════════════════════════════════════════════════════════════════════════════
 * INSTRUCTOR NOTES - See Module 306: JUnit Testing
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * This test class demonstrates testing of complex JPA relationships:
 * 
 * 1. Entity Graph Testing (Lesson 305.5 - Entity Relationships)
 *    - Testing @ManyToOne relationships (Order → User)
 *    - Testing @OneToMany with cascade (Order → OrderItems)
 *    - Testing FETCH JOIN queries to avoid N+1
 * 
 * 2. Date/Time Query Testing (Lesson 306.3)
 *    - Testing date range queries
 *    - Using LocalDateTime for test data setup
 * 
 * 3. Aggregate Query Testing (Lesson 306.3)
 *    - SUM, COUNT queries
 *    - GROUP BY result sets
 * 
 * Test Data Pattern:
 *    - User: John (employee with 2 orders)
 *    - User: Jane (employee with 1 order)
 *    - Rewards: Coffee Mug (100 pts), Gift Card (500 pts)
 *    - Orders: 3 total with different statuses
 * 
 * ═══════════════════════════════════════════════════════════════════════════════
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("OrderRepository Tests")
class OrderRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private OrderRepository orderRepository;

    // Test data fixtures
    private User john;
    private User jane;
    private Reward coffeeMug;
    private Reward giftCard;
    private Order johnPendingOrder;
    private Order johnDeliveredOrder;
    private Order janeProcessingOrder;

    @BeforeEach
    void setUp() {
        // Create users
        john = User.builder()
                .email("john@test.com")
                .passwordHash("hashedpassword")
                .firstName("John")
                .lastName("Doe")
                .role(Role.EMPLOYEE)
                .pointsBalance(1000)
                .isActive(true)
                .build();

        jane = User.builder()
                .email("jane@test.com")
                .passwordHash("hashedpassword")
                .firstName("Jane")
                .lastName("Smith")
                .role(Role.EMPLOYEE)
                .pointsBalance(500)
                .isActive(true)
                .build();

        // Create rewards
        coffeeMug = Reward.builder()
                .name("Coffee Mug")
                .description("Ceramic mug")
                .pointCost(100)
                .quantity(10)
                .category("Merchandise")
                .isActive(true)
                .build();

        giftCard = Reward.builder()
                .name("$25 Gift Card")
                .description("Amazon gift card")
                .pointCost(500)
                .quantity(5)
                .category("Gift Cards")
                .isActive(true)
                .build();

        // Persist users and rewards first
        entityManager.persist(john);
        entityManager.persist(jane);
        entityManager.persist(coffeeMug);
        entityManager.persist(giftCard);
        entityManager.flush();

        // Create orders
        johnPendingOrder = Order.builder()
                .user(john)
                .totalPoints(200)
                .status(OrderStatus.PENDING)
                .shippingAddress("123 Main St")
                .build();

        johnDeliveredOrder = Order.builder()
                .user(john)
                .totalPoints(500)
                .status(OrderStatus.DELIVERED)
                .shippingAddress("123 Main St")
                .build();

        janeProcessingOrder = Order.builder()
                .user(jane)
                .totalPoints(100)
                .status(OrderStatus.APPROVED)
                .shippingAddress("456 Oak Ave")
                .build();

        // Persist orders
        entityManager.persist(johnPendingOrder);
        entityManager.persist(johnDeliveredOrder);
        entityManager.persist(janeProcessingOrder);

        // Add order items to johnPendingOrder
        OrderItem item1 = OrderItem.builder()
                .order(johnPendingOrder)
                .reward(coffeeMug)
                .quantity(2)
                .pointsEach(100)
                .build();
        johnPendingOrder.getItems().add(item1);
        entityManager.persist(item1);

        // Add order item to johnDeliveredOrder
        OrderItem item2 = OrderItem.builder()
                .order(johnDeliveredOrder)
                .reward(giftCard)
                .quantity(1)
                .pointsEach(500)
                .build();
        johnDeliveredOrder.getItems().add(item2);
        entityManager.persist(item2);

        entityManager.flush();
    }

    // ==========================================
    // User Order Query Tests
    // ==========================================

    @Nested
    @DisplayName("User Order Query Tests")
    class UserOrderQueryTests {

        @Test
        @DisplayName("findByUserIdOrderByCreatedAtDesc - should return user's orders")
        void findByUserId_ReturnsUserOrders() {
            List<Order> johnOrders = orderRepository.findByUserIdOrderByCreatedAtDesc(john.getId());

            assertThat(johnOrders).hasSize(2);
            assertThat(johnOrders).allMatch(o -> o.getUser().getId().equals(john.getId()));
        }

        @Test
        @DisplayName("findByUserIdOrderByCreatedAtDesc - should return empty for user with no orders")
        void findByUserId_NoOrders_ReturnsEmpty() {
            // Create a user with no orders
            User newUser = User.builder()
                    .email("new@test.com")
                    .passwordHash("hash")
                    .firstName("New")
                    .lastName("User")
                    .role(Role.EMPLOYEE)
                    .pointsBalance(0)
                    .isActive(true)
                    .build();
            entityManager.persist(newUser);
            entityManager.flush();

            List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(newUser.getId());

            assertThat(orders).isEmpty();
        }

        @Test
        @DisplayName("findByUserId paginated - should return page of orders")
        void findByUserId_Paginated_ReturnsPage() {
            Page<Order> page = orderRepository.findByUserId(john.getId(), PageRequest.of(0, 1));

            assertThat(page.getContent()).hasSize(1);
            assertThat(page.getTotalElements()).isEqualTo(2);
            assertThat(page.getTotalPages()).isEqualTo(2);
        }
    }

    // ==========================================
    // Status Query Tests
    // ==========================================

    @Nested
    @DisplayName("Status Query Tests")
    class StatusQueryTests {

        @Test
        @DisplayName("findByStatusOrderByCreatedAtDesc - should return orders with status")
        void findByStatus_ReturnsMatchingOrders() {
            List<Order> pendingOrders = orderRepository.findByStatusOrderByCreatedAtDesc(OrderStatus.PENDING);

            assertThat(pendingOrders).hasSize(1);
            assertThat(pendingOrders.get(0).getStatus()).isEqualTo(OrderStatus.PENDING);
        }

        @Test
        @DisplayName("findByStatus paginated - should return page of orders")
        void findByStatus_Paginated_ReturnsPage() {
            Page<Order> page = orderRepository.findByStatus(OrderStatus.PENDING, PageRequest.of(0, 10));

            assertThat(page.getContent()).hasSize(1);
        }

        @Test
        @DisplayName("findByUserIdAndStatus - should filter by both user and status")
        void findByUserIdAndStatus_FiltersCorrectly() {
            List<Order> johnPending = orderRepository.findByUserIdAndStatus(john.getId(), OrderStatus.PENDING);

            assertThat(johnPending).hasSize(1);
            assertThat(johnPending.get(0).getTotalPoints()).isEqualTo(200);
        }

        @Test
        @DisplayName("countByStatus - should return correct count")
        void countByStatus_ReturnsCount() {
            Long pendingCount = orderRepository.countByStatus(OrderStatus.PENDING);
            Long deliveredCount = orderRepository.countByStatus(OrderStatus.DELIVERED);
            Long cancelledCount = orderRepository.countByStatus(OrderStatus.CANCELLED);

            assertThat(pendingCount).isEqualTo(1L);
            assertThat(deliveredCount).isEqualTo(1L);
            assertThat(cancelledCount).isEqualTo(0L);
        }
    }

    // ==========================================
    // Date Range Query Tests
    // ==========================================

    @Nested
    @DisplayName("Date Range Query Tests")
    class DateRangeQueryTests {

        @Test
        @DisplayName("findOrdersInDateRange - should return orders within range")
        void findOrdersInDateRange_ReturnsInRange() {
            LocalDateTime startDate = LocalDateTime.now().minusHours(1);
            LocalDateTime endDate = LocalDateTime.now().plusHours(1);

            List<Order> orders = orderRepository.findOrdersInDateRange(startDate, endDate);

            assertThat(orders).hasSize(3);
        }

        @Test
        @DisplayName("findOrdersInDateRange - should return empty for future range")
        void findOrdersInDateRange_FutureRange_ReturnsEmpty() {
            LocalDateTime startDate = LocalDateTime.now().plusDays(1);
            LocalDateTime endDate = LocalDateTime.now().plusDays(2);

            List<Order> orders = orderRepository.findOrdersInDateRange(startDate, endDate);

            assertThat(orders).isEmpty();
        }
    }

    // ==========================================
    // Aggregate Query Tests
    // ==========================================

    @Nested
    @DisplayName("Aggregate Query Tests")
    class AggregateQueryTests {

        @Test
        @DisplayName("getTotalPointsRedeemedByUser - should sum non-cancelled orders")
        void getTotalPointsRedeemedByUser_SumsCorrectly() {
            // John has orders: 200 (pending) + 500 (delivered) = 700
            Long totalPoints = orderRepository.getTotalPointsRedeemedByUser(john.getId());

            assertThat(totalPoints).isEqualTo(700L);
        }

        @Test
        @DisplayName("getTotalPointsRedeemedByUser - should exclude cancelled orders")
        void getTotalPointsRedeemedByUser_ExcludesCancelled() {
            // Create a cancelled order for John
            Order cancelledOrder = Order.builder()
                    .user(john)
                    .totalPoints(1000)
                    .status(OrderStatus.CANCELLED)
                    .build();
            entityManager.persist(cancelledOrder);
            entityManager.flush();

            Long totalPoints = orderRepository.getTotalPointsRedeemedByUser(john.getId());

            // Should still be 700, not 1700
            assertThat(totalPoints).isEqualTo(700L);
        }

        @Test
        @DisplayName("getTotalPointsRedeemedByUser - should return 0 for user with no orders")
        void getTotalPointsRedeemedByUser_NoOrders_ReturnsZero() {
            User newUser = User.builder()
                    .email("noorders@test.com")
                    .passwordHash("hash")
                    .firstName("No")
                    .lastName("Orders")
                    .role(Role.EMPLOYEE)
                    .pointsBalance(0)
                    .isActive(true)
                    .build();
            entityManager.persist(newUser);
            entityManager.flush();

            Long totalPoints = orderRepository.getTotalPointsRedeemedByUser(newUser.getId());

            assertThat(totalPoints).isEqualTo(0L);
        }

        @Test
        @DisplayName("countOrdersByStatus - should return status breakdown")
        void countOrdersByStatus_ReturnsGroupedCounts() {
            List<Object[]> statusCounts = orderRepository.countOrdersByStatus();

            assertThat(statusCounts).isNotEmpty();
            
            // Should have entries for PENDING, PROCESSING, DELIVERED
            assertThat(statusCounts).hasSizeGreaterThanOrEqualTo(3);
        }
    }

    // ==========================================
    // Fetch Join Query Tests
    // ==========================================

    @Nested
    @DisplayName("Fetch Join Query Tests")
    class FetchJoinTests {

        @Test
        @DisplayName("findByIdWithItems - should load order with items eagerly")
        void findByIdWithItems_LoadsItemsEagerly() {
            Order order = orderRepository.findByIdWithItems(johnPendingOrder.getId());

            assertThat(order).isNotNull();
            assertThat(order.getItems()).hasSize(1);
            assertThat(order.getItems().get(0).getQuantity()).isEqualTo(2);
        }

        @Test
        @DisplayName("findByIdWithItems - should return null for non-existent order")
        void findByIdWithItems_NotFound_ReturnsNull() {
            Order order = orderRepository.findByIdWithItems(999999L);

            assertThat(order).isNull();
        }
    }

    // ==========================================
    // Recent Orders Query Tests
    // ==========================================

    @Nested
    @DisplayName("Recent Orders Query Tests")
    class RecentOrdersTests {

        @Test
        @DisplayName("findRecentOrders - should respect limit")
        void findRecentOrders_RespectsLimit() {
            List<Order> recent = orderRepository.findRecentOrders(PageRequest.of(0, 2));

            assertThat(recent).hasSize(2);
        }

        @Test
        @DisplayName("findRecentOrders - should order by created date descending")
        void findRecentOrders_OrderedByDateDesc() {
            List<Order> recent = orderRepository.findRecentOrders(PageRequest.of(0, 10));

            for (int i = 0; i < recent.size() - 1; i++) {
                assertThat(recent.get(i).getCreatedAt())
                        .isAfterOrEqualTo(recent.get(i + 1).getCreatedAt());
            }
        }
    }

    // ==========================================
    // Order Entity Behavior Tests
    // ==========================================

    @Nested
    @DisplayName("Order Entity Tests")
    class EntityTests {

        @Test
        @DisplayName("Order items cascade - adding item should persist")
        void orderItems_Cascade_PersistsItems() {
            Order newOrder = Order.builder()
                    .user(jane)
                    .totalPoints(100)
                    .status(OrderStatus.PENDING)
                    .build();
            
            OrderItem newItem = OrderItem.builder()
                    .order(newOrder)
                    .reward(coffeeMug)
                    .quantity(1)
                    .pointsEach(100)
                    .build();
            newOrder.getItems().add(newItem);
            
            Order saved = orderRepository.save(newOrder);
            entityManager.flush();
            entityManager.clear();

            Order retrieved = orderRepository.findByIdWithItems(saved.getId());
            assertThat(retrieved.getItems()).hasSize(1);
        }

        @Test
        @DisplayName("OrderItem getLineTotal - should calculate correctly")
        void orderItem_GetLineTotal_CalculatesCorrectly() {
            OrderItem item = johnPendingOrder.getItems().get(0);

            assertThat(item.getLineTotal()).isEqualTo(200); // 2 * 100
        }
    }

    // ==========================================
    // Period Analytics Tests
    // ==========================================

    @Nested
    @DisplayName("Period Analytics Tests")
    class PeriodAnalyticsTests {

        @Test
        @DisplayName("getTotalPointsRedeemedInPeriod - should sum delivered orders only")
        void getTotalPointsRedeemedInPeriod_SumsDelivered() {
            LocalDateTime startDate = LocalDateTime.now().minusHours(1);
            LocalDateTime endDate = LocalDateTime.now().plusHours(1);

            Long totalPoints = orderRepository.getTotalPointsRedeemedInPeriod(startDate, endDate);

            // Only johnDeliveredOrder (500 points) should count
            assertThat(totalPoints).isEqualTo(500L);
        }

        @Test
        @DisplayName("getTotalPointsRedeemedInPeriod - should return 0 for empty period")
        void getTotalPointsRedeemedInPeriod_EmptyPeriod_ReturnsZero() {
            LocalDateTime startDate = LocalDateTime.now().plusDays(1);
            LocalDateTime endDate = LocalDateTime.now().plusDays(2);

            Long totalPoints = orderRepository.getTotalPointsRedeemedInPeriod(startDate, endDate);

            assertThat(totalPoints).isEqualTo(0L);
        }
    }
}
