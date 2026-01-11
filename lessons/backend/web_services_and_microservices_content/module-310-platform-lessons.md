# Module 310 - Web Services and Microservices
## Applied Learning: Employee Engagement Platform

> **Teaching Philosophy:** Students learn web services by building and consuming REST APIs, understanding when REST vs SOAP is appropriate, and configuring CORS for frontend integration.

---

## Module Overview

| Lesson | Topic | Platform Application | Days |
|--------|-------|---------------------|------|
| 310.1 | Web Services (REST and SOAP) | Platform REST API design patterns | 1 |
| 310.2 | Microservices Architecture | Conceptual breakdown of platform services | 0.5 |
| 310.3 | CORS Configuration | Enabling React frontend communication | 0.5 |

---

## Lesson 310.1 - Web Services (REST and SOAP)

### Learning Objectives
- Understand web services and their purpose
- Compare REST vs SOAP architectural styles
- Design RESTful APIs following best practices
- Implement Spring Data REST for rapid prototyping

### Lecture Content

#### What is a Web Service?

A **web service** is a standardized way for applications to communicate over the network.

```
┌───────────────────┐         HTTP          ┌───────────────────┐
│                   │ ◄─────────────────────►│                   │
│  React Frontend   │   JSON / XML / etc     │  Spring Backend   │
│  (JavaScript)     │                        │  (Java)           │
│                   │                        │                   │
└───────────────────┘                        └───────────────────┘

Web services enable language-independent communication
```

#### REST vs SOAP Comparison

| Aspect | REST | SOAP |
|--------|------|------|
| **Protocol** | HTTP (any method) | HTTP (POST only) |
| **Format** | JSON, XML, etc. | XML only (SOAP envelope) |
| **State** | Stateless | Can be stateful |
| **Contract** | Optional (OpenAPI) | Required (WSDL) |
| **Performance** | Lightweight | Heavier (XML parsing) |
| **Use Case** | Web/mobile apps | Enterprise integrations |

#### REST Architectural Constraints

1. **Client-Server**: Separation of concerns
2. **Stateless**: Each request contains all needed info
3. **Cacheable**: Responses can be cached
4. **Uniform Interface**: Consistent resource naming
5. **Layered System**: Client doesn't know if talking to server or proxy
6. **Code on Demand** (optional): Server can send executable code

#### RESTful API Design for Platform

```
Resource: Users
───────────────────────────────────────────────────
GET    /api/users           - List all users (Admin)
GET    /api/users/{id}      - Get single user
POST   /api/users           - Create user (Admin)
PUT    /api/users/{id}      - Update user
DELETE /api/users/{id}      - Deactivate user (Admin)

Resource: Rewards
───────────────────────────────────────────────────
GET    /api/rewards         - List available rewards
GET    /api/rewards/{id}    - Get reward details
POST   /api/rewards         - Create reward (Admin)
PUT    /api/rewards/{id}    - Update reward (Admin)
DELETE /api/rewards/{id}    - Remove reward (Admin)

Resource: Orders (nested under user conceptually)
───────────────────────────────────────────────────
GET    /api/orders          - List my orders (Employee)
GET    /api/orders/all      - List all orders (Admin)
GET    /api/orders/{id}     - Get order details
POST   /api/orders          - Place new order (Employee)
POST   /api/orders/{id}/approve  - Approve order (Admin)
POST   /api/orders/{id}/cancel   - Cancel order (Admin)

Resource: Points (actions, not CRUD)
───────────────────────────────────────────────────
POST   /api/points/award    - Award points to user (Admin)
GET    /api/points/ledger   - View points history (User or Admin)
```

#### HTTP Methods and Their Semantics

