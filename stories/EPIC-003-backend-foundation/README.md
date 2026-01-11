# EPIC-003: Backend Foundation

**Module Dates:** 3/13 - 4/7  
**Total Story Points:** 42

---

## Epic Overview

This epic implements the complete Spring Boot backend API for the Employee Engagement Platform. Students build JPA entities, repositories, services with business logic, REST controllers, and JWT security - all connecting to the frontend built in EPIC-001.

---

## Learning Path

```
Week 1-2: JDBC/Hibernate (3/13 - 3/20)
├── STORY-024: Spring Boot Project Scaffolding (3 pts)
├── STORY-025: User Entity and Repository (3 pts)
├── STORY-026: Reward Entity and Repository (3 pts)
├── STORY-027: Order and OrderItem Entities (5 pts)
└── STORY-028: PointsLedger Entity (3 pts)

Week 3-4: Spring Boot & Web Services (3/23 - 4/7)
├── STORY-029: Service Layer with Business Logic (8 pts)
├── STORY-030: Exception Handling (3 pts)
├── STORY-031: Request and Response DTOs (3 pts)
├── STORY-032: REST API Controllers (5 pts)
└── STORY-033: JWT Security Configuration (5 pts)
```

---

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────────────┐
│                        SPRING BOOT APPLICATION                          │
│                                                                         │
│  ┌──────────────────────────────────────────────────────────────────┐  │
│  │                      REST CONTROLLERS                             │  │
│  │  AuthController  RewardController  OrderController  AdminController │ │
│  └──────────────────────────────────────────────────────────────────┘  │
│                                    │                                    │
│                                    ▼                                    │
│  ┌──────────────────────────────────────────────────────────────────┐  │
│  │                       SERVICE LAYER                               │  │
│  │   UserService    RewardService    OrderService    PointsService   │  │
│  └──────────────────────────────────────────────────────────────────┘  │
│                                    │                                    │
│                                    ▼                                    │
│  ┌──────────────────────────────────────────────────────────────────┐  │
│  │                      REPOSITORY LAYER                             │  │
│  │  UserRepository  RewardRepository  OrderRepository  PointsRepo    │  │
│  └──────────────────────────────────────────────────────────────────┘  │
│                                    │                                    │
│                                    ▼                                    │
│  ┌──────────────────────────────────────────────────────────────────┐  │
│  │                        JPA ENTITIES                               │  │
│  │    User    Reward    Order    OrderItem    PointsLedger          │  │
│  └──────────────────────────────────────────────────────────────────┘  │
│                                    │                                    │
└────────────────────────────────────┼────────────────────────────────────┘
                                     │
                                     ▼
                            ┌────────────────┐
                            │   MySQL / H2   │
                            │   Database     │
                            └────────────────┘
```

---

## Stories in This Epic

| Story | Title | Points | Dependencies |
|-------|-------|--------|--------------|
| [STORY-024](STORY-024-project-scaffolding.md) | Spring Boot Project Scaffolding | 3 | EPIC-002 |
| [STORY-025](STORY-025-user-entity.md) | User Entity and Repository | 3 | STORY-024 |
| [STORY-026](STORY-026-reward-entity.md) | Reward Entity and Repository | 3 | STORY-024 |
| [STORY-027](STORY-027-order-entities.md) | Order and OrderItem Entities | 5 | STORY-025, 026 |
| [STORY-028](STORY-028-points-ledger-entity.md) | PointsLedger Entity | 3 | STORY-025 |
| [STORY-029](STORY-029-service-layer.md) | Service Layer with Business Logic | 8 | STORY-025-028 |
| [STORY-030](STORY-030-exception-handling.md) | Exception Handling | 3 | STORY-024 |
| [STORY-031](STORY-031-dto-definitions.md) | Request and Response DTOs | 3 | STORY-029, 030 |
| [STORY-032](STORY-032-rest-controllers.md) | REST API Controllers | 5 | STORY-031 |
| [STORY-033](STORY-033-security-config.md) | JWT Security Configuration | 5 | STORY-032 |

---

## Prerequisites

Before starting this epic, ensure:
- [ ] EPIC-002 (Database) is complete
- [ ] MySQL database with schema from EPIC-002
- [ ] Java 17+ installed
- [ ] Maven 3.9+ installed
- [ ] IntelliJ IDEA or VS Code with Java extensions

---

## Key Technologies

| Technology | Purpose |
|------------|---------|
| Spring Boot 3.2 | Application framework |
| Spring Data JPA | Database access |
| Spring Security | Authentication/Authorization |
| JWT (JJWT) | Token-based auth |
| MySQL 8 | Production database |
| H2 | Development database |
| Lombok | Boilerplate reduction |
| Maven | Build tool |

---

## Frontend Integration

Each backend story includes instructions for connecting to the frontend:

1. **DTOs map to TypeScript types** - Response DTOs match frontend interfaces
2. **API endpoints match frontend services** - URLs align with `api.ts`
3. **Security allows frontend requests** - CORS configured for Vite dev server
4. **Remove mocks when backend ready** - Instructions in STORY-032

---

## API Endpoints Summary

| Method | Endpoint | Controller | Auth |
|--------|----------|------------|------|
| POST | `/api/auth/login` | AuthController | Public |
| POST | `/api/auth/register` | AuthController | Public |
| GET | `/api/auth/me` | AuthController | User |
| GET | `/api/rewards` | RewardController | Public |
| GET | `/api/rewards/{id}` | RewardController | Public |
| POST | `/api/orders` | OrderController | User |
| GET | `/api/orders` | OrderController | User |
| GET | `/api/orders/{id}` | OrderController | User |
| GET | `/api/admin/users` | AdminController | Admin |
| POST | `/api/admin/users/{id}/points` | AdminController | Admin |
| POST | `/api/admin/rewards` | AdminController | Admin |
