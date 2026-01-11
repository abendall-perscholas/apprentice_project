package com.engagement.repository;

import com.engagement.model.entity.Reward;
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

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Repository layer tests for RewardRepository.
 * 
 * ═══════════════════════════════════════════════════════════════════════════════
 * INSTRUCTOR NOTES - See Module 306: JUnit Testing
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * This test class demonstrates:
 * 
 * 1. @DataJpaTest (Lesson 306.3 - Slice Testing)
 *    - Loads only JPA-related beans (repositories, EntityManager)
 *    - Faster than @SpringBootTest (full context)
 *    - Auto-configures H2 in-memory database
 *    - Each test runs in a transaction and rolls back
 * 
 * 2. TestEntityManager (Lesson 306.3)
 *    - Used to set up test data
 *    - persist() saves entities, flush() forces SQL execution
 *    - Bypasses repository to avoid testing setup logic
 * 
 * 3. @Nested Classes (Lesson 306.2 - Test Organization)
 *    - Groups related tests for better readability
 *    - Each nested class can have its own @BeforeEach
 * 
 * 4. @DisplayName (Lesson 306.2)
 *    - Human-readable test names in reports
 *    - Documents the test's purpose
 * 
 * 5. AssertJ Assertions (Lesson 306.2)
 *    - Fluent API: assertThat(result).hasSize(3).contains(...)
 *    - More readable than JUnit's assertEquals
 * 
 * Test Data Pattern:
 *    - Coffee Mug: 100 pts, Electronics, active, in stock (10)
 *    - Gift Card: 500 pts, Gift Cards, active, in stock (5)
 *    - Headphones: 1000 pts, Electronics, active, in stock (2)
 *    - Old Reward: 50 pts, Misc, INACTIVE
 *    - Out of Stock: 200 pts, Electronics, active, quantity=0
 * 
 * ═══════════════════════════════════════════════════════════════════════════════
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("RewardRepository Tests")
class RewardRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private RewardRepository rewardRepository;

    // Test data fixtures
    private Reward coffeeMug;
    private Reward giftCard;
    private Reward headphones;
    private Reward inactiveReward;
    private Reward outOfStockReward;

    @BeforeEach
    void setUp() {
        // Active, in-stock rewards
        coffeeMug = Reward.builder()
                .name("Coffee Mug")
                .description("Premium ceramic mug with company logo")
                .pointCost(100)
                .quantity(10)
                .category("Electronics")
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

        headphones = Reward.builder()
                .name("Wireless Headphones")
                .description("Bluetooth noise-canceling headphones")
                .pointCost(1000)
                .quantity(2)
                .category("Electronics")
                .isActive(true)
                .build();

        // Inactive reward (should not appear in available queries)
        inactiveReward = Reward.builder()
                .name("Discontinued Item")
                .description("No longer available")
                .pointCost(50)
                .quantity(100)
                .category("Misc")
                .isActive(false)
                .build();

        // Out of stock reward (should not appear in available queries)
        outOfStockReward = Reward.builder()
                .name("Popular Item")
                .description("Currently out of stock")
                .pointCost(200)
                .quantity(0)
                .category("Electronics")
                .isActive(true)
                .build();

        // Persist all test data
        entityManager.persist(coffeeMug);
        entityManager.persist(giftCard);
        entityManager.persist(headphones);
        entityManager.persist(inactiveReward);
        entityManager.persist(outOfStockReward);
        entityManager.flush();
    }

    // ==========================================
    // findAllAvailable Tests
    // ==========================================

    @Nested
    @DisplayName("findAllAvailable Tests")
    class FindAllAvailableTests {

        @Test
        @DisplayName("should return only active rewards with stock")
        void findAllAvailable_ReturnsActiveInStock() {
            List<Reward> available = rewardRepository.findAllAvailable();

            assertThat(available).hasSize(3);
            assertThat(available).extracting(Reward::getName)
                    .containsExactlyInAnyOrder("Coffee Mug", "$25 Gift Card", "Wireless Headphones");
        }

        @Test
        @DisplayName("should exclude inactive rewards")
        void findAllAvailable_ExcludesInactive() {
            List<Reward> available = rewardRepository.findAllAvailable();

            assertThat(available).extracting(Reward::getName)
                    .doesNotContain("Discontinued Item");
        }

        @Test
        @DisplayName("should exclude out of stock rewards")
        void findAllAvailable_ExcludesOutOfStock() {
            List<Reward> available = rewardRepository.findAllAvailable();

            assertThat(available).extracting(Reward::getName)
                    .doesNotContain("Popular Item");
        }

        @Test
        @DisplayName("should order by category then point cost")
        void findAllAvailable_OrderedByCategoryAndCost() {
            List<Reward> available = rewardRepository.findAllAvailable();

            // Electronics first (Coffee Mug 100, Headphones 1000), then Gift Cards
            assertThat(available.get(0).getCategory()).isEqualTo("Electronics");
            assertThat(available.get(0).getPointCost()).isLessThan(available.get(1).getPointCost());
        }

        @Test
        @DisplayName("paginated version should return page of available rewards")
        void findAllAvailable_Paginated_ReturnsPage() {
            Page<Reward> page = rewardRepository.findAllAvailable(PageRequest.of(0, 2));

            assertThat(page.getContent()).hasSize(2);
            assertThat(page.getTotalElements()).isEqualTo(3);
            assertThat(page.getTotalPages()).isEqualTo(2);
        }
    }

    // ==========================================
    // Category Query Tests
    // ==========================================

    @Nested
    @DisplayName("Category Query Tests")
    class CategoryQueryTests {

        @Test
        @DisplayName("findByCategoryIgnoreCase - should find rewards in category")
        void findByCategoryIgnoreCase_FindsMatching() {
            List<Reward> electronics = rewardRepository.findByCategoryIgnoreCase("electronics");

            assertThat(electronics).hasSize(3); // Includes inactive and out of stock
        }

        @Test
        @DisplayName("findByCategoryIgnoreCase - should be case insensitive")
        void findByCategoryIgnoreCase_CaseInsensitive() {
            List<Reward> electronics = rewardRepository.findByCategoryIgnoreCase("ELECTRONICS");

            assertThat(electronics).hasSize(3);
        }

        @Test
        @DisplayName("findAvailableByCategory - should return only available in category")
        void findAvailableByCategory_FiltersCorrectly() {
            List<Reward> electronics = rewardRepository.findAvailableByCategory("Electronics");

            assertThat(electronics).hasSize(2); // Only active with stock
            assertThat(electronics).extracting(Reward::getName)
                    .containsExactlyInAnyOrder("Coffee Mug", "Wireless Headphones");
        }

        @Test
        @DisplayName("findAvailableByCategory - should order by point cost")
        void findAvailableByCategory_OrderedByPointCost() {
            List<Reward> electronics = rewardRepository.findAvailableByCategory("Electronics");

            assertThat(electronics.get(0).getPointCost())
                    .isLessThan(electronics.get(1).getPointCost());
        }

        @Test
        @DisplayName("findAllCategories - should return distinct categories")
        void findAllCategories_ReturnsDistinct() {
            List<String> categories = rewardRepository.findAllCategories();

            assertThat(categories).hasSize(3);
            assertThat(categories).containsExactlyInAnyOrder("Electronics", "Gift Cards", "Misc");
        }
    }

    // ==========================================
    // Affordability Query Tests
    // ==========================================

    @Nested
    @DisplayName("Affordability Query Tests")
    class AffordabilityTests {

        @Test
        @DisplayName("findAffordableRewards - should return rewards at or below budget")
        void findAffordableRewards_WithinBudget() {
            List<Reward> affordable = rewardRepository.findAffordableRewards(500);

            assertThat(affordable).hasSize(2); // Coffee Mug (100) and Gift Card (500)
            assertThat(affordable).extracting(Reward::getPointCost)
                    .allSatisfy(cost -> assertThat(cost).isLessThanOrEqualTo(500));
        }

        @Test
        @DisplayName("findAffordableRewards - should order by point cost descending")
        void findAffordableRewards_OrderedDescending() {
            List<Reward> affordable = rewardRepository.findAffordableRewards(1000);

            // Should be ordered: 1000, 500, 100
            for (int i = 0; i < affordable.size() - 1; i++) {
                assertThat(affordable.get(i).getPointCost())
                        .isGreaterThanOrEqualTo(affordable.get(i + 1).getPointCost());
            }
        }

        @Test
        @DisplayName("findAffordableRewards - should return empty for very low budget")
        void findAffordableRewards_LowBudget_ReturnsEmpty() {
            List<Reward> affordable = rewardRepository.findAffordableRewards(50);

            assertThat(affordable).isEmpty();
        }
    }

    // ==========================================
    // Inventory Query Tests
    // ==========================================

    @Nested
    @DisplayName("Inventory Query Tests")
    class InventoryTests {

        @Test
        @DisplayName("findLowStockRewards - should return rewards below threshold")
        void findLowStockRewards_BelowThreshold() {
            List<Reward> lowStock = rewardRepository.findLowStockRewards(3);

            assertThat(lowStock).hasSize(1); // Only headphones (qty 2)
            assertThat(lowStock.get(0).getName()).isEqualTo("Wireless Headphones");
        }

        @Test
        @DisplayName("findLowStockRewards - should order by quantity ascending")
        void findLowStockRewards_OrderedByQuantity() {
            List<Reward> lowStock = rewardRepository.findLowStockRewards(10);

            assertThat(lowStock).hasSize(3);
            for (int i = 0; i < lowStock.size() - 1; i++) {
                assertThat(lowStock.get(i).getQuantity())
                        .isLessThanOrEqualTo(lowStock.get(i + 1).getQuantity());
            }
        }

        @Test
        @DisplayName("findOutOfStock - should return only zero quantity active rewards")
        void findOutOfStock_ReturnsZeroQuantity() {
            List<Reward> outOfStock = rewardRepository.findOutOfStock();

            assertThat(outOfStock).hasSize(1);
            assertThat(outOfStock.get(0).getName()).isEqualTo("Popular Item");
        }
    }

    // ==========================================
    // Search Query Tests
    // ==========================================

    @Nested
    @DisplayName("Search Query Tests")
    class SearchTests {

        @Test
        @DisplayName("searchByName - should find partial matches")
        void searchByName_PartialMatch() {
            List<Reward> results = rewardRepository.searchByName("Card");

            assertThat(results).hasSize(1);
            assertThat(results.get(0).getName()).isEqualTo("$25 Gift Card");
        }

        @Test
        @DisplayName("searchByName - should be case insensitive")
        void searchByName_CaseInsensitive() {
            List<Reward> results = rewardRepository.searchByName("COFFEE");

            assertThat(results).hasSize(1);
            assertThat(results.get(0).getName()).isEqualTo("Coffee Mug");
        }

        @Test
        @DisplayName("searchByName - should return empty for no matches")
        void searchByName_NoMatch_ReturnsEmpty() {
            List<Reward> results = rewardRepository.searchByName("XYZ123");

            assertThat(results).isEmpty();
        }
    }

    // ==========================================
    // Aggregate Query Tests
    // ==========================================

    @Nested
    @DisplayName("Aggregate Query Tests")
    class AggregateTests {

        @Test
        @DisplayName("countByCategory - should return category counts")
        void countByCategory_ReturnsCounts() {
            List<Object[]> counts = rewardRepository.countByCategory();

            assertThat(counts).isNotEmpty();
            
            // Find Electronics count (should be 2 - only active ones)
            boolean foundElectronics = false;
            for (Object[] row : counts) {
                if ("Electronics".equals(row[0])) {
                    assertThat((Long) row[1]).isEqualTo(2L);
                    foundElectronics = true;
                }
            }
            assertThat(foundElectronics).isTrue();
        }
    }

    // ==========================================
    // Entity Behavior Tests
    // ==========================================

    @Nested
    @DisplayName("Reward Entity Tests")
    class EntityTests {

        @Test
        @DisplayName("isAvailable - should return true for active with stock")
        void isAvailable_ActiveWithStock_ReturnsTrue() {
            assertThat(coffeeMug.isAvailable()).isTrue();
        }

        @Test
        @DisplayName("isAvailable - should return false for inactive")
        void isAvailable_Inactive_ReturnsFalse() {
            assertThat(inactiveReward.isAvailable()).isFalse();
        }

        @Test
        @DisplayName("isAvailable - should return false for out of stock")
        void isAvailable_OutOfStock_ReturnsFalse() {
            assertThat(outOfStockReward.isAvailable()).isFalse();
        }

        @Test
        @DisplayName("hasStock - should check against requested quantity")
        void hasStock_ChecksQuantity() {
            assertThat(coffeeMug.hasStock(5)).isTrue();
            assertThat(coffeeMug.hasStock(10)).isTrue();
            assertThat(coffeeMug.hasStock(11)).isFalse();
        }
    }
}
