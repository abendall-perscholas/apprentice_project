# STORY-026: Create Reward Entity and Repository

**Module:** JDBC and Hibernate (305)  
**Date Range:** 3/13 - 3/18  
**Story Points:** 2

---

## What You're Building

The JPA Reward entity that maps to the `rewards` database table, plus a repository with custom queries for filtering and searching the rewards catalog.

---

## Deliverables

| File | Purpose |
|------|---------|
| `entity/Reward.java` | JPA entity mapping to rewards table |
| `repository/RewardRepository.java` | Data access with custom queries |

---

## Entity-to-Table Mapping

```
┌─────────────────────────────────────────────────────────────────────┐
│                  Reward.java ←→ rewards table                       │
├─────────────────────┬───────────────────────────────────────────────┤
│ Java Field          │ Database Column                               │
├─────────────────────┼───────────────────────────────────────────────┤
│ Long id             │ id BIGINT AUTO_INCREMENT                      │
│ String name         │ name VARCHAR(255)                             │
│ String description  │ description TEXT                              │
│ Integer pointCost   │ point_cost INT                                │
│ Integer quantity    │ quantity INT                                  │
│ String imageUrl     │ image_url VARCHAR(500)                        │
│ String category     │ category VARCHAR(100)                         │
│ Boolean isActive    │ is_active BOOLEAN                             │
│ LocalDateTime createdAt│ created_at TIMESTAMP                       │
│ LocalDateTime updatedAt│ updated_at TIMESTAMP                       │
└─────────────────────┴───────────────────────────────────────────────┘
```

---

## Acceptance Criteria

```gherkin
Given a Reward entity is created
When I save it to the database
Then all fields should persist correctly
And timestamps should auto-populate

Given rewards exist in the catalog
When I call findAvailableRewards()
Then I should only get active rewards with quantity > 0

Given rewards have categories
When I call findByCategory("Electronics")
Then I should get only rewards in that category

Given a reward with pointCost 5000
When I search for rewards under 2000 points
Then this reward should not be included
```

---

## Your Task

### Step 1: Create the Reward Entity

**File:** `entity/Reward.java`

```java
package com.company.engagement.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "rewards")
public class Reward {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // TODO: Map name column with NOT NULL
    @Column(name = "name", nullable = false, length = 255)
    @NotBlank(message = "Name is required")
    private String name;

    // TODO: Map description as TEXT (use columnDefinition for large text)
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    // TODO: Map point_cost with validation > 0
    @Column(name = "point_cost", nullable = false)
    @NotNull(message = "Point cost is required")
    @Min(value = 1, message = "Point cost must be at least 1")
    private Integer pointCost;

    // TODO: Map quantity with default 0, must be >= 0
    @Column(name = "quantity", nullable = false)
    @NotNull
    @Min(value = 0, message = "Quantity cannot be negative")
    private Integer quantity = 0;

    // TODO: Map image_url (nullable)
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    // TODO: Map category (nullable, for filtering)
    @Column(name = "category", length = 100)
    private String category;

    // TODO: Map is_active with default true
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    // Timestamps
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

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
    public Reward() {}

    public Reward(String name, String description, Integer pointCost, Integer quantity, String category) {
        this.name = name;
        this.description = description;
        this.pointCost = pointCost;
        this.quantity = quantity;
        this.category = category;
        this.isActive = true;
    }

    // TODO: Generate getters and setters
    
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getPointCost() {
        return pointCost;
    }

    public void setPointCost(Integer pointCost) {
        this.pointCost = pointCost;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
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

    // Helper method: is this reward purchasable?
    public boolean isAvailable() {
        return isActive && quantity > 0;
    }

    // Helper method: can user afford this?
    public boolean canAfford(int userPoints) {
        return userPoints >= pointCost;
    }
}
```

### Step 2: Create the RewardRepository

**File:** `repository/RewardRepository.java`

