# Module 305 - JDBC and Hibernate
## Applied Learning: Employee Engagement Platform

> **Teaching Philosophy:** Students learn database connectivity by building the persistence layer for a real application. Each lesson connects theory to the platform they're building.

---

## Module Overview

| Lesson | Topic | Platform Application |
|--------|-------|---------------------|
| 305.1 | Maven Build Tool | Project setup, dependency management |
| 305.2 | Introduction to JDBC | Raw database connectivity concepts |
| 305.3 | DAO Pattern & OOP | Design patterns for data access |
| 305.4 | JPA/Hibernate ORM | Entity mapping, HQL queries |
| 305.5 | Hibernate Relationships | @OneToMany, @ManyToOne mappings |
| 305.6 | Project Lombok | Reducing boilerplate code |
| 305.7 | MySQL Local Development | Docker setup, connection pooling |

---

## Lesson 305.1 - Introduction to Maven Build Tool

### Learning Objectives
- Understand Maven's role in Java project management
- Create a Maven project with proper structure
- Manage dependencies via pom.xml
- Use Maven lifecycle commands

### Lecture Content

#### What is Maven?

Maven is a build automation and dependency management tool. For our Employee Engagement Platform:
- **Build**: Compile Java code, run tests, create JAR files
- **Dependencies**: Automatically download Spring Boot, Hibernate, MySQL drivers
- **Profiles**: Different configurations for local/dev/prod environments

#### Platform pom.xml Walkthrough

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    
    <!-- Parent POM - Inherits Spring Boot defaults -->
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.1</version>
    </parent>
    
    <!-- Project coordinates - uniquely identifies our application -->
    <groupId>com.engagement</groupId>
    <artifactId>employee-engagement-platform</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>Employee Engagement Platform</name>
    
    <properties>
        <java.version>17</java.version>
    </properties>
    
    <dependencies>
        <!-- Spring Boot Web - REST APIs -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        
        <!-- Spring Data JPA - Database ORM -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        
        <!-- MySQL Driver -->
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>
        
        <!-- Testcontainers for integration testing -->
        <dependency>
            <groupId>org.testcontainers</groupId>
            <artifactId>mysql</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
</project>
```

#### Maven Standard Directory Structure

```
backend/
├── pom.xml                              # Project configuration
├── src/
│   ├── main/
│   │   ├── java/                        # Java source code
│   │   │   └── com/engagement/
│   │   │       ├── EngagementApplication.java
│   │   │       ├── model/entity/        # JPA entities
│   │   │       ├── repository/          # Data access
│   │   │       └── service/             # Business logic
│   │   └── resources/
│   │       ├── application.properties   # Configuration
│   │       └── db/                      # SQL scripts
│   └── test/
│       └── java/                        # Test source code
└── target/                              # Build output (generated)
```

#### Essential Maven Commands

```bash
# Clean build output
mvn clean

# Compile source code
mvn compile

# Run tests
mvn test

# Package as JAR
mvn package

# Install to local repository
mvn install

# Combined: clean, compile, test, package
mvn clean package

# Run Spring Boot application
mvn spring-boot:run

# Run with specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

### Guided Lab 305.1.1 - Platform Project Setup

**Objective:** Set up the Employee Engagement Platform Maven project

**Steps:**
1. Create project directory structure
2. Copy pom.xml with all dependencies
3. Create main application class
4. Run `mvn clean install`
5. Verify build succeeds

**Expected Output:**
```
[INFO] BUILD SUCCESS
[INFO] Total time: XX.XXX s
```

---

## Lesson 305.2 - Introduction to JDBC

### Learning Objectives
- Understand JDBC architecture
- Write raw JDBC code for database operations
- Understand why we use ORM instead of raw JDBC
- Appreciate the problems JPA/Hibernate solves

### Lecture Content

#### What is JDBC?

JDBC (Java Database Connectivity) is the standard API for connecting Java to databases. Before we use Hibernate, let's understand what's happening underneath.

#### Raw JDBC Example (The Hard Way)