```java
/**
 * GET - Retrieve resource(s)
 * - Safe (no side effects)
 * - Idempotent (same result if called multiple times)
 * - Cacheable
 */
@GetMapping("/api/rewards")
public List<RewardResponse> getAllRewards() {
    return rewardService.getAllAvailableRewards();
}

/**
 * POST - Create new resource
 * - NOT safe (has side effects)
 * - NOT idempotent (creates new each time)
 * - Returns 201 Created with Location header
 */
@PostMapping("/api/rewards")
public ResponseEntity<RewardResponse> createReward(
        @RequestBody CreateRewardRequest request) {
    RewardResponse created = rewardService.create(request);
    URI location = URI.create("/api/rewards/" + created.id());
    return ResponseEntity.created(location).body(created);
}

/**
 * PUT - Replace entire resource
 * - NOT safe
 * - Idempotent (same update = same result)
 */
@PutMapping("/api/rewards/{id}")
public RewardResponse updateReward(
        @PathVariable Long id,
        @RequestBody UpdateRewardRequest request) {
    return rewardService.update(id, request);
}

/**
 * PATCH - Partial update (optional)
 * - NOT safe
 * - NOT necessarily idempotent
 */
@PatchMapping("/api/rewards/{id}")
public RewardResponse patchReward(
        @PathVariable Long id,
        @RequestBody Map<String, Object> updates) {
    return rewardService.partialUpdate(id, updates);
}

/**
 * DELETE - Remove resource
 * - NOT safe
 * - Idempotent (deleting twice = same result)
 * - Returns 204 No Content
 */
@DeleteMapping("/api/rewards/{id}")
@ResponseStatus(HttpStatus.NO_CONTENT)
public void deleteReward(@PathVariable Long id) {
    rewardService.delete(id);
}
```

#### Spring Data REST (Rapid Prototyping)

Spring Data REST auto-generates REST endpoints from repositories:

```java
package com.engagement.repository;

import com.engagement.model.entity.Reward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

/**
 * Spring Data REST automatically exposes:
 * 
 * GET    /rewards      - List all rewards
 * GET    /rewards/{id} - Get single reward
 * POST   /rewards      - Create reward
 * PUT    /rewards/{id} - Replace reward
 * PATCH  /rewards/{id} - Partial update
 * DELETE /rewards/{id} - Delete reward
 */
@RepositoryRestResource(path = "rewards")
public interface RewardRepository extends JpaRepository<Reward, Long> {
    // Custom finder methods become query endpoints
    // findByCategory → GET /rewards/search/findByCategory?category=Electronics
}
```

Add dependency:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-rest</artifactId>
</dependency>
```

> ⚠️ **Note**: Spring Data REST is great for prototyping but lacks fine-grained control. For production, custom controllers are preferred.

#### SOAP Web Service Example (For Reference)

```java
package com.engagement.soap;

import jakarta.jws.WebMethod;
import jakarta.jws.WebService;

/**
 * SOAP web service for enterprise integration.
 * Less common today, but used in legacy systems.
 */
@WebService
public class UserWebService {
    
    @WebMethod
    public UserDto getUserById(Long id) {
        // Return user data
        return new UserDto(id, "John", "Doe");
    }
    
    @WebMethod
    public int getPointsBalance(Long userId) {
        // Return points
        return 1000;
    }
}
```

SOAP produces XML with envelope:
```xml
<soap:Envelope xmlns:soap="...">
    <soap:Body>
        <getUserByIdResponse>
            <return>
                <id>1</id>
                <firstName>John</firstName>
                <lastName>Doe</lastName>
            </return>
        </getUserByIdResponse>
    </soap:Body>
