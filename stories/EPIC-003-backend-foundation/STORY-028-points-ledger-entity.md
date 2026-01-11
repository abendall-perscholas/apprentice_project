# STORY-028: Create PointsLedger Entity and Repository

**Module:** JDBC and Hibernate (305)  
**Date Range:** 3/13 - 3/18  
**Story Points:** 2

---

## What You're Building

The PointsLedger JPA entity that tracks all point transactions. This entity is append-only (immutable after creation) and supports auditing of point changes.

---

## Deliverables

| File | Purpose |
|------|---------|
| `entity/PointsLedger.java` | JPA entity for point transactions |
| `entity/ReferenceType.java` | Enum for transaction types |
| `repository/PointsLedgerRepository.java` | Data access with aggregation queries |

---

## Entity-to-Table Mapping

```
┌─────────────────────────────────────────────────────────────────────┐
│             PointsLedger.java ←→ points_ledger table                │
├─────────────────────┬───────────────────────────────────────────────┤
│ Java Field          │ Database Column                               │
├─────────────────────┼───────────────────────────────────────────────┤
│ Long id             │ id BIGINT AUTO_INCREMENT                      │
│ User user           │ user_id BIGINT FK                             │
│ Integer pointsChange│ points_change INT (+ or -)                    │
│ String reason       │ reason VARCHAR(255)                           │
│ ReferenceType refType│ reference_type VARCHAR(50)                   │
│ Long referenceId    │ reference_id BIGINT                           │
│ User adminUser      │ admin_user_id BIGINT FK (nullable)            │
│ LocalDateTime createdAt│ created_at TIMESTAMP                       │
└─────────────────────┴───────────────────────────────────────────────┘

Note: No updated_at column - ledger entries are immutable!
```

---

## Acceptance Criteria

```gherkin
Given a points transaction is created
When I save it to the database
Then it should be persisted with a createdAt timestamp
And it should never be updated (immutable)

Given multiple ledger entries exist for a user
When I call sumPointsChangeByUserId(userId)
Then I should get the total of all their transactions

Given I need to see a user's history
When I call findByUserIdOrderByCreatedAtDesc(userId)
Then I should get entries newest first
```

---

## Your Task

### Step 1: Create ReferenceType Enum

**File:** `entity/ReferenceType.java`

```java
package com.company.engagement.entity;

/**
 * Types of point transactions.
 * Used to categorize and link to source records.
 */
public enum ReferenceType {
    SIGNUP_BONUS,    // Points granted on account creation
    MONTHLY_GRANT,   // Recurring points allocation
    RECOGNITION,     // Manager/peer recognition award
    ORDER,           // Points spent on an order
    ORDER_CANCEL,    // Points refunded from cancelled order
    ADJUSTMENT       // Manual admin adjustment
}
```

### Step 2: Create PointsLedger Entity

**File:** `entity/PointsLedger.java`

```java
package com.company.engagement.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "points_ledger")
public class PointsLedger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // TODO: ManyToOne to User (the recipient of points)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "User is required")
    private User user;

    // TODO: Points change (positive = earning, negative = spending)
    @Column(name = "points_change", nullable = false)
    @NotNull(message = "Points change is required")
    private Integer pointsChange;

    // TODO: Human-readable reason
    @Column(name = "reason", nullable = false, length = 255)
    @NotBlank(message = "Reason is required")
    private String reason;

    // TODO: Reference type (what kind of transaction)
    @Enumerated(EnumType.STRING)
    @Column(name = "reference_type", length = 50)
    private ReferenceType referenceType;

    // TODO: Reference ID (e.g., order ID if reference_type = ORDER)
    @Column(name = "reference_id")
    private Long referenceId;

    // TODO: Admin who made the change (nullable for system actions)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_user_id")
    private User adminUser;

    // Timestamp (no updated_at - ledger is immutable)
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // Constructors
    public PointsLedger() {}

    /**
     * Create a system-initiated ledger entry (no admin).
     */
    public PointsLedger(User user, Integer pointsChange, String reason, 
                        ReferenceType referenceType, Long referenceId) {
        this.user = user;
        this.pointsChange = pointsChange;
        this.reason = reason;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
    }

    /**
     * Create an admin-initiated ledger entry.
     */
    public PointsLedger(User user, Integer pointsChange, String reason,
                        ReferenceType referenceType, User adminUser) {
        this.user = user;
        this.pointsChange = pointsChange;
        this.reason = reason;
        this.referenceType = referenceType;
        this.adminUser = adminUser;
    }

    // Factory methods for common operations
    public static PointsLedger signupBonus(User user, int points) {
        return new PointsLedger(user, points, "Welcome signup bonus", 
                               ReferenceType.SIGNUP_BONUS, (Long) null);
    }

    public static PointsLedger orderRedemption(User user, int points, Long orderId) {
        return new PointsLedger(user, -points, "Order #" + orderId + " redemption",
                               ReferenceType.ORDER, orderId);
    }

    public static PointsLedger orderCancellation(User user, int points, Long orderId) {
        return new PointsLedger(user, points, "Order #" + orderId + " cancelled - refund",
                               ReferenceType.ORDER_CANCEL, orderId);
    }

    public static PointsLedger adminAward(User user, int points, String reason, User admin) {
        return new PointsLedger(user, points, reason, ReferenceType.RECOGNITION, admin);
    }

    // TODO: Generate getters (no setters - immutable after creation)
    
    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Integer getPointsChange() {
        return pointsChange;
    }

    public String getReason() {
        return reason;
    }

    public ReferenceType getReferenceType() {
        return referenceType;
    }

    public Long getReferenceId() {
        return referenceId;
    }

    public User getAdminUser() {
        return adminUser;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
```