```java
/**
 * TEACHING EXAMPLE: Raw JDBC approach
 * This shows WHY we use Hibernate/JPA instead!
 */
public class RawJdbcUserRepository {
    
    private static final String URL = "jdbc:mysql://localhost:3306/engagement_db";
    private static final String USER = "root";
    private static final String PASSWORD = "password";
    
    /**
     * Find user by ID using raw JDBC
     * 
     * Problems with this approach:
     * 1. Lots of boilerplate code
     * 2. Manual connection management
     * 3. Manual resource cleanup
     * 4. SQL in Java code
     * 5. Manual mapping to objects
     * 6. No relationship handling
     */
    public User findById(Long id) {
        String sql = "SELECT id, email, first_name, last_name, role, points_balance " +
                     "FROM users WHERE id = ?";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            // Step 1: Load driver (older approach)
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Step 2: Get connection
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            
            // Step 3: Prepare statement (prevents SQL injection)
            stmt = conn.prepareStatement(sql);
            stmt.setLong(1, id);
            
            // Step 4: Execute query
            rs = stmt.executeQuery();
            
            // Step 5: Map results to object
            if (rs.next()) {
                User user = new User();
                user.setId(rs.getLong("id"));
                user.setEmail(rs.getString("email"));
                user.setFirstName(rs.getString("first_name"));
                user.setLastName(rs.getString("last_name"));
                user.setRole(Role.valueOf(rs.getString("role")));
                user.setPointsBalance(rs.getInt("points_balance"));
                return user;
            }
            return null;
            
        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException("Database error", e);
        } finally {
            // Step 6: Close resources (in reverse order!)
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                // Log and ignore
            }
        }
    }
    
    /**
     * Insert user using raw JDBC
     */
    public User save(User user) {
        String sql = "INSERT INTO users (email, password_hash, first_name, last_name, role, points_balance) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, user.getEmail());
            stmt.setString(2, user.getPasswordHash());
            stmt.setString(3, user.getFirstName());
            stmt.setString(4, user.getLastName());
            stmt.setString(5, user.getRole().name());
            stmt.setInt(6, user.getPointsBalance());
            
            stmt.executeUpdate();
            
            // Get generated ID
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setId(keys.getLong(1));
                }
            }
            return user;
            
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save user", e);
        }
    }
}
```

#### Problems with Raw JDBC

| Problem | Description |
|---------|-------------|
| **Boilerplate** | 50+ lines for a simple query |
| **Resource Management** | Must manually close connections |
| **SQL in Code** | Hard to maintain, no IDE help |
| **Manual Mapping** | Map every column to field |
| **No Relationships** | Manually handle joins |
| **No Caching** | Every query hits database |
| **Portability** | SQL syntax varies by database |

#### The Solution: JPA/Hibernate

```java
/**
 * Same functionality with Spring Data JPA
 * Compare this to 50+ lines above!
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // findById(Long id) - automatically provided!
    // save(User user) - automatically provided!
    
    // Custom query - just declare the method signature
    Optional<User> findByEmail(String email);
}
```

### Key JDBC Concepts to Remember

Even though we use JPA, understanding JDBC helps:

1. **Connection**: Channel to database
2. **Statement**: Holds SQL to execute
3. **ResultSet**: Query results (like a cursor)
4. **PreparedStatement**: Parameterized queries (prevents SQL injection!)
5. **Transaction**: Group of operations that succeed or fail together

---

## Lesson 305.3 - DAO Pattern and Object-Oriented Programming

### Learning Objectives
- Understand the Data Access Object (DAO) pattern
- Apply separation of concerns
- Design maintainable data access layers
- Understand how Spring Data JPA implements DAO

### Lecture Content

#### The DAO Pattern

The DAO pattern separates data access logic from business logic.

```
┌─────────────────┐      ┌─────────────────┐      ┌─────────────────┐
│   Controller    │ ──── │     Service     │ ──── │   Repository    │
│   (HTTP Layer)  │      │ (Business Logic)│      │   (Data Access) │
└─────────────────┘      └─────────────────┘      └─────────────────┘
                                                           │
                                                           ▼
                                                  ┌─────────────────┐
                                                  │    Database     │
                                                  └─────────────────┘
```

#### Traditional DAO Interface

```java
/**
 * Generic DAO interface - defines standard operations
 * This is what Spring Data JPA's JpaRepository implements
 */
public interface GenericDao<T, ID> {
    
    T findById(ID id);
    
    List<T> findAll();
    
    T save(T entity);
    
    void delete(T entity);
    
    void deleteById(ID id);
    
    long count();
    
    boolean existsById(ID id);
}

/**
 * User-specific DAO interface - adds custom operations
 */
public interface UserDao extends GenericDao<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    List<User> findByRole(Role role);
    
    List<User> findActiveEmployees();
}
```

