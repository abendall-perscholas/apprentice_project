# STORY-008: Create API Service Layer

**Module:** Advanced JavaScript (308A)  
**Date Range:** 2/5 - 2/10  
**Story Points:** 5

---

## What You're Building

The API service layer that handles all communication with the backend. This includes a base HTTP client with authentication and individual services for each domain (auth, rewards, orders, users).

---

## Deliverables

| File | Purpose |
|------|---------|
| `services/api.ts` | Base HTTP client with auth headers |
| `services/authService.ts` | Login, register, logout |
| `services/rewardService.ts` | CRUD operations for rewards |
| `services/orderService.ts` | Order management |
| `services/userService.ts` | User management (admin) |
| `services/index.ts` | Barrel export |

---

## API Endpoints Reference

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/auth/login` | Login | No |
| POST | `/api/auth/register` | Register new user | No |
| GET | `/api/auth/me` | Get current user | Yes |
| GET | `/api/rewards` | List all rewards | No |
| GET | `/api/rewards/:id` | Get reward by ID | No |
| POST | `/api/rewards` | Create reward | Admin |
| PUT | `/api/rewards/:id` | Update reward | Admin |
| DELETE | `/api/rewards/:id` | Delete reward | Admin |
| GET | `/api/orders` | Get user's orders | Yes |
| POST | `/api/orders` | Create order | Yes |
| GET | `/api/orders/:id` | Get order details | Yes |
| PUT | `/api/orders/:id/status` | Update status | Admin |
| GET | `/api/users` | List all users | Admin |
| PUT | `/api/users/:id/points` | Award points | Admin |

---

## Acceptance Criteria

```gherkin
Given I call rewardService.getAll()
When the API returns successfully
Then I should receive an array of Reward objects

Given I call authService.login(email, password)
When credentials are valid
Then I should receive a token and user object
And the token should be stored for future requests

Given I make a request to a protected endpoint
When I am logged in
Then the Authorization header should include my token

Given an API call fails with status 401
When the error is caught
Then the user should be logged out
And redirected to login page

Given an API call fails with status 500
When the error is caught
Then a user-friendly error message should be thrown
```

---

## Your Task

### Step 1: Create Base API Client

**File:** `services/api.ts`

```typescript
import { ApiError } from '@/types';

const BASE_URL = import.meta.env.VITE_API_URL || '/api';

// Token storage keys
const TOKEN_KEY = 'auth_token';

/**
 * Get the stored auth token
 */
export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

/**
 * Set the auth token
 */
export function setToken(token: string): void {
  localStorage.setItem(TOKEN_KEY, token);
}

/**
 * Clear the auth token (logout)
 */
export function clearToken(): void {
  localStorage.removeItem(TOKEN_KEY);
}

/**
 * Base fetch wrapper with auth and error handling
 */
async function request<T>(
  endpoint: string,
  options: RequestInit = {}
): Promise<T> {
  const url = `${BASE_URL}${endpoint}`;
  
  // TODO: Build headers
  const headers: HeadersInit = {
    'Content-Type': 'application/json',
    ...options.headers,
  };
  
  // TODO: Add Authorization header if token exists
  const token = getToken();
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }
  
  try {
    const response = await fetch(url, {
      ...options,
      headers,
    });
    
    // TODO: Handle non-OK responses
    if (!response.ok) {
      // Parse error response
      const error: ApiError = await response.json().catch(() => ({
        message: 'An unexpected error occurred',
        status: response.status,
      }));
      
      // Handle 401 Unauthorized - clear token and redirect
      if (response.status === 401) {
        clearToken();
        window.location.href = '/login';
      }
      
      throw new Error(error.message || `HTTP Error: ${response.status}`);
    }
    
    // TODO: Parse JSON response
    // Handle 204 No Content
    if (response.status === 204) {
      return {} as T;
    }
    
    return response.json();
  } catch (error) {
    // Re-throw with better message
    if (error instanceof Error) {
      throw error;
    }
    throw new Error('Network error - please check your connection');
  }
}

/**
 * HTTP GET request
 */
export function get<T>(endpoint: string): Promise<T> {
  return request<T>(endpoint, { method: 'GET' });
}

/**
 * HTTP POST request
 */
export function post<T>(endpoint: string, data?: unknown): Promise<T> {
  return request<T>(endpoint, {
    method: 'POST',
    body: data ? JSON.stringify(data) : undefined,
  });
}

/**
 * HTTP PUT request
 */
export function put<T>(endpoint: string, data?: unknown): Promise<T> {
  return request<T>(endpoint, {
    method: 'PUT',
    body: data ? JSON.stringify(data) : undefined,
  });
}

/**
 * HTTP DELETE request
 */
export function del<T>(endpoint: string): Promise<T> {
  return request<T>(endpoint, { method: 'DELETE' });
}
```

### Step 2: Create Auth Service

**File:** `services/authService.ts`

```typescript
import { User, LoginRequest, LoginResponse, RegisterRequest } from '@/types';
import { get, post, setToken, clearToken } from './api';

/**
 * Login with email and password
 */
export async function login(credentials: LoginRequest): Promise<User> {
  // TODO: Call login endpoint
  const response = await post<LoginResponse>('/auth/login', credentials);
  
  // TODO: Store the token
  setToken(response.token);
  
  // TODO: Return the user
  return response.user;
}

/**
 * Register a new user
 */
