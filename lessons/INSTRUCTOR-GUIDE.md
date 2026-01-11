# Instructor Guide: Employee Engagement Platform
## Lesson-to-Code Mapping Reference

> **Purpose:** This guide maps each curriculum module/lesson to specific files in the Employee Engagement Platform codebase. Use this when teaching to show students real working examples of concepts.

---

## Quick Navigation

| Module | Topic | Days | Primary Code Location |
|--------|-------|------|----------------------|
| [302](#module-302---git) | Git Workflows | 3 | `302_Git/` exercises |
| [304](#module-304---sql-foundations) | SQL Foundations | 4 | `backend/src/.../model/entity/` |
| [305](#module-305---jdbc--hibernate) | JDBC & Hibernate | 4 | `backend/src/.../repository/` |
| [306](#module-306---junit-testing) | JUnit Testing | 2 | `backend/src/test/` |
| [307](#module-307---html-css) | HTML/CSS & Accessibility | 4 | `frontend/src/styles/`, `frontend/src/components/` |
| [309](#module-309---spring-boot) | Spring Boot (incl. Security & Rate Limiting) | 10 | `backend/src/.../service/`, `controller/`, `security/` |
| [310](#module-310---web-services) | Web Services | 2 | `backend/src/.../controller/` |
| [317](#module-317---typescript) | TypeScript | 2 | `frontend/src/types/` |
| [320H](#module-320h---react) | React (incl. useMemo/useCallback) | 10 | `frontend/src/` |
| [311](#module-311---cicd) | CI/CD (Jenkins + AWS CodePipeline + SonarQube) | 2 | `stories/EPIC-004-devops-deployment.md` |
| [312](#module-312---aws--terraform) | AWS & Terraform (incl. CloudWatch) | 4 | `stories/EPIC-004-devops-deployment.md` |

---

## Module 302 - Git

### Lesson Mapping

| Lesson | Topic | Exercise File |
|--------|-------|---------------|
| 302.1.1 | Git Setup | [Exercise-1-Git-Basics.md](../../302_Git/Exercise-1-Git-Basics.md) |
| 302.1.2 | First Repository | [Exercise-2-First-Repository.md](../../302_Git/Exercise-2-First-Repository.md) |
| 302.1.2 | Branching | [Exercise-3-Branching.md](../../302_Git/Exercise-3-Branching.md) |
| 302.1.2 | GitHub Collaboration | [Exercise-4-GitHub-Collaboration.md](../../302_Git/Exercise-4-GitHub-Collaboration.md) |
| 302.1.2 | Assessment | [Exercise-5-Git-Challenge.md](../../302_Git/Exercise-5-Git-Challenge.md) |

### Teaching Points

- **All exercises use the Employee Engagement Platform as context**
- Branch naming: `feature/rewards-catalog`, `feature/STORY-015-points-display`
- Commit messages reference STORY numbers: `"STORY-015: Add reward filtering"`
- Demonstrates real team workflow students will use throughout bootcamp

---

## Module 304 - SQL Foundations

### Lesson File
📄 **[module-304-platform-lessons.md](sql/sql_content/module-304-platform-lessons.md)**

### Lesson-to-Code Mapping

| Lesson | Topic | Platform Code Files |
|--------|-------|---------------------|
| **304.1** | Normalization & ER Diagrams | Conceptual - see lesson file ER diagram |
| **304.2** | DDL (CREATE, ALTER) | Schema derived from JPA entities (see 305) |
| **304.3** | DML (INSERT, UPDATE, DELETE) | Data seeding in `DataInitializer.java` |
| **304.4** | SELECT & JOINs | Custom queries in repository interfaces |
| **304.5** | Subqueries & Aggregates | Analytics queries in `OrderRepository.java` |

### Key Entity Relationships (ER Diagram in Code)

| Relationship | Type | Entity Files |
|--------------|------|--------------|
| User → Orders | One-to-Many | `User.java` → `Order.java` |
| Order → OrderItems | One-to-Many | `Order.java` → `OrderItem.java` |
| OrderItem → Reward | Many-to-One | `OrderItem.java` → `Reward.java` |
| User → PointsLedger | One-to-Many | `User.java` → `PointsLedger.java` |

### Show Students

```
backend/src/main/java/com/engagement/model/entity/
├── BaseEntity.java       ← Shared ID, timestamps (DRY principle)
├── User.java             ← Users table with role enum
├── Reward.java           ← Rewards catalog
├── Order.java            ← Order header
├── OrderItem.java        ← Order line items (junction table pattern)
└── PointsLedger.java     ← Points audit trail
```

---

## Module 305 - JDBC & Hibernate

### Lesson File
📄 **[module-305-platform-lessons.md](backend/jdbc_hibernate/module-305-platform-lessons.md)**

### Lesson-to-Code Mapping

| Lesson | Topic | Platform Code Files |
|--------|-------|---------------------|
| **305.1** | Maven Build Tool | [pom.xml](../../backend/pom.xml) |
| **305.2** | JDBC Introduction | Conceptual - Spring abstracts JDBC |
| **305.3** | DAO Pattern | Repository interfaces follow DAO pattern |
| **305.4** | JPA/Hibernate ORM | All `entity/*.java` files |
| **305.5** | Entity Relationships | `Order.java` (cascade, fetch types) |
| **305.6** | Project Lombok | All entities use `@Builder`, `@Getter`, etc. |
| **305.7** | MySQL Local Setup | `application-local.properties` + Docker |

### Code Examples to Show

#### 305.1 - Maven (pom.xml)
```
backend/pom.xml
├── spring-boot-starter-data-jpa    ← Hibernate included
├── spring-boot-starter-security    ← JWT auth
├── mysql-connector-j               ← MySQL for all environments
├── testcontainers-mysql            ← Integration testing
└── lombok                          ← Code generation
```

#### 305.4 - JPA Entity Annotations
📄 **Show:** `backend/src/main/java/com/engagement/model/entity/User.java`
- `@Entity`, `@Table`
- `@Column` with constraints
- `@Enumerated` for Role
- `@Builder.Default` for default values

#### 305.5 - Relationships
📄 **Show:** `backend/src/main/java/com/engagement/model/entity/Order.java`
- `@ManyToOne(fetch = FetchType.LAZY)` - explain LAZY vs EAGER
- `@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)`
- INSTRUCTOR NOTES embedded in code comments

#### 305.6 - Spring Data Repositories
📄 **Show:** `backend/src/main/java/com/engagement/repository/UserRepository.java`
- Query derivation: `findByEmailIgnoreCase()`
- `@Query` annotation for custom JPQL
- INSTRUCTOR NOTES explain each pattern

---

## Module 306 - JUnit Testing

### Lesson File
📄 **[module-306-platform-lessons.md](backend/junit_content/module-306-platform-lessons.md)**

### Test Files Mapping

| Test Class | Tests For | Key Concepts |
|------------|-----------|--------------|
| [UserRepositoryTest.java](../../backend/src/test/java/com/engagement/repository/UserRepositoryTest.java) | UserRepository | `@DataJpaTest`, `@BeforeEach`, entity behavior tests |
| [RewardRepositoryTest.java](../../backend/src/test/java/com/engagement/repository/RewardRepositoryTest.java) | RewardRepository | `@Nested` classes, category/inventory tests |
| [OrderRepositoryTest.java](../../backend/src/test/java/com/engagement/repository/OrderRepositoryTest.java) | OrderRepository | Date range queries, aggregates, fetch joins |

### Teaching Concepts in Tests

| Concept | Where to Find |
|---------|---------------|
| Test naming: `Method_Scenario_Expected` | All test methods |
| AAA Pattern (Arrange-Act-Assert) | All test methods |
| `@Nested` for grouping | `RewardRepositoryTest.java` |
| `@DisplayName` for readability | All test classes |
| `TestEntityManager` for setup | All repository tests |
| AssertJ fluent assertions | `assertThat().isEqualTo()` |
| Testing entity behavior | `canAfford()`, `isAvailable()` tests |

### Show Students

```
backend/src/test/java/com/engagement/repository/
├── UserRepositoryTest.java     ← 12 tests, entity behavior
├── RewardRepositoryTest.java   ← 20+ tests, @Nested organization
└── OrderRepositoryTest.java    ← 18+ tests, relationship testing
```

---

## Module 309 - Spring Boot

### Lesson File
📄 **[module-309-platform-lessons.md](backend/javaEE_spring_boot_content/module-309-platform-lessons.md)**

### Lesson-to-Code Mapping

| Lesson | Topic | Platform Code Files |
|--------|-------|---------------------|
| **309.1** | Spring Boot Fundamentals | [EngagementApplication.java](../../backend/src/main/java/com/engagement/EngagementApplication.java) |
| **309.2** | IoC & Dependency Injection | All `@Service`, `@Repository`, `@Controller` classes |
| **309.3** | DTOs (Data Transfer Objects) | `backend/src/.../dto/` directory |
| **309.4** | Service Layer Design | `backend/src/.../service/` directory |
| **309.5** | REST Controllers | `backend/src/.../controller/` directory |
| **309.6** | Exception Handling | `backend/src/.../exception/` directory |
| **309.7** | Spring Security & JWT | `backend/src/.../security/` directory |

### Detailed File Mapping

#### 309.1 - Application Startup
📄 **Show:** `EngagementApplication.java`
- `@SpringBootApplication` annotation breakdown
- `@EnableJpaAuditing` for timestamps

#### 309.2 - Dependency Injection
📄 **Show:** Any service class (e.g., `OrderService.java`)
```java
@Service
public class OrderService {
    private final OrderRepository orderRepository;  // Injected
    private final UserRepository userRepository;    // Injected
    private final PointsService pointsService;      // Injected
    
    public OrderService(...) { }  // Constructor injection
}
```

#### 309.3 - DTOs
```
backend/src/main/java/com/engagement/dto/
├── request/
│   ├── CreateUserRequest.java
│   ├── CreateOrderRequest.java
│   ├── AwardPointsRequest.java
│   └── LoginRequest.java
└── response/
    ├── UserResponse.java
    ├── OrderResponse.java
    ├── RewardResponse.java
    └── AuthResponse.java
```

#### 309.4 - Service Layer
```
backend/src/main/java/com/engagement/service/
├── AuthService.java      ← JWT token generation/validation
├── UserService.java      ← User CRUD, password hashing
├── RewardService.java    ← Reward catalog management
├── OrderService.java     ← Order processing, status transitions
└── PointsService.java    ← Points awarding, ledger entries
```

**Key Teaching Points:**
- Business logic belongs in services, NOT controllers
- Services coordinate multiple repositories
- Transaction boundaries (`@Transactional`)

#### 309.5 - REST Controllers
```
backend/src/main/java/com/engagement/controller/
├── AuthController.java     ← POST /api/auth/login, /register
├── UserController.java     ← CRUD /api/users
├── RewardController.java   ← CRUD /api/rewards
├── OrderController.java    ← /api/orders with status transitions
└── PointsController.java   ← POST /api/points/award
```

**Key Teaching Points:**
- Controllers are thin - just HTTP handling
- Proper use of `@GetMapping`, `@PostMapping`, etc.
- `ResponseEntity` for status codes
- `@Valid` for input validation

#### 309.6 - Exception Handling
```
backend/src/main/java/com/engagement/exception/
├── GlobalExceptionHandler.java     ← @ControllerAdvice
├── ResourceNotFoundException.java
├── DuplicateResourceException.java
├── InsufficientPointsException.java
└── ErrorResponse.java              ← Standard error format
```

#### 309.7 - Security
```
backend/src/main/java/com/engagement/security/
├── SecurityConfig.java           ← Security filter chain
├── JwtTokenProvider.java         ← Token generation/parsing
├── JwtAuthenticationFilter.java  ← Request filter
└── CustomUserDetailsService.java ← Load user for auth
```

---

## Module 310 - Web Services

### Lesson File
📄 **[module-310-platform-lessons.md](backend/web_services_and_microservices_content/module-310-platform-lessons.md)**

### Lesson-to-Code Mapping

| Lesson | Topic | Platform Code Files |
|--------|-------|---------------------|
| **310.1** | REST vs SOAP | All controller endpoints demonstrate REST |
| **310.2** | Microservices (Conceptual) | Platform is monolith but structured for future split |
| **310.3** | CORS Configuration | [SecurityConfig.java](../../backend/src/main/java/com/engagement/security/SecurityConfig.java) |

### API Design in Platform

**Show Students:** Full REST API design in controllers

| Resource | Endpoint Pattern | Controller |
|----------|-----------------|------------|
| Users | `/api/users`, `/api/users/{id}` | `UserController.java` |
| Rewards | `/api/rewards`, `/api/rewards/{id}` | `RewardController.java` |
| Orders | `/api/orders`, `/api/orders/{id}/status` | `OrderController.java` |
| Points | `/api/points/award`, `/api/points/ledger` | `PointsController.java` |
| Auth | `/api/auth/login`, `/api/auth/register` | `AuthController.java` |

### CORS Configuration
📄 **Show:** CORS settings in `SecurityConfig.java`
```java
.cors(cors -> cors.configurationSource(request -> {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOrigins(List.of("http://localhost:5173"));
    config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
    // ...
}))
```

---

## Module 317 - TypeScript

### Lesson File
📄 **[typescript_lessons.md](frontend/react_typescript/typescript_lessons.md)**

### Code Location
```
frontend/src/types/
├── index.ts          ← All TypeScript interfaces
```

### Types in Platform

| Interface | Purpose | Lesson Concept |
|-----------|---------|----------------|
| `User` | User entity shape | Object types |
| `Reward` | Reward catalog item | Optional properties (`imageUrl?`) |
| `Order` | Order with status | Union types (`OrderStatus`) |
| `CartItem` | Shopping cart item | Extends/combines types |
| `AuthContextType` | Context typing | Generic types |
| `ApiError` | Error response shape | Type guards |

### Show Students

📄 **File:** `frontend/src/types/index.ts`
```typescript
export interface User {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  role: 'ADMIN' | 'EMPLOYEE';  // Union type
  pointsBalance: number;
  isActive: boolean;
}

export interface Reward {
  id: number;
  name: string;
  description?: string;  // Optional
  pointCost: number;
  quantity: number;
  imageUrl?: string;     // Optional
  category?: string;     // Optional
  isActive: boolean;
}
```

---

## Module 320H - React

### Lesson File
📄 **[react_lessons.md](frontend/react_typescript/react_lessons.md)**
📄 **[project_code_examples.md](frontend/react_typescript/project_code_examples.md)**

### Lesson-to-Code Mapping

| Lesson | Topic | Platform Code Files |
|--------|-------|---------------------|
| **320H.1** | Introduction to React | `App.tsx`, `main.tsx` |
| **320H.2** | State and Props | All components use props |
| **320H.3** | useState Hook | `CartPage.tsx`, `RewardsPage.tsx` |
| **320H.4** | Thinking in React | Component structure |
| **320H.5** | Interactive Components | Form handling in Auth pages |
| **320H.6** | useRef Hook | Form inputs in `LoginPage.tsx` |
| **320H.7** | useEffect Hook | Data fetching in all pages |
| **320H.8** | React Router | `App.tsx` routing setup |
| **320H.9** | useReducer Hook | Could be used for cart state |
| **320H.10** | useContext Hook | `AuthContext.tsx`, `CartContext.tsx` |

### Detailed File Mapping

#### 320H.1-2 - Component Structure
```
frontend/src/
├── App.tsx                    ← Main app with routing
├── main.tsx                   ← React entry point
├── components/
│   ├── common/
│   │   ├── Button.tsx         ← Reusable button
│   │   ├── Card.tsx           ← Reusable card
│   │   ├── Toast.tsx          ← Notifications
│   │   └── ProtectedRoute.tsx ← Auth guard
│   ├── layout/
│   │   ├── Navbar.tsx         ← Navigation
│   │   └── Footer.tsx         ← Footer
│   └── rewards/
│       └── RewardCard.tsx     ← Reward display component
```

#### 320H.3 - useState
📄 **Show:** `frontend/src/pages/Cart/CartPage.tsx`
```typescript
const [isLoading, setIsLoading] = useState(false);
const [isCheckingOut, setIsCheckingOut] = useState(false);
```

📄 **Show:** `frontend/src/pages/Rewards/RewardsPage.tsx`
```typescript
const [rewards, setRewards] = useState<Reward[]>([]);
const [searchTerm, setSearchTerm] = useState('');
const [selectedCategory, setSelectedCategory] = useState<string>('');
```

#### 320H.7 - useEffect
📄 **Show:** Any page with data fetching
```typescript
useEffect(() => {
  let isMounted = true;  // Cleanup pattern
  
  const fetchRewards = async () => {
    try {
      const data = await rewardService.getAllRewards();
      if (isMounted) {
        setRewards(data);
      }
    } catch (error) {
      // Error handling
    }
  };
  
  fetchRewards();
  
  return () => { isMounted = false; };  // Cleanup
}, []);
```

#### 320H.8 - React Router
📄 **Show:** `frontend/src/App.tsx`
```typescript
<Routes>
  <Route path="/" element={<HomePage />} />
  <Route path="/login" element={<LoginPage />} />
  <Route path="/rewards" element={
    <ProtectedRoute><RewardsPage /></ProtectedRoute>
  } />
  <Route path="/admin/*" element={
    <ProtectedRoute requiredRole="ADMIN"><AdminRoutes /></ProtectedRoute>
  } />
</Routes>
```

#### 320H.10 - useContext
📄 **Show:** `frontend/src/context/AuthContext.tsx`
- Context creation with `createContext`
- Provider component wrapping app
- Custom hook `useAuth()`

📄 **Show:** `frontend/src/context/CartContext.tsx`
- Cart state management
- `addToCart`, `removeFromCart`, `clearCart` functions

### Page Components

```
frontend/src/pages/
├── Auth/
│   ├── LoginPage.tsx       ← Form handling, auth flow
│   └── RegisterPage.tsx    ← Form validation
├── Rewards/
│   └── RewardsPage.tsx     ← Data fetching, filtering, search
├── Cart/
│   └── CartPage.tsx        ← Context usage, checkout flow
├── Orders/
│   └── OrdersPage.tsx      ← Order history display
├── Admin/
│   ├── AdminDashboard.tsx  ← Dashboard layout
│   ├── ManageUsers.tsx     ← CRUD operations
│   ├── ManageRewards.tsx   ← Form handling, modals
│   └── AdminOrders.tsx     ← Status updates
├── Home/
│   └── HomePage.tsx        ← Landing page
└── Profile/
    └── ProfilePage.tsx     ← User profile
```

---

## Module 311 - CI/CD

### Lesson File
📄 **[ci_cd_lessons.md](aws_ci_cd/ci_cd_lessons.md)**

### Story Reference
📄 **[EPIC-004-devops-deployment.md](../../stories/EPIC-004-devops-deployment.md)**
- STORY-035: Git Repository Setup
- STORY-036: Jenkins Server Setup
- STORY-037: CI/CD Pipeline Implementation

### Jenkins Pipeline Concepts

| Concept | Where Demonstrated |
|---------|-------------------|
| Declarative Pipeline | STORY-037 Jenkinsfile example |
| Pipeline Stages | Build → Test → Deploy stages |
| Environment Variables | `REACT_APP_API_URL` configuration |
| Credentials Management | AWS credentials, DB secrets |
| Build Triggers | GitHub webhooks |

---

## Module 312 - AWS & Terraform

### Lesson File
📄 **[aws_terraform.md](aws_ci_cd/aws_terraform.md)**

### Story Reference
📄 **[EPIC-004-devops-deployment.md](../../stories/EPIC-004-devops-deployment.md)**
- STORY-038: VPC and Network Configuration
- STORY-039: RDS MySQL Database
- STORY-040: EC2 Backend Servers
- STORY-041: Deployment Scripts

### Architecture Mapping

| AWS Service | Lesson | Purpose in Platform |
|-------------|--------|---------------------|
| VPC | 312.2 | Network isolation |
| EC2 | 312.3 | Spring Boot backend |
| RDS | 312.4 | MySQL database |
| S3 | 312.5 | React frontend hosting |
| CloudFront | 312.5 | CDN for frontend |
| ALB | 312.3 | Load balancing |
| IAM | 312.1 | Service roles |
| Secrets Manager | 312.4 | Database credentials |

### Terraform Code Examples

All Terraform examples are in STORY-040 and STORY-041:
- `terraform/vpc.tf` - VPC, subnets, NAT Gateway
- `terraform/rds.tf` - MySQL RDS instance
- `terraform/ec2.tf` - Backend server
- `terraform/s3_frontend.tf` - S3 + CloudFront

---

## Cross-Module Connections

### Show Students How Modules Connect

```
Module 304 (SQL)
    │
    ▼ Entities designed here become...
Module 305 (Hibernate)
    │
    ▼ JPA entities tested with...
Module 306 (JUnit)
    │
    ▼ Repository tests for services built in...
Module 309 (Spring Boot)
    │
    ▼ REST APIs consumed by...
Module 310 (Web Services)
    │
    ▼ CORS config enables...
Module 317 (TypeScript) + Module 320H (React)
    │
    ▼ Frontend deployed to AWS via...
Module 311 (CI/CD) + Module 312 (Terraform)
```

### Traceability: User Registration Flow

| Step | Module | File |
|------|--------|------|
| 1. Form submit | 320H.5 | `RegisterPage.tsx` |
| 2. API call | 310.1 | `authService.ts` → POST `/api/auth/register` |
| 3. Controller | 309.5 | `AuthController.java` |
| 4. Service | 309.4 | `AuthService.java` (hash password) |
| 5. Repository | 305.4 | `UserRepository.java` |
| 6. Entity | 305.4 | `User.java` |
| 7. Database | 304.3 | MySQL `users` table |

---

## INSTRUCTOR NOTES in Code

Many source files contain embedded teaching notes. Search for:

```java
/**
 * ═══════════════════════════════════════════════════════════════
 * INSTRUCTOR NOTES - See Module XXX: Topic
 * ═══════════════════════════════════════════════════════════════
 */
```

### Files with INSTRUCTOR NOTES

**Backend:**
- `Order.java` - FetchType, CascadeType explanations
- `UserRepository.java` - Query derivation, @Query
- All test files - Testing patterns

**Frontend:**
- Most page components - React patterns, hooks usage

---

## Quick Reference: Where to Find Examples

| Concept | Best Example File |
|---------|-------------------|
| JPA Entity with relationships | `Order.java` |
| Repository query methods | `UserRepository.java` |
| Service with transactions | `OrderService.java` |
| REST Controller | `RewardController.java` |
| Global exception handling | `GlobalExceptionHandler.java` |
| JWT authentication | `JwtTokenProvider.java` |
| React state management | `RewardsPage.tsx` |
| React context | `AuthContext.tsx` |
| Protected routes | `ProtectedRoute.tsx` |
| TypeScript interfaces | `frontend/src/types/index.ts` |
| Form handling | `LoginPage.tsx` |
| API service layer | `frontend/src/services/` |

---

## Story-to-Lesson Mapping

### EPIC-001: Database Foundation (Module 304)
| Story | Lesson |
|-------|--------|
| STORY-001 | 304.1 - Database design |
| STORY-002 | 304.2 - DDL statements |
| STORY-003 | 304.3 - Data seeding |

### EPIC-002: Backend Foundation (Modules 305, 306, 309, 310)
| Story | Lesson |
|-------|--------|
| STORY-007-011 | 305.4-305.5 - JPA Entities |
| STORY-012-016 | 305.4 - Repositories |
| STORY-017-022 | 306.1 - Unit Tests |
| STORY-023-028 | 309.4 - Services |
| STORY-029-034 | 309.5-309.7 - Controllers & Security |

### EPIC-003: Frontend Foundation (Modules 317, 320H)
| Story | Lesson |
|-------|--------|
| STORY-018-020 | 317.1 - TypeScript setup |
| STORY-021-024 | 320H.1-320H.3 - React basics |
| STORY-025-028 | 320H.7-320H.8 - Effects & routing |
| STORY-029-034 | 320H.10 - Context, full pages |

### EPIC-004: DevOps & Deployment (Modules 311, 312)
| Story | Lesson |
|-------|--------|
| STORY-035 | 302 - Git setup |
| STORY-036-037 | 311.1-311.2 - Jenkins |
| STORY-038-041 | 312.1-312.6 - AWS & Terraform |

---

*This guide maps the 16-week curriculum to the Employee Engagement Platform codebase. Update as new features are added.*
