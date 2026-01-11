/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * TYPE DEFINITIONS - Domain Models
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Lesson 317.1: Introduction to TypeScript
 * 
 * Related Lessons:
 * - 317.1: TypeScript fundamentals (interfaces, types, union types)
 * - ALAB 317.1.1: Working with TypeScript
 * 
 * This file contains TypeScript interfaces that mirror our backend DTOs.
 * Using interfaces ensures type safety throughout the application.
 * 
 * Key Concepts:
 * 1. Interface vs Type: We use interfaces for object shapes (extensible)
 * 2. Union Types: Role, OrderStatus are union of string literals
 * 3. Optional Properties: Use ? for fields that may not be present
 * 4. Readonly: Prevents accidental mutation of immutable data
 * ═══════════════════════════════════════════════════════════════════════════════
 */

// ════════════════════════════════════════════════════════════════════════════════
// ENUMS (as union types - preferred in TypeScript for tree-shaking)
// ════════════════════════════════════════════════════════════════════════════════

/**
 * User roles in the system.
 * ADMIN: Can manage rewards, users, and orders
 * EMPLOYEE: Can browse rewards and place orders
 */
export type Role = 'ADMIN' | 'EMPLOYEE';

/**
 * Order lifecycle states.
 * State machine: PENDING → APPROVED → SHIPPED → DELIVERED
 *                       ↘ CANCELLED (can happen from PENDING or APPROVED)
 *                       ↘ COMPLETED (order fulfilled)
 */
export type OrderStatus = 'PENDING' | 'APPROVED' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED' | 'COMPLETED';

/**
 * Types of points transactions for the ledger.
 */
export type TransactionType = 'AWARD' | 'REDEMPTION' | 'REFUND' | 'ADJUSTMENT';

// ════════════════════════════════════════════════════════════════════════════════
// DOMAIN ENTITIES
// ════════════════════════════════════════════════════════════════════════════════

/**
 * User entity - represents a platform user (employee or admin).
 * Mirrors backend UserResponse DTO.
 */
export interface User {
  readonly id: number;
  email: string;
  firstName: string;
  lastName: string;
  role: Role;
  pointsBalance: number;
  isActive: boolean;
  readonly createdAt: string;
}

/**
 * Reward entity - an item that can be redeemed with points.
 * Mirrors backend RewardResponse DTO.
 */
export interface Reward {
  readonly id: number;
  name: string;
  description: string;
  pointCost: number;
  quantity: number;
  imageUrl: string;
  category: string;
  isActive: boolean;
  readonly createdAt: string;
}

/**
 * Order entity - a user's redemption request.
 * Mirrors backend OrderResponse DTO.
 */
export interface Order {
  readonly id: number;
  readonly userId: number;
  userName?: string;
  status: OrderStatus;
  totalPoints: number;
  items: OrderItem[];
  notes?: string;
  readonly createdAt: string;
  readonly updatedAt: string;
}

/**
 * OrderItem - a line item within an order.
 * Mirrors backend OrderItemResponse DTO.
 */
export interface OrderItem {
  readonly id: number;
  rewardId: number;
  rewardName: string;
  pointCost: number;
  pointsSpent: number;
  quantity: number;
}

/**
 * Points ledger entry - immutable audit record.
 * Mirrors backend PointsLedgerResponse DTO.
 */
export interface PointsLedgerEntry {
  readonly id: number;
  readonly userId: number;
  amount: number;
  transactionType: TransactionType;
  description: string;
  readonly createdAt: string;
}

// ════════════════════════════════════════════════════════════════════════════════
// CART (Frontend-only state)
// ════════════════════════════════════════════════════════════════════════════════

/**
 * Cart item - reward with quantity selected by user.
 * This is frontend-only state, not persisted to backend until checkout.
 */
export interface CartItem {
  reward: Reward;
  quantity: number;
}

/**
 * Full cart state including computed values.
 */
export interface Cart {
  items: CartItem[];
  totalPoints: number;
  itemCount: number;
}