</soap:Envelope>
```

> **When to use SOAP?**
> - Enterprise integrations with existing SOAP services
> - When WSDL contracts are required
> - WS-Security requirements
> - The Employee Engagement Platform uses REST (modern, simpler)

---

## Lesson 310.2 - Microservices Architecture

### Learning Objectives
- Understand monolith vs microservices architecture
- Identify service boundaries
- Learn about service discovery with Eureka
- Understand inter-service communication

### Lecture Content

#### Monolith vs Microservices

```
Monolithic Architecture (Current Platform)
───────────────────────────────────────────
┌─────────────────────────────────────────┐
│         Engagement Platform              │
│  ┌─────────────────────────────────────┐│
│  │ UserController   RewardController   ││
│  │ OrderController  PointsController   ││
│  └─────────────────────────────────────┘│
│  ┌─────────────────────────────────────┐│
│  │ UserService   RewardService         ││
│  │ OrderService  PointsService         ││
│  └─────────────────────────────────────┘│
│  ┌─────────────────────────────────────┐│
│  │          Single Database            ││
│  └─────────────────────────────────────┘│
└─────────────────────────────────────────┘

✓ Simple to develop and deploy
✓ Easy to debug (single process)
✓ Perfect for small-medium applications
✗ Harder to scale individual components
✗ Entire app redeploys for any change
```

```
Microservices Architecture (Hypothetical)
───────────────────────────────────────────
┌──────────────┐  ┌──────────────┐  ┌──────────────┐
│ User Service │  │Reward Service│  │ Order Service│
│   (8081)     │  │   (8082)     │  │   (8083)     │
│  ┌────────┐  │  │  ┌────────┐  │  │  ┌────────┐  │
│  │User DB │  │  │  │Reward  │  │  │  │Order DB│  │
│  │(MySQL) │  │  │  │DB      │  │  │  │(MySQL) │  │
│  └────────┘  │  │  └────────┘  │  │  └────────┘  │
└──────────────┘  └──────────────┘  └──────────────┘
        │                 │                 │
        └────────────────┼────────────────┘
                         │
                ┌────────────────┐
                │ API Gateway    │
                │ (Spring Cloud) │
                └────────────────┘
                         │
                ┌────────────────┐
                │ Eureka Server  │
                │ (Discovery)    │
                └────────────────┘

✓ Independent scaling (scale Order service during sales)
✓ Independent deployment
✓ Technology flexibility per service
✗ More complex (networking, consistency)
✗ Operational overhead
```

#### Why Monolith First?

For the Employee Engagement Platform, we chose monolith because:
1. **Team size**: Small team can manage one codebase
2. **Complexity**: Business logic isn't complex enough to warrant separation
3. **Learning**: Students learn concepts without distributed systems complexity
4. **Cost**: Single deployment is cheaper on AWS

> **Rule of thumb**: Start with a monolith, extract services when you have clear boundaries and scaling needs.

#### Service Discovery with Eureka

If we extracted services, Eureka would help them find each other:

```java
// Eureka Server (separate Spring Boot app)
@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}
```

```yaml
# Eureka Client (each service)
spring:
  application:
    name: user-service
    
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
```

```java
// Client discovering and calling another service
@Service
public class OrderService {
    
    @Autowired
    private RestTemplate restTemplate;  // or WebClient, OpenFeign
    
    public UserDto getUser(Long userId) {
        // Eureka resolves "user-service" to actual host:port
        return restTemplate.getForObject(
            "http://user-service/api/users/{id}",
            UserDto.class,
            userId
        );
    }
}
```

#### Platform Service Boundaries (If Extracted)

```
┌─────────────────────────────────────────────────────────────────┐
│                    Hypothetical Microservices                    │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  USER SERVICE                 REWARD SERVICE                     │
│  ─────────────                ─────────────────                 │
│  • User CRUD                  • Reward CRUD                      │
│  • Authentication             • Stock management                 │
│  • Points balance             • Categories                       │
│  • Profile updates                                               │
│                                                                  │
│  ORDER SERVICE                NOTIFICATION SERVICE               │
│  ─────────────                ───────────────────                │
│  • Place orders               • Email notifications              │
│  • Order status               • Push notifications               │
│  • Order history              • Admin alerts                     │
│  • Calls User Service                                            │
│    for points deduction                                          │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

