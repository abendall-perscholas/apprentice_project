# Employee Engagement Platform - Architecture Document

## Overview

The Employee Engagement Platform is a web-based rewards system where employees can earn points and redeem them for rewards. This document outlines the technical architecture aligned with the 16-week Cloud Engineering curriculum.

---

## System Architecture

```
┌─────────────────────────────────────────────────────────────────────────┐
│                              FRONTEND                                    │
│                     React + TypeScript (S3 Hosted)                       │
└─────────────────────────────────────────────────────────────────────────┘
                                    │
                                    │ HTTPS / REST API
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                              BACKEND                                     │
│                   Spring Boot Application (EC2)                          │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐     │
│  │ Controllers │──│  Services   │──│Repositories │──│   Entities  │     │
│  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘     │
│         │                                                                │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐                      │
│  │   Security  │  │     JWT     │  │Rate Limiter │                      │
│  │   Filters   │  │   Handler   │  │   (Redis)   │                      │
│  └─────────────┘  └─────────────┘  └──────┬──────┘                      │
└────────────────────────────────────────────┼────────────────────────────┘
                                    │        │
                                    │        │ Rate Limit State
                                    │        ▼
                                    │ ┌─────────────────────────────┐
                                    │ │     Redis (ElastiCache)     │
                                    │ │  - Rate limiting buckets    │
                                    │ │  - Session cache            │
                                    │ └─────────────────────────────┘
                                    │
                                    │ JDBC / JPA
                                    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                              DATABASE                                    │
│                          MySQL (RDS)                                     │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐       │
│  │  users   │ │ rewards  │ │  orders  │ │order_items│ │ points_  │       │
│  │          │ │          │ │          │ │          │ │ ledger   │       │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘ └──────────┘       │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## Technology Stack

| Layer | Technology | Course Module |
|-------|------------|---------------|
| Database | MySQL 8.x | Module 304 - SQL Foundations |
| ORM | Hibernate/JPA | Module 305 - JDBC and Hibernate |
| Backend | Spring Boot 3.x | Module 309 - Java EE/Spring Boot |
| Caching | Redis (ElastiCache) | Module 309.7 - Rate Limiting |
| Testing | JUnit 5 | Module 306 - JUnit Testing |
| API | REST + CORS | Module 310 - Web Services |
| Frontend | React + TypeScript | Modules 308, 317, 320 |
| Infrastructure | AWS + Terraform | AWS Foundations |

---

## Entity-Relationship Diagram

```
┌──────────────────┐       ┌──────────────────┐
│      users       │       │     rewards      │
├──────────────────┤       ├──────────────────┤
│ PK id            │       │ PK id            │
│    email         │       │    name          │
│    password_hash │       │    description   │
│    first_name    │       │    point_cost    │
│    last_name     │       │    quantity      │
│    role          │       │    image_url     │
│    points_balance│       │    is_active     │
│    created_at    │       │    created_at    │
│    updated_at    │       │    updated_at    │
└────────┬─────────┘       └────────┬─────────┘
         │                          │
         │ 1:N                      │ 1:N
         ▼                          ▼
┌──────────────────┐       ┌──────────────────┐
│     orders       │       │   order_items    │
├──────────────────┤       ├──────────────────┤
│ PK id            │       │ PK id            │
│ FK user_id       │◄──────│ FK order_id      │
│    total_points  │       │ FK reward_id     │◄─────┐
│    status        │       │    quantity      │      │
│    created_at    │       │    points_each   │      │
└──────────────────┘       └──────────────────┘      │
                                                      │
┌──────────────────┐                                  │
│   points_ledger  │                                  │
├──────────────────┤                                  │
│ PK id            │                                  │
│ FK user_id       │                                  │
│    points_change │                                  │
│    reason        │                                  │
│    reference_id  │──────────────────────────────────┘
│    created_at    │   (polymorphic reference)
└──────────────────┘
```

---

## Layered Architecture

### Controller Layer
- Handles HTTP requests/responses
- Input validation
- Maps DTOs to/from domain objects
- No business logic

### Service Layer
- Contains all business logic
- Transaction management
- Orchestrates repository calls
- Implements security authorization checks

### Repository Layer
- Data access via Spring Data JPA
- Custom queries when needed
- No business logic

### Entity Layer
- JPA entity definitions
- Hibernate mappings
- Validation annotations

---

## Security Architecture

### Authentication Flow
```
1. POST /api/auth/login (email, password)
2. Validate credentials
3. Generate JWT token
4. Return token to client
5. Client includes token in Authorization header
6. Security filter validates token on each request
```

### Authorization Rules
| Endpoint Pattern | ADMIN | EMPLOYEE |
|-----------------|-------|----------|
| POST /api/rewards | ✅ | ❌ |
| PUT /api/rewards/{id} | ✅ | ❌ |
| DELETE /api/rewards/{id} | ✅ | ❌ |
| GET /api/rewards | ✅ | ✅ |
| GET /api/users | ✅ | ❌ |
| POST /api/users/{id}/points | ✅ | ❌ |
| GET /api/me | ✅ | ✅ |
| POST /api/orders | ✅ | ✅ |
| GET /api/orders | Own only | Own only |

---

## Package Structure

```
com.engagement
├── EngagementApplication.java
├── config/
│   ├── SecurityConfig.java
│   ├── JwtConfig.java
│   └── CorsConfig.java
├── controller/
│   ├── AuthController.java
│   ├── UserController.java
│   ├── RewardController.java
│   └── OrderController.java
├── service/
│   ├── AuthService.java
│   ├── UserService.java
│   ├── RewardService.java
│   ├── OrderService.java
│   └── PointsService.java
├── repository/
│   ├── UserRepository.java
│   ├── RewardRepository.java
│   ├── OrderRepository.java
│   └── PointsLedgerRepository.java
├── model/
│   ├── entity/
│   │   ├── User.java
│   │   ├── Reward.java
│   │   ├── Order.java
│   │   ├── OrderItem.java
│   │   └── PointsLedger.java
│   ├── dto/
│   │   ├── LoginRequest.java
│   │   ├── LoginResponse.java
│   │   └── ...
│   └── enums/
│       ├── Role.java
│       └── OrderStatus.java
├── security/
│   ├── JwtTokenProvider.java
│   ├── JwtAuthenticationFilter.java
│   └── UserDetailsServiceImpl.java
└── exception/
    ├── GlobalExceptionHandler.java
    ├── ResourceNotFoundException.java
    └── InsufficientPointsException.java
```

---

## Environments

| Environment | Database | Purpose |
|-------------|----------|---------|
| local | MySQL (Docker) | Development, consistent with production |
| dev | MySQL (RDS) | Integration testing, demos |
| prod | MySQL (RDS) | Production deployment |

---

## ADR-001: Use MySQL Everywhere

**Context:** Using different databases in development vs production causes bugs that only appear in production.

**Decision:** Use MySQL for all environments - Docker for local, RDS for dev/prod.

**Consequences:** 
- ✅ Identical SQL behavior across all environments
- ✅ Catch database-specific issues during development
- ✅ Use Testcontainers for integration tests with real MySQL
- ℹ️ Requires Docker installed for local development
