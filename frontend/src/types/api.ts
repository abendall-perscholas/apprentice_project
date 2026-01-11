/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * TYPE DEFINITIONS - API Contracts
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Module 310: Web Services
 * 
 * These interfaces define the shape of API requests and responses.
 * They mirror the backend DTOs exactly to ensure type safety.
 * 
 * Naming Convention:
 * - Request types: End with "Request" (e.g., LoginRequest)
 * - Response types: End with "Response" (e.g., LoginResponse)
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import type { Order, OrderStatus, PointsLedgerEntry, Reward, User } from './models';

// ════════════════════════════════════════════════════════════════════════════════
// AUTHENTICATION
// ════════════════════════════════════════════════════════════════════════════════

export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  user: User;
}

export interface RegisterRequest {
  email: string;
  password: string;
  firstName: string;
  lastName: string;
}

// Registration returns same as login
export type RegisterResponse = LoginResponse;

// ════════════════════════════════════════════════════════════════════════════════
// REWARDS
// ════════════════════════════════════════════════════════════════════════════════

export interface CreateRewardRequest {
  name: string;
  description: string;
  pointCost: number;
  quantity: number;
  imageUrl?: string;
  category?: string;
}

export interface UpdateRewardRequest {
  name?: string;
  description?: string;
  pointCost?: number;
  quantity?: number;
  imageUrl?: string;
  category?: string;
  isActive?: boolean;
}

// Response is the Reward entity
export type RewardResponse = Reward;

// ════════════════════════════════════════════════════════════════════════════════
// ORDERS
// ════════════════════════════════════════════════════════════════════════════════

export interface OrderItemRequest {
  rewardId: number;
  quantity: number;
}

export interface CreateOrderRequest {
  items: OrderItemRequest[];
}

export interface UpdateOrderStatusRequest {
  status: OrderStatus;
  reason?: string;  // Required for CANCELLED status
}

// Response is the Order entity
export type OrderResponse = Order;

// ════════════════════════════════════════════════════════════════════════════════
// USERS (Admin operations)
// ════════════════════════════════════════════════════════════════════════════════

export interface UpdateUserRequest {
  firstName?: string;
  lastName?: string;
  isActive?: boolean;
}

export interface AwardPointsRequest {
  userId: number;
  amount: number;
  description: string;
}

// Response is the User entity
export type UserResponse = User;

// ════════════════════════════════════════════════════════════════════════════════
// POINTS
// ════════════════════════════════════════════════════════════════════════════════

// Response is the PointsLedgerEntry entity
export type PointsLedgerResponse = PointsLedgerEntry;

// ════════════════════════════════════════════════════════════════════════════════
// GENERIC API WRAPPERS
// ════════════════════════════════════════════════════════════════════════════════

/**
 * Generic paginated response from Spring Data.
 */
export interface PaginatedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

/**
 * Standard error response from GlobalExceptionHandler.
 */
export interface ErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  validationErrors?: Record<string, string>;
}