#### Inter-Service Communication

```java
// Synchronous (REST)
// - Simple, familiar
// - Blocking, can create cascading failures

@FeignClient(name = "user-service")
public interface UserServiceClient {
    
    @GetMapping("/api/users/{id}")
    UserDto getUser(@PathVariable Long id);
    
    @PostMapping("/api/users/{id}/deduct-points")
    void deductPoints(@PathVariable Long id, @RequestBody int points);
}

// Asynchronous (Message Queue)
// - Decoupled, resilient
// - Eventually consistent

@Service
public class OrderService {
    
    @Autowired
    private RabbitTemplate rabbitTemplate;
    
    public void placeOrder(CreateOrderRequest request) {
        Order order = createOrder(request);
        
        // Publish event - user service listens and deducts points
        rabbitTemplate.convertAndSend(
            "order-exchange",
            "order.placed",
            new OrderPlacedEvent(order.getId(), order.getUserId(), order.getTotalPoints())
        );
    }
}
```

---

## Lesson 310.3 - CORS Configuration

### Learning Objectives
- Understand the Same-Origin Policy
- Configure CORS for Spring Boot applications
- Enable frontend-backend communication
- Apply appropriate CORS security

### Lecture Content

#### The Problem: Same-Origin Policy

Browsers block cross-origin requests by default:

```
React Dev Server (localhost:3000)
         │
         │ GET http://localhost:8080/api/rewards
         ▼
   ╔═══════════════════════════════════════╗
   ║  BLOCKED by browser!                  ║
   ║  Origin 'localhost:3000' not allowed  ║
   ║  to access 'localhost:8080'           ║
   ╚═══════════════════════════════════════╝

Same-Origin = Same protocol + host + port
http://localhost:3000 ≠ http://localhost:8080
```

#### How CORS Works

```
1. Browser sends "preflight" OPTIONS request:

OPTIONS /api/rewards HTTP/1.1
Host: localhost:8080
Origin: http://localhost:3000
Access-Control-Request-Method: GET
Access-Control-Request-Headers: Authorization

2. Server responds with allowed origins/methods:

HTTP/1.1 200 OK
Access-Control-Allow-Origin: http://localhost:3000
Access-Control-Allow-Methods: GET, POST, PUT, DELETE
Access-Control-Allow-Headers: Authorization, Content-Type
Access-Control-Max-Age: 3600

3. Browser allows the actual request if headers match
```

#### CORS Configuration for Platform

**Option 1: Global Configuration (Recommended)**

```java
package com.engagement.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class CorsConfig {
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        
        // Allowed origins (React dev server + production)
        config.setAllowedOrigins(List.of(
            "http://localhost:3000",      // React dev
            "http://localhost:5173",      // Vite dev
            "https://engagement.company.com"  // Production
        ));
        
        // Allowed HTTP methods
        config.setAllowedMethods(List.of(
            "GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"
        ));
        
        // Allowed headers (including JWT)
        config.setAllowedHeaders(List.of(
            "Authorization",
            "Content-Type",
            "Accept"
        ));
        
        // Allow credentials (cookies, auth headers)
        config.setAllowCredentials(true);
        
        // Cache preflight response for 1 hour
        config.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = 
            new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        
        return source;
    }
}
```

**Integrate with Security Config:**

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Autowired
    private CorsConfigurationSource corsConfigurationSource;
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Enable CORS with our configuration
            .cors(cors -> cors.configurationSource(corsConfigurationSource))
            
            .csrf(csrf -> csrf.disable())
            // ... rest of security config
            ;
        
        return http.build();
    }
}
```

**Option 2: Controller-Level CORS**

```java
@RestController
@RequestMapping("/api/rewards")
@CrossOrigin(origins = "http://localhost:3000")  // Specific to this controller
public class RewardController {
    // ...
}
```

**Option 3: Method-Level CORS**

```java
@GetMapping
@CrossOrigin(origins = "*", maxAge = 3600)  // Any origin for this endpoint
public List<RewardResponse> getAllRewards() {
    return rewardService.getAllAvailable();
}
```

#### Profile-Based CORS Configuration

```java
@Configuration
public class CorsConfig {
    