#### Platform DAO Implementation with JPA

```java
/**
 * Spring Data JPA eliminates manual DAO implementation!
 * 
 * By extending JpaRepository, we get:
 * - findById(), findAll(), save(), delete() - FREE!
 * - Pagination and sorting - FREE!
 * - Custom queries from method names - FREE!
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    // Spring Data generates implementation from method name!
    Optional<User> findByEmailIgnoreCase(String email);
    
    // Query by multiple criteria
    List<User> findByRoleAndIsActiveTrue(Role role);
    
    // Custom JPQL query when method name gets complex
    @Query("SELECT u FROM User u WHERE u.role = 'EMPLOYEE' AND u.isActive = true")
    List<User> findAllActiveEmployees();
    
    // Native SQL when needed (avoid if possible)
    @Query(value = "SELECT * FROM users WHERE points_balance > ?1", nativeQuery = true)
    List<User> findUsersWithPointsAbove(int threshold);
}
```

#### Why Separation of Concerns Matters

```java
/**
 * BAD: Business logic mixed with data access
 */
@RestController
public class BadUserController {
    
    @Autowired
    private EntityManager entityManager;
    
    @PostMapping("/users/{id}/award-points")
    public User awardPoints(@PathVariable Long id, @RequestBody int points) {
        // Business logic in controller!
        User user = entityManager.find(User.class, id);
        if (user == null) throw new RuntimeException("Not found");
        if (points < 0) throw new RuntimeException("Invalid points");
        
        user.setPointsBalance(user.getPointsBalance() + points);
        entityManager.merge(user);
        
        // Audit logging mixed in!
        PointsLedger ledger = new PointsLedger();
        ledger.setUser(user);
        ledger.setPointsChange(points);
        entityManager.persist(ledger);
        
        return user;
    }
}

/**
 * GOOD: Properly separated layers
 */
@RestController
@RequestMapping("/api/users")
public class UserController {
    
    private final PointsService pointsService;  // Inject service, not repo
    
    @PostMapping("/{id}/award-points")
    public ResponseEntity<UserResponse> awardPoints(
            @PathVariable Long id,
            @RequestBody @Valid PointsAwardRequest request) {
        
        // Controller is thin - just handles HTTP
        UserResponse response = pointsService.awardPoints(id, request);
        return ResponseEntity.ok(response);
    }
}

@Service
public class PointsService {
    
    private final UserRepository userRepository;
    private final PointsLedgerRepository ledgerRepository;
    
    @Transactional  // Business operation as single transaction
    public UserResponse awardPoints(Long userId, PointsAwardRequest request) {
        // Business logic in service
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        
        validatePointsAward(request);  // Validation logic
        
        user.addPoints(request.getPoints());  // Domain logic on entity
        
        // Audit trail
        PointsLedger ledger = PointsLedger.forAward(user, request.getPoints(), 
                                                     request.getReason(), 
                                                     getCurrentAdmin());
        ledgerRepository.save(ledger);
        
        return UserResponse.fromEntity(user);
    }
}
```

---

## Lesson 305.4 - Object-Relational Mapping with JPA/Hibernate

### Learning Objectives
- Understand ORM concepts
- Map Java classes to database tables
- Write entity classes with JPA annotations
- Use Hibernate Query Language (HQL)

### Lecture Content

#### What is ORM?

Object-Relational Mapping bridges the gap between:
- **Object-oriented** Java (classes, inheritance, collections)
- **Relational** databases (tables, columns, foreign keys)

#### Platform Entity: User

```java
package com.engagement.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

/**
 * User entity - maps to 'users' table
 * 
 * JPA Annotations explained:
 * @Entity       - Marks class as database entity
 * @Table        - Specifies table name
 * @Id           - Marks primary key field
 * @GeneratedValue - Auto-generate ID values
 * @Column       - Maps field to column (optional if names match)
 * @Enumerated   - How to store enum (STRING vs ORDINAL)
 */
@Entity
@Table(name = "users")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Column(nullable = false, unique = true, length = 255)
    private String email;
    
    @NotBlank(message = "Password is required")
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;
    
    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;
    
    @Enumerated(EnumType.STRING)  // Store as "ADMIN" not 0
    @Column(nullable = false, length = 20)
    @Builder.Default
    private Role role = Role.EMPLOYEE;
    
    @Min(value = 0, message = "Points cannot be negative")
    @Column(name = "points_balance", nullable = false)
    @Builder.Default
    private Integer pointsBalance = 0;
    
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
}
```