export async function register(data: RegisterRequest): Promise<User> {
  // TODO: Call register endpoint
  const response = await post<LoginResponse>('/auth/register', data);
  
  // TODO: Store the token (auto-login after register)
  setToken(response.token);
  
  return response.user;
}

/**
 * Get current user from token
 */
export async function getCurrentUser(): Promise<User> {
  // TODO: Call /auth/me endpoint
  return get<User>('/auth/me');
}

/**
 * Logout - clear token
 */
export function logout(): void {
  clearToken();
}
```

### Step 3: Create Reward Service

**File:** `services/rewardService.ts`

```typescript
import { Reward, PaginatedResponse } from '@/types';
import { get, post, put, del } from './api';

/**
 * Get all active rewards
 */
export async function getRewards(): Promise<Reward[]> {
  // TODO: Fetch rewards from API
  // The API returns paginated response, extract content
  const response = await get<PaginatedResponse<Reward>>('/rewards');
  return response.content;
}

/**
 * Get a single reward by ID
 */
export async function getRewardById(id: number): Promise<Reward> {
  return get<Reward>(`/rewards/${id}`);
}

/**
 * Create a new reward (admin only)
 */
export async function createReward(reward: Omit<Reward, 'id'>): Promise<Reward> {
  return post<Reward>('/rewards', reward);
}

/**
 * Update a reward (admin only)
 */
export async function updateReward(id: number, reward: Partial<Reward>): Promise<Reward> {
  return put<Reward>(`/rewards/${id}`, reward);
}

/**
 * Delete a reward (admin only)
 */
export async function deleteReward(id: number): Promise<void> {
  return del(`/rewards/${id}`);
}

/**
 * Get rewards by category
 */
export async function getRewardsByCategory(category: string): Promise<Reward[]> {
  const response = await get<PaginatedResponse<Reward>>(`/rewards?category=${category}`);
  return response.content;
}

/**
 * Search rewards
 */
export async function searchRewards(query: string): Promise<Reward[]> {
  const response = await get<PaginatedResponse<Reward>>(`/rewards?search=${encodeURIComponent(query)}`);
  return response.content;
}
```

### Step 4: Create Order Service

**File:** `services/orderService.ts`

```typescript
import { Order, CreateOrderRequest, OrderStatus } from '@/types';
import { get, post, put } from './api';

/**
 * Get current user's orders
 */
export async function getMyOrders(): Promise<Order[]> {
  return get<Order[]>('/orders');
}

/**
 * Get order by ID
 */
export async function getOrderById(id: number): Promise<Order> {
  return get<Order>(`/orders/${id}`);
}

/**
 * Create a new order
 */
export async function createOrder(order: CreateOrderRequest): Promise<Order> {
  return post<Order>('/orders', order);
}

/**
 * Get all orders (admin only)
 */
export async function getAllOrders(): Promise<Order[]> {
  return get<Order[]>('/admin/orders');
}

/**
 * Update order status (admin only)
 */
export async function updateOrderStatus(id: number, status: OrderStatus): Promise<Order> {
  return put<Order>(`/orders/${id}/status`, { status });
}
```

### Step 5: Create User Service

**File:** `services/userService.ts`

```typescript
import { User, AwardPointsRequest } from '@/types';
import { get, put } from './api';

/**
 * Get all users (admin only)
 */
export async function getUsers(): Promise<User[]> {
  return get<User[]>('/admin/users');
}

/**
 * Get user by ID (admin only)
 */
export async function getUserById(id: number): Promise<User> {
  return get<User>(`/admin/users/${id}`);
}

/**
 * Update user profile
 */
export async function updateProfile(data: Partial<User>): Promise<User> {
  return put<User>('/users/profile', data);
}

/**
 * Award points to a user (admin only)
 */
export async function awardPoints(request: AwardPointsRequest): Promise<User> {
  return put<User>(`/admin/users/${request.userId}/points`, {
    points: request.points,
    reason: request.reason,
  });
}

/**
 * Toggle user active status (admin only)
 */
export async function toggleUserStatus(id: number, isActive: boolean): Promise<User> {
  return put<User>(`/admin/users/${id}/status`, { isActive });
}
```

### Step 6: Create Barrel Export

**File:** `services/index.ts`

```typescript
export * from './api';
export * as authService from './authService';
export * as rewardService from './rewardService';
export * as orderService from './orderService';
export * as userService from './userService';
```

---

## Usage Example

```typescript
import { authService, rewardService } from '@/services';

// Login
async function handleLogin(email: string, password: string) {
  try {
    const user = await authService.login({ email, password });
    console.log('Logged in as:', user.firstName);
  } catch (error) {
    console.error('Login failed:', error.message);
  }
}

// Fetch rewards
async function loadRewards() {
  try {
    const rewards = await rewardService.getRewards();
    setRewards(rewards);
  } catch (error) {
    setError(error.message);
  }
}
```

---

## Verification

- [ ] API client includes Authorization header when token exists
- [ ] Login stores token and returns user
- [ ] 401 responses clear token and redirect to login
- [ ] All service functions return properly typed data
- [ ] Errors are caught and re-thrown with user-friendly messages

---

## Learning Objectives

After completing this story, you should understand:
- [ ] async/await syntax
- [ ] fetch API and RequestInit options
- [ ] Generic functions in TypeScript (`Promise<T>`)
- [ ] Error handling in async code
- [ ] Token-based authentication flow
- [ ] Service layer architecture pattern