    @Value("${cors.allowed-origins}")
    private List<String> allowedOrigins;
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        // ... rest of config
    }
}
```

```properties
# application-local.properties
cors.allowed-origins=http://localhost:3000,http://localhost:5173

# application-dev.properties
cors.allowed-origins=https://dev.engagement.company.com

# application-prod.properties
cors.allowed-origins=https://engagement.company.com
```

#### Testing CORS

**With curl:**
```bash
# Preflight request
curl -X OPTIONS http://localhost:8080/api/rewards \
  -H "Origin: http://localhost:3000" \
  -H "Access-Control-Request-Method: GET" \
  -H "Access-Control-Request-Headers: Authorization" \
  -v

# Check response headers:
# Access-Control-Allow-Origin: http://localhost:3000
# Access-Control-Allow-Methods: GET, POST, PUT, DELETE
```

**In React:**
```javascript
// If CORS is configured correctly, this "just works"
const response = await fetch('http://localhost:8080/api/rewards', {
    method: 'GET',
    headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
    }
});

const rewards = await response.json();
```

#### Common CORS Errors and Fixes

```
Error: "No 'Access-Control-Allow-Origin' header"
Fix: Add origin to allowedOrigins list

Error: "Method PUT is not allowed"
Fix: Add PUT to allowedMethods

Error: "Header 'Authorization' is not allowed"
Fix: Add Authorization to allowedHeaders

Error: "Credentials flag is true, but Allow-Origin is '*'"
Fix: Can't use wildcard with credentials, specify exact origins
```

#### CORS Security Best Practices

```java
// DON'T: Allow all origins in production
config.setAllowedOrigins(List.of("*"));  // DANGEROUS!

// DO: Whitelist specific origins
config.setAllowedOrigins(List.of(
    "https://engagement.company.com"
));

// DON'T: Allow all headers
config.setAllowedHeaders(List.of("*"));

// DO: Specify needed headers only
config.setAllowedHeaders(List.of(
    "Authorization", "Content-Type", "Accept"
));

// DON'T: Long cache times for sensitive endpoints
config.setMaxAge(86400L);  // 24 hours - too long

// DO: Reasonable cache times
config.setMaxAge(3600L);  // 1 hour
```

---

## Module 310 Labs

### Lab 310.1.1 - Spring Data REST
- Enable Spring Data REST on RewardRepository
- Test auto-generated endpoints with Postman
- Compare to custom controller implementation

### Lab 310.1.2 - REST API Design
- Design REST endpoints for a new "Recognition" feature
- Implement controller following REST conventions
- Document with OpenAPI annotations

### Lab 310.2.1 - Eureka Concepts
- Set up local Eureka server
- Register a simple service
- View service registry dashboard

### Lab 310.3 - CORS Configuration
- Configure CORS for the platform
- Test from React development server
- Verify preflight requests work

---

## Module 310 Assessment

### Knowledge-Based Assessment (KBA 310)

1. What are the key differences between REST and SOAP?
2. Explain the purpose of HTTP methods in REST (GET, POST, PUT, DELETE)
3. What is idempotency and which HTTP methods should be idempotent?
4. When would you choose microservices over a monolith?
5. What is service discovery and why is it needed?
6. Explain what CORS is and why browsers enforce it
7. What is a preflight request?

### Skills-Based Assessment (SBA 310)

1. Design REST endpoints for a new "Categories" resource
2. Implement a simple REST controller with proper HTTP methods
3. Configure CORS to allow a specific frontend origin
4. Write curl commands to test CORS preflight
5. Document your API using OpenAPI/Swagger annotations
