# EPIC-001: Frontend Foundation

## Epic Summary
Build the complete frontend for the Employee Engagement Platform - a React/TypeScript web application where employees can browse rewards, redeem points, and track orders, while admins manage the platform.

**Epic Owner:** Frontend Team  
**Sprint Allocation:** Sprint 1-4 (Modules 307, 308, 316, 326, 308A, 317, 320)  
**Total Story Points:** 55

---

## What You're Building

By the end of this epic, you will have built a fully functional frontend application:

### Public Pages (No login required)
| Page | Route | What It Does |
|------|-------|--------------|
| **Home** | `/` | Welcome page showing featured rewards, platform benefits, login/register buttons |
| **Login** | `/login` | Email/password form that authenticates users |
| **Register** | `/register` | Registration form for new employees |

### Protected Pages (Login required)
| Page | Route | What It Does |
|------|-------|--------------|
| **Rewards Catalog** | `/rewards` | Browse all rewards, filter by category, search, add to cart |
| **Shopping Cart** | `/cart` | View cart items, adjust quantities, checkout |
| **Order History** | `/orders` | View past orders and their status |
| **Profile** | `/profile` | View/edit user profile, see points balance |

### Admin Pages (Admin login required)
| Page | Route | What It Does |
|------|-------|--------------|
| **Admin Dashboard** | `/admin` | Statistics: total users, orders, rewards, points distributed |
| **Manage Rewards** | `/admin/rewards` | Add, edit, deactivate rewards |
| **Manage Orders** | `/admin/orders` | Approve, ship, cancel orders |
| **Manage Users** | `/admin/users` | View users, award/deduct points, activate/deactivate |

### Reusable Components You'll Build
| Component | What It Does |
|-----------|--------------|
| **Header** | Logo, navigation links, user menu dropdown, cart icon with count |
| **Footer** | Copyright, links |
| **Button** | Primary, secondary, danger variants; sizes; loading state |
| **Card** | Container with header, body, footer sections |
| **Input** | Text input with label, error message, validation styling |
| **Modal** | Popup dialog with backdrop, close button |
| **Table** | Sortable data table for admin pages |
| **Loading** | Spinner and skeleton placeholders |
| **Toast** | Success/error/info notifications |
| **RewardCard** | Reward image, name, points, stock, Add to Cart button |

---

## Stories in this Epic

| Story | Deliverable | Module |
|-------|-------------|--------|
| [STORY-000](STORY-000-getting-started.md) | **READ FIRST!** How to run & view your work | Orientation |
| [STORY-001](STORY-001-index-html.md) | `index.html` with semantic structure | HTML & CSS |
| [STORY-002](STORY-002-layout-css.md) | `Layout` component + CSS Grid system | HTML & CSS |
| [STORY-003](STORY-003-utilities.md) | `formatters.ts` + `validators.ts` | JavaScript |
| [STORY-004](STORY-004-type-models.md) | `types/models.ts` - all TypeScript interfaces | JavaScript |
| [STORY-005](STORY-005-header-footer.md) | `Header` + `Footer` components | DOM Manipulation |
| [STORY-006](STORY-006-form-components.md) | `Button` + `Input` + form validation | DOM Manipulation |
| [STORY-007](STORY-007-design-tokens.md) | CSS variables + design tokens | Web Design |
| [STORY-008](STORY-008-api-services.md) | `api.ts` + `authService.ts` + `rewardService.ts` | Advanced JS |
| [STORY-009](STORY-009-context-providers.md) | `AuthContext` + `CartContext` + `ToastContext` | Advanced JS |
| [STORY-010](STORY-010-common-components.md) | `Card` + `Modal` + `Loading` + `Toast` + `Table` | React |
| [STORY-011](STORY-011-home-page.md) | `HomePage` - complete home page | React |
| [STORY-012](STORY-012-auth-pages.md) | `LoginPage` + `RegisterPage` | React |
| [STORY-013](STORY-013-rewards-page.md) | `RewardsPage` + `RewardCard` | React |
| [STORY-014](STORY-014-cart-page.md) | `CartPage` with checkout | React |
| [STORY-015](STORY-015-orders-page.md) | `OrdersPage` with order details | React |
| [STORY-016](STORY-016-admin-pages.md) | All admin pages | React |
| [STORY-017](STORY-017-error-handling.md) | `ErrorBoundary` + `NotFoundPage` | React |

---

## File Structure You'll Create

```
frontend/src/
├── components/
│   ├── common/
│   │   ├── Button/
│   │   │   ├── Button.tsx
│   │   │   ├── Button.module.css
│   │   │   └── index.ts
│   │   ├── Card/
│   │   ├── Input/
│   │   ├── Modal/
│   │   ├── Table/
│   │   ├── Loading/
│   │   ├── Toast/
│   │   ├── ErrorBoundary/
│   │   ├── ProtectedRoute/
│   │   └── index.ts
│   ├── layout/
│   │   ├── Header/
│   │   ├── Footer/
│   │   ├── Layout/
│   │   └── index.ts
│   └── rewards/
│       ├── RewardCard/
│       └── index.ts
├── context/
│   ├── AuthContext.tsx
│   ├── CartContext.tsx
│   ├── ToastContext.tsx
│   └── index.ts
├── pages/
│   ├── Home/
│   │   ├── HomePage.tsx
│   │   ├── HomePage.module.css
│   │   └── index.ts
│   ├── Auth/
│   │   ├── LoginPage.tsx
│   │   ├── RegisterPage.tsx
│   │   └── index.ts
│   ├── Rewards/
│   ├── Cart/
│   ├── Orders/
│   ├── Profile/
│   ├── Admin/
│   └── Error/
├── services/
│   ├── api.ts
│   ├── authService.ts
│   ├── rewardService.ts
│   ├── orderService.ts
│   └── userService.ts
├── types/
│   ├── models.ts
│   └── api.ts
├── utils/
│   ├── formatters.ts
│   └── validators.ts
├── styles/
│   ├── variables.css
│   ├── global.css
│   └── utilities.css
├── App.tsx
└── main.tsx
```
