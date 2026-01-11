/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * USER SERVICE - User Management API Operations
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Module 310: Web Services
 * 
 * This service handles user profile and admin user management.
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import type {
    AwardPointsRequest,
    PaginatedResponse,
    PointsLedgerEntry,
    UpdateUserRequest,
    User
} from '@/types';
import api from './api';

/**
 * Get the current user's profile.
 */
export async function getProfile(): Promise<User> {
  const response = await api.get<User>('/users/me');
  return response.data;
}

/**
 * Update the current user's profile.
 */
export async function updateProfile(updates: UpdateUserRequest): Promise<User> {
  const response = await api.put<User>('/users/me', updates);
  return response.data;
}

/**
 * Get the current user's points history.
 */
export async function getMyPointsHistory(): Promise<PointsLedgerEntry[]> {
  const response = await api.get<PointsLedgerEntry[]>('/points/ledger');
  return response.data;
}

// ════════════════════════════════════════════════════════════════════════════════
// ADMIN OPERATIONS
// ════════════════════════════════════════════════════════════════════════════════

/**
 * Get all users (Admin only).
 */
export async function getAllUsers(): Promise<User[]> {
  const response = await api.get<User[]>('/users');
  return response.data;
}

/**
 * Get users with pagination (Admin only).
 */
export async function getUsersPaginated(
  page: number = 0,
  size: number = 20
): Promise<PaginatedResponse<User>> {
  const response = await api.get<PaginatedResponse<User>>(
    `/users?page=${page}&size=${size}`
  );
  return response.data;
}

/**
 * Get a user by ID (Admin only).
 */
export async function getUserById(id: number): Promise<User> {
  const response = await api.get<User>(`/users/${id}`);
  return response.data;
}

/**
 * Update a user's details (Admin only).
 */
export async function updateUser(id: number, updates: UpdateUserRequest): Promise<User> {
  const response = await api.put<User>(`/users/${id}`, updates);
  return response.data;
}

/**
 * Award points to a user (Admin only).
 */
export async function awardPoints(request: AwardPointsRequest): Promise<PointsLedgerEntry> {
  const response = await api.post<PointsLedgerEntry>('/points/award', request);
  return response.data;
}

/**
 * Deduct points from a user (Admin only).
 * Uses negative amount in the award endpoint.
 */
export async function deductPoints(
  userId: number, 
  amount: number, 
  description: string
): Promise<PointsLedgerEntry> {
  return awardPoints({
    userId,
    amount: -Math.abs(amount), // Ensure negative
    description,
  });
}

/**
 * Activate a user account (Admin only).
 */
export async function activateUser(id: number): Promise<User> {
  return updateUser(id, { isActive: true });
}

/**
 * Deactivate a user account (Admin only).
 */
export async function deactivateUser(id: number): Promise<User> {
  return updateUser(id, { isActive: false });
}

export default {
  getProfile,
  updateProfile,
  getMyPointsHistory,
  getAllUsers,
  getUsersPaginated,
  getUserById,
  updateUser,
  awardPoints,
  deductPoints,
  activateUser,
  deactivateUser,
};
