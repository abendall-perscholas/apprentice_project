/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * ORDER SERVICE - Order Management API Operations
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Lesson 308A.3: Promises, 308A.4: AJAX
 * 
 * Related Lessons:
 * - 308A.3: Promises and async/await
 * - 308A.4: AJAX and Data Fetching
 * - 317.1: TypeScript for typed request/response
 * 
 * This service handles order placement and history.
 * Employees can create orders and view their history.
 * Admins can view all orders and update status.
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import type {
    CreateOrderRequest,
    Order,
    OrderStatus,
    PaginatedResponse,
    UpdateOrderStatusRequest
} from '@/types';
import api from './api';

/**
 * Create a new order (checkout cart).
 * @param request Order items from cart
 * @returns Created order with ID and status
 */
export async function createOrder(request: CreateOrderRequest): Promise<Order> {
  const response = await api.post<Order>('/orders', request);
  return response.data;
}

/**
 * Get the current user's orders.
 */
export async function getMyOrders(): Promise<Order[]> {
  const response = await api.get<Order[]>('/orders');
  return response.data;
}

/**
 * Get the current user's orders with pagination.
 */
export async function getMyOrdersPaginated(
  page: number = 0,
  size: number = 10
): Promise<PaginatedResponse<Order>> {
  const response = await api.get<PaginatedResponse<Order>>(
    `/orders?page=${page}&size=${size}`
  );
  return response.data;
}

/**
 * Get a single order by ID.
 */
export async function getOrderById(id: number): Promise<Order> {
  const response = await api.get<Order>(`/orders/${id}`);
  return response.data;
}

// ════════════════════════════════════════════════════════════════════════════════
// ADMIN OPERATIONS
// ════════════════════════════════════════════════════════════════════════════════

/**
 * Get all orders (Admin only).
 */
export async function getAllOrdersAdmin(): Promise<Order[]> {
  const response = await api.get<Order[]>('/orders/all');
  return response.data;
}

/**
 * Get orders by status (Admin only).
 */
export async function getOrdersByStatus(status: OrderStatus): Promise<Order[]> {
  const response = await api.get<Order[]>(`/orders/all?status=${status}`);
  return response.data;
}

/**
 * Update order status (Admin only).
 * Used to approve, ship, deliver, or cancel orders.
 */
export async function updateOrderStatus(
  orderId: number, 
  request: UpdateOrderStatusRequest
): Promise<Order> {
  // Backend uses separate endpoints for each action
  const statusToEndpoint: Record<string, string> = {
    'APPROVED': 'approve',
    'SHIPPED': 'ship',
    'DELIVERED': 'deliver',
    'CANCELLED': 'cancel'
  };
  const endpoint = statusToEndpoint[request.status];
  
  // Cancel requires a reason query parameter
  if (request.status === 'CANCELLED') {
    const reason = request.reason || 'Cancelled by admin';
    const response = await api.post<Order>(`/orders/${orderId}/${endpoint}?reason=${encodeURIComponent(reason)}`);
    return response.data;
  }
  
  const response = await api.post<Order>(`/orders/${orderId}/${endpoint}`);
  return response.data;
}

/**
 * Approve a pending order (Admin only).
 */
export async function approveOrder(orderId: number): Promise<Order> {
  return updateOrderStatus(orderId, { status: 'APPROVED' });
}

/**
 * Cancel an order (Admin only).
 * This also refunds the user's points.
 */
export async function cancelOrder(orderId: number, reason?: string): Promise<Order> {
  return updateOrderStatus(orderId, { status: 'CANCELLED', reason: reason || 'Cancelled by admin' });
}

// Alias for convenience
export const getAllOrders = getAllOrdersAdmin;

export default {
  createOrder,
  getMyOrders,
  getMyOrdersPaginated,
  getOrderById,
  getAllOrders,
  getAllOrdersAdmin,
  getOrdersByStatus,
  updateOrderStatus,
  approveOrder,
  cancelOrder,
};