#### JPA Annotation Reference

| Annotation | Purpose | Example |
|------------|---------|---------|
| `@Entity` | Marks class as entity | `@Entity` |
| `@Table(name="x")` | Specifies table name | `@Table(name = "users")` |
| `@Id` | Primary key | `@Id private Long id;` |
| `@GeneratedValue` | Auto-increment | `@GeneratedValue(strategy = IDENTITY)` |
| `@Column` | Column mapping | `@Column(name = "first_name")` |
| `@Enumerated` | Enum storage | `@Enumerated(EnumType.STRING)` |
| `@Temporal` | Date/time type | `@Temporal(TemporalType.TIMESTAMP)` |
| `@Transient` | Exclude from DB | `@Transient private String tempData;` |

#### HQL (Hibernate Query Language)

HQL is like SQL but uses entity/field names instead of table/column names.

```java
@Repository
public interface RewardRepository extends JpaRepository<Reward, Long> {
    
    // Method name query (Spring Data magic)
    List<Reward> findByIsActiveTrueAndQuantityGreaterThan(int minQuantity);
    
    // JPQL/HQL query - uses entity names
    @Query("SELECT r FROM Reward r WHERE r.isActive = true AND r.quantity > 0")
    List<Reward> findAllAvailable();
    
    // JPQL with parameters
    @Query("SELECT r FROM Reward r WHERE r.category = :category AND r.pointCost <= :maxCost")
    List<Reward> findAffordableByCategory(
        @Param("category") String category, 
        @Param("maxCost") int maxCost
    );
    
    // Aggregate query
    @Query("SELECT r.category, COUNT(r), AVG(r.pointCost) FROM Reward r " +
           "WHERE r.isActive = true GROUP BY r.category")
    List<Object[]> getCategoryStatistics();
}
```

#### Entity Lifecycle

```
┌──────────────┐     persist()     ┌──────────────┐
│  Transient   │ ────────────────► │   Managed    │
│  (new User())│                   │ (in context) │
└──────────────┘                   └──────────────┘
                                          │
                                          │ flush()/commit()
                                          ▼
                                   ┌──────────────┐
       merge() ◄─────────────────  │  Detached    │
                                   │ (after close)│
                                   └──────────────┘
                                          │
                                          │ remove()
                                          ▼
                                   ┌──────────────┐
                                   │   Removed    │
                                   │              │
                                   └──────────────┘
```

### Guided Lab 305.4.1 - Creating Platform Entities

**Objective:** Create JPA entities for the Employee Engagement Platform

**Tasks:**
1. Create `User` entity with all fields
2. Create `Reward` entity with validation
3. Create `Order` entity
4. Test with MySQL Workbench or DBeaver

---

## Lesson 305.5 - Hibernate Mapping and Relationships

### Learning Objectives
- Implement @OneToMany and @ManyToOne relationships
- Implement @OneToOne and @ManyToMany relationships
- Understand fetch types (LAZY vs EAGER)
- Handle bidirectional relationships

### Lecture Content

#### Platform Relationships

```
User ──────┬──── 1:N ────► Order ──────┬──── 1:N ────► OrderItem
           │                           │
           │                           │
           └──── 1:N ────► PointsLedger                    │
                                                           │
                                              ManyToOne ◄──┘
                                                           │
                                                           ▼
                                                        Reward
```

#### @ManyToOne - OrderItem to Order

```java
@Entity
@Table(name = "order_items")
public class OrderItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * Many OrderItems belong to One Order
     * 
     * FetchType.LAZY: Don't load Order until accessed
     * @JoinColumn: Specifies the foreign key column
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reward_id", nullable = false)
    private Reward reward;
    
    private Integer quantity;
    private Integer pointsEach;
}
```

#### @OneToMany - Order to OrderItems

```java
@Entity
@Table(name = "orders")
public class Order extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    /**
     * One Order has Many OrderItems
     * 
     * mappedBy: The field in OrderItem that owns the relationship
     * cascade: Operations propagate to children
     * orphanRemoval: Delete items when removed from list
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();
    
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    
    private Integer totalPoints;
    
    /**
     * Helper method - maintains bidirectional relationship
     */
    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);  // Set the back-reference!
    }
    
    public void removeItem(OrderItem item) {
        items.remove(item);
        item.setOrder(null);
    }
}
```