### Step 3: Create PointsLedgerRepository

**File:** `repository/PointsLedgerRepository.java`

```java
package com.company.engagement.repository;

import com.company.engagement.entity.PointsLedger;
import com.company.engagement.entity.ReferenceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PointsLedgerRepository extends JpaRepository<PointsLedger, Long> {

    /**
     * Get user's transaction history, newest first.
     */
    List<PointsLedger> findByUserIdOrderByCreatedAtDesc(Long userId);

    /**
     * Get limited transaction history (for profile preview).
     */
    List<PointsLedger> findTop10ByUserIdOrderByCreatedAtDesc(Long userId);

    /**
     * Calculate sum of all point changes for a user.
     * Should equal user.pointsBalance if data is consistent.
     */
    @Query("SELECT COALESCE(SUM(pl.pointsChange), 0) FROM PointsLedger pl WHERE pl.user.id = :userId")
    Integer sumPointsChangeByUserId(@Param("userId") Long userId);

    /**
     * Find ledger entries for a specific reference (e.g., all entries for an order).
     */
    List<PointsLedger> findByReferenceTypeAndReferenceId(ReferenceType referenceType, Long referenceId);

    /**
     * Find entries by reference type (for reporting).
     */
    List<PointsLedger> findByReferenceType(ReferenceType referenceType);

    /**
     * Verify data integrity: check if calculated sum matches stored balance.
     */
    @Query("""
        SELECT u.id, u.email, u.pointsBalance, COALESCE(SUM(pl.pointsChange), 0) as calculated
        FROM User u
        LEFT JOIN PointsLedger pl ON u.id = pl.user.id
        GROUP BY u.id
        HAVING u.pointsBalance != COALESCE(SUM(pl.pointsChange), 0)
        """)
    List<Object[]> findIntegrityViolations();
}
```

---

## How This Connects to Frontend

The PointsLedger maps to the profile page's history section:

```typescript
// What the frontend displays
interface PointsTransaction {
  id: number;
  pointsChange: number;  // +500 or -750
  reason: string;        // "Q4 Excellence Award"
  createdAt: string;     // "2024-01-15T10:30:00Z"
}

// Profile page shows:
// ┌─────────────────────────────────────────────────┐
// │ Points History                                  │
// ├─────────────────────────────────────────────────┤
// │ +1000  Welcome signup bonus          Jan 1      │
// │ +500   Q4 Excellence Award           Jan 15     │
// │ -750   Order #42 redemption          Feb 10     │
// └─────────────────────────────────────────────────┘
```

---

## Why Immutable?

Ledger entries should **never be modified** after creation because:
1. **Audit trail** - You need to prove what happened and when
2. **Data integrity** - Changing old entries could hide fraud
3. **Reconciliation** - Sum of entries must always equal balance

To "undo" a transaction, create a new **compensating entry** (e.g., ORDER_CANCEL).

---

## Verification

- [ ] PointsLedger entity compiles
- [ ] ReferenceType enum has all 6 values
- [ ] Repository extends JpaRepository
- [ ] No `setters` for fields after creation
- [ ] No `updated_at` column
- [ ] Factory methods create correct entries

---

## Test Your Work

```java
@DataJpaTest
class PointsLedgerRepositoryTest {

    @Autowired
    private PointsLedgerRepository ledgerRepository;
    
    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldSumPointsCorrectly() {
        // Given
        User user = userRepository.save(new User("test@test.com", "hash", "Test", "User"));
        
        ledgerRepository.save(PointsLedger.signupBonus(user, 1000));
        ledgerRepository.save(PointsLedger.adminAward(user, 500, "Great job!", null));
        ledgerRepository.save(PointsLedger.orderRedemption(user, 750, 1L));

        // When
        Integer sum = ledgerRepository.sumPointsChangeByUserId(user.getId());

        // Then: 1000 + 500 - 750 = 750
        assertThat(sum).isEqualTo(750);
    }

    @Test
    void shouldGetHistoryNewestFirst() {
        // Given
        User user = userRepository.save(new User("test@test.com", "hash", "Test", "User"));
        
        PointsLedger first = ledgerRepository.save(PointsLedger.signupBonus(user, 1000));
        PointsLedger second = ledgerRepository.save(PointsLedger.adminAward(user, 500, "Award", null));

        // When
        List<PointsLedger> history = ledgerRepository.findByUserIdOrderByCreatedAtDesc(user.getId());

        // Then - newest first (second was created later)
        assertThat(history).hasSize(2);
        assertThat(history.get(0).getReason()).isEqualTo("Award");
    }
}
```

---

## Learning Objectives

After completing this story, you should understand:
- [ ] Immutable entity design (no setters, no updated_at)
- [ ] Factory methods for creating entities
- [ ] Aggregate queries with COALESCE for null handling
- [ ] Self-referencing relationships (user and adminUser both reference users)
- [ ] Compensating transactions for "undo" operations
- [ ] Data integrity verification queries