```java
package com.company.engagement.repository;

import com.company.engagement.entity.Reward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RewardRepository extends JpaRepository<Reward, Long> {

    /**
     * Find all active rewards.
     */
    List<Reward> findByIsActiveTrue();

    /**
     * Find rewards by category.
     */
    List<Reward> findByCategory(String category);

    /**
     * Find active rewards by category.
     */
    List<Reward> findByCategoryAndIsActiveTrue(String category);

    /**
     * Find all available rewards (active and in stock).
     * This is what employees see in the catalog.
     */
    @Query("SELECT r FROM Reward r WHERE r.isActive = true AND r.quantity > 0")
    List<Reward> findAvailableRewards();

    /**
     * Find available rewards in a specific category.
     */
    @Query("SELECT r FROM Reward r WHERE r.isActive = true AND r.quantity > 0 AND r.category = :category")
    List<Reward> findAvailableByCategory(@Param("category") String category);

    /**
     * Find rewards the user can afford.
     */
    @Query("SELECT r FROM Reward r WHERE r.isActive = true AND r.quantity > 0 AND r.pointCost <= :maxPoints")
    List<Reward> findAffordableRewards(@Param("maxPoints") Integer maxPoints);

    /**
     * Get distinct categories for filtering.
     */
    @Query("SELECT DISTINCT r.category FROM Reward r WHERE r.category IS NOT NULL AND r.isActive = true")
    List<String> findDistinctCategories();

    /**
     * Search rewards by name (case-insensitive).
     */
    @Query("SELECT r FROM Reward r WHERE LOWER(r.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) AND r.isActive = true")
    List<Reward> searchByName(@Param("searchTerm") String searchTerm);
}
```

---

## How This Connects to Frontend

The Reward entity maps to your frontend type:

```typescript
// Frontend type (from STORY-004)
interface Reward {
  id: number;
  name: string;
  description?: string;
  pointCost: number;
  quantity: number;
  imageUrl?: string;
  category?: string;
  isActive: boolean;
}
```

The repository methods support these frontend features:
- **Catalog page:** `findAvailableRewards()` → shows purchasable items
- **Category filter:** `findAvailableByCategory()` → filter dropdown
- **Search:** `searchByName()` → search box
- **Affordability:** `findAffordableRewards()` → "Can I afford this?" filter

---

## Verification

- [ ] Reward entity compiles without errors
- [ ] RewardRepository extends JpaRepository
- [ ] Application starts without JPA mapping errors
- [ ] H2 console shows rewards table with correct columns
- [ ] Custom JPQL queries are syntactically correct

---

## Test Your Work

```java
@DataJpaTest
class RewardRepositoryTest {

    @Autowired
    private RewardRepository rewardRepository;

    @Test
    void shouldFindAvailableRewards() {
        // Given - create some rewards
        Reward available = new Reward("Headphones", "Good ones", 5000, 10, "Electronics");
        Reward outOfStock = new Reward("Rare Item", "None left", 1000, 0, "Misc");
        Reward inactive = new Reward("Old Item", "Discontinued", 500, 50, "Misc");
        inactive.setIsActive(false);

        rewardRepository.saveAll(List.of(available, outOfStock, inactive));

        // When
        List<Reward> result = rewardRepository.findAvailableRewards();

        // Then - only the available one should be returned
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Headphones");
    }

    @Test
    void shouldFindDistinctCategories() {
        // Given
        rewardRepository.save(new Reward("Item 1", null, 100, 10, "Electronics"));
        rewardRepository.save(new Reward("Item 2", null, 200, 10, "Electronics"));
        rewardRepository.save(new Reward("Item 3", null, 300, 10, "Gift Cards"));

        // When
        List<String> categories = rewardRepository.findDistinctCategories();

        // Then
        assertThat(categories).containsExactlyInAnyOrder("Electronics", "Gift Cards");
    }
}
```

---

## Learning Objectives

After completing this story, you should understand:
- [ ] JPA entity mapping for nullable fields
- [ ] TEXT column mapping with columnDefinition
- [ ] Bean Validation annotations (@Min, @NotBlank)
- [ ] JPQL custom queries with @Query
- [ ] Query parameters with @Param
- [ ] Spring Data JPA derived query methods