#### Cascade Types Explained

| Cascade Type | Meaning | Use Case |
|--------------|---------|----------|
| `PERSIST` | Save children when parent saved | Always with owned entities |
| `MERGE` | Update children when parent updated | Always with owned entities |
| `REMOVE` | Delete children when parent deleted | Order → OrderItems |
| `REFRESH` | Refresh children when parent refreshed | Rarely needed |
| `DETACH` | Detach children when parent detached | Rarely needed |
| `ALL` | All of the above | Convenient default |

#### Fetch Types: LAZY vs EAGER

```java
// EAGER: Always load related entities (N+1 problem!)
@ManyToOne(fetch = FetchType.EAGER)
private User user;  // Loaded immediately with Order

// LAZY: Load only when accessed (preferred)
@ManyToOne(fetch = FetchType.LAZY)
private User user;  // Loaded when getUser() called

// Solving N+1 with JOIN FETCH
@Query("SELECT o FROM Order o " +
       "JOIN FETCH o.user " +
       "JOIN FETCH o.items i " +
       "JOIN FETCH i.reward " +
       "WHERE o.id = :orderId")
Order findByIdWithDetails(@Param("orderId") Long orderId);
```

### Guided Lab 305.5.1 - Implementing Relationships

**Objective:** Complete Order-OrderItem-Reward relationships

**Tasks:**
1. Add @OneToMany to Order for items
2. Add @ManyToOne to OrderItem for order and reward
3. Implement helper methods for bidirectional sync
4. Write repository query with JOIN FETCH
5. Test with sample data

---

## Lesson 305.6 - Project Lombok

### Learning Objectives
- Reduce boilerplate with Lombok annotations
- Understand Lombok best practices
- Know when NOT to use Lombok

### Lecture Content

#### Lombok Annotations for Entities

```java
/**
 * Without Lombok: 150+ lines
 * With Lombok: ~40 lines
 */
@Entity
@Table(name = "rewards")
@Getter                    // Generates all getters
@Setter                    // Generates all setters
@NoArgsConstructor         // Required by JPA
@AllArgsConstructor        // Constructor with all fields
@Builder                   // Builder pattern
@ToString(exclude = "orderItems")  // Exclude to avoid circular reference
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Reward extends BaseEntity {
    
    @EqualsAndHashCode.Include  // Only use ID for equals/hashCode
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    private String description;
    private Integer pointCost;
    
    @Builder.Default  // Set default in builder
    private Integer quantity = 0;
    
    @Builder.Default
    private Boolean isActive = true;
    
    @OneToMany(mappedBy = "reward")
    @Builder.Default
    @ToString.Exclude  // Exclude from toString
    private List<OrderItem> orderItems = new ArrayList<>();
}
```

#### Lombok Quick Reference

| Annotation | Generates |
|------------|-----------|
| `@Getter` | All getter methods |
| `@Setter` | All setter methods |
| `@ToString` | toString() method |
| `@EqualsAndHashCode` | equals() and hashCode() |
| `@NoArgsConstructor` | No-argument constructor |
| `@AllArgsConstructor` | All-argument constructor |
| `@RequiredArgsConstructor` | Constructor for final fields |
| `@Builder` | Builder pattern |
| `@Data` | Getter + Setter + ToString + EqualsAndHashCode + RequiredArgsConstructor |
| `@Value` | Immutable version of @Data |
| `@Slf4j` | Logger field |

#### Lombok Pitfalls

```java
// BAD: @Data on entities causes problems
@Data  // Don't use on JPA entities!
@Entity
public class User {
    @OneToMany(mappedBy = "user")
    private List<Order> orders;  // Stack overflow in toString()!
}

// GOOD: Explicit annotations with exclusions
@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = {"orders", "pointsTransactions"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
public class User {
    @EqualsAndHashCode.Include
    @Id
    private Long id;
    
    @OneToMany(mappedBy = "user")
    private List<Order> orders;
}
```

---

## Lesson 305.7 - MySQL Local Development

### Learning Objectives
- Run MySQL locally using Docker
- Configure Spring Boot for MySQL
- Understand connection pooling with HikariCP
- Use Testcontainers for integration tests

### Lecture Content

#### Why MySQL for All Environments?

| Approach | Old Way (H2 local) | Best Practice (MySQL everywhere) |
|----------|-------------------|----------------------------------|
| Consistency | Different SQL dialects | Same behavior everywhere |
| Bugs | "Works on my machine" | Catch issues early |
| Learning | Artificial environment | Real-world experience |
| Testing | Fast but unrealistic | Testcontainers = real MySQL |

> **INSTRUCTOR NOTE:** Using the same database in development and production eliminates an entire class of bugs. Docker makes this trivial.

#### Running MySQL with Docker

```bash
# Start MySQL container for local development
docker run -d --name mysql-local \
  -p 3306:3306 \
  -e MYSQL_ROOT_PASSWORD=password \
  -e MYSQL_DATABASE=employee_engagement \
  mysql:8.0

# Verify it's running
docker ps

# View logs
docker logs mysql-local

# Connect via CLI (optional)
docker exec -it mysql-local mysql -uroot -ppassword employee_engagement
```

#### Platform MySQL Configuration

```properties
# application-local.properties

# MySQL Database (Local Docker)
spring.datasource.url=jdbc:mysql://${DB_HOST:localhost}:${DB_PORT:3306}/${DB_NAME:employee_engagement}?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:password}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# Connection Pool (HikariCP - Spring Boot default)
spring.datasource.hikari.maximum-pool-size=5
spring.datasource.hikari.minimum-idle=2
spring.datasource.hikari.connection-timeout=30000

# JPA / Hibernate Settings
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

#### HikariCP Connection Pooling

Connection pooling reuses database connections instead of creating new ones:

```
┌─────────────────────────────────────────────┐
│              Application Server             │
│  ┌─────────────────────────────────────┐   │
│  │         HikariCP Pool               │   │
│  │  ┌────┐ ┌────┐ ┌────┐ ┌────┐ ┌────┐│   │
│  │  │Conn│ │Conn│ │Conn│ │Conn│ │Conn││   │
│  │  └──┬─┘ └──┬─┘ └──┬─┘ └──┬─┘ └──┬─┘│   │
│  └─────┼─────┼──────┼──────┼──────┼───┘   │
└────────┼─────┼──────┼──────┼──────┼───────┘
         └─────┴──────┴──────┴──────┘
                      │
              ┌───────▼───────┐
              │    MySQL      │
              └───────────────┘
```

| Setting | Default | Our Value | Purpose |
|---------|---------|-----------|--------|
| maximum-pool-size | 10 | 5 | Max connections |
| minimum-idle | Same as max | 2 | Always-ready connections |
| connection-timeout | 30000 | 30000 | Wait time for connection |

#### Testcontainers for Integration Tests

Testcontainers spins up real MySQL in Docker for tests:

```java
// application-test.properties
spring.datasource.url=jdbc:tc:mysql:8.0:///test_db
spring.datasource.driver-class-name=org.testcontainers.jdbc.ContainerDatabaseDriver
```

The `jdbc:tc:` prefix tells Testcontainers to:
1. Pull MySQL 8.0 Docker image (if not cached)
2. Start a container before tests
3. Create the database
4. Provide connection to tests
5. Destroy container after tests

> **INSTRUCTOR NOTE:** Testcontainers requires Docker running. CI/CD pipelines (GitHub Actions, CodeBuild) support Docker natively.

#### GUI Database Tools

For visual database exploration, students can use:

1. **MySQL Workbench** - Official MySQL GUI
2. **DBeaver** - Free, multi-database tool
3. **DataGrip** - JetBrains (IDE integration)
4. **VS Code Extensions** - MySQL extension

```bash
# Connect with any tool using:
# Host: localhost
# Port: 3306
# Database: employee_engagement
# Username: root
# Password: password
```

---

## Module 305 Assessments

### Knowledge-Based Assessment (KBA 305)

1. Explain the difference between JDBC and JPA/Hibernate
2. What is the DAO pattern and why is it important?
3. Describe the JPA entity lifecycle states
4. When should you use LAZY vs EAGER fetch type?
5. What problems does the N+1 query cause and how do you solve it?

### Skills-Based Assessment (SBA 305)

Create the complete persistence layer for a new feature:

1. Design entity for "Achievement" (badges employees can earn)
2. Map relationship to User (many-to-many)
3. Create AchievementRepository with custom queries
4. Write integration test for the repository
5. Demonstrate with sample data in MySQL (via Docker)
