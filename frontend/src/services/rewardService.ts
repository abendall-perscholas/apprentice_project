/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * REWARD SERVICE - Rewards Catalog API Operations
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Lesson 308A.3: Promises, 308A.4: AJAX
 * 
 * Related Lessons:
 * - 308A.3: Promises and async/await
 * - 308A.4: AJAX and Data Fetching
 * - 317.1: TypeScript for typed request/response
 * 
 * This service handles all reward-related API calls.
 * Employees can browse; Admins can CRUD.
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import type {
    CreateRewardRequest,
    PaginatedResponse,
    Reward,
    UpdateRewardRequest
} from '@/types';
import api from './api';

/**
 * Get all active rewards (for employees).
 * Returns only rewards that are active and in stock.
 */
export async function getActiveRewards(): Promise<Reward[]> {
  const response = await api.get<Reward[]>('/rewards');
  return response.data;
}

/**
 * Get rewards with pagination (for browsing).
 */
export async function getRewardsPaginated(
  page: number = 0, 
  size: number = 12,
  category?: string
): Promise<PaginatedResponse<Reward>> {
  const params = new URLSearchParams({
    page: page.toString(),
    size: size.toString(),
  });
  
  if (category) {
    params.append('category', category);
  }
  
  const response = await api.get<PaginatedResponse<Reward>>(`/rewards?${params}`);
  return response.data;
}

/**
 * Get a single reward by ID.
 */
export async function getRewardById(id: number): Promise<Reward> {
  const response = await api.get<Reward>(`/rewards/${id}`);
  return response.data;
}

/**
 * Get all reward categories.
 */
export async function getCategories(): Promise<string[]> {
  const response = await api.get<string[]>('/rewards/categories');
  return response.data;
}

// ════════════════════════════════════════════════════════════════════════════════
// ADMIN OPERATIONS
// ════════════════════════════════════════════════════════════════════════════════

/**
 * Get ALL rewards including inactive (Admin only).
 */
export async function getAllRewardsAdmin(): Promise<Reward[]> {
  const response = await api.get<Reward[]>('/admin/rewards');
  return response.data;
}

/**
 * Create a new reward (Admin only).
 */
export async function createReward(reward: CreateRewardRequest): Promise<Reward> {
  const response = await api.post<Reward>('/admin/rewards', reward);
  return response.data;
}

/**
 * Update an existing reward (Admin only).
 */
export async function updateReward(id: number, updates: UpdateRewardRequest): Promise<Reward> {
  const response = await api.put<Reward>(`/admin/rewards/${id}`, updates);
  return response.data;
}

/**
 * Delete a reward (Admin only).
 * This typically soft-deletes by setting isActive=false.
 */
export async function deleteReward(id: number): Promise<void> {
  await api.delete(`/admin/rewards/${id}`);
}

export default {
  getActiveRewards,
  getRewardsPaginated,
  getRewardById,
  getCategories,
  getAllRewardsAdmin,
  createReward,
  updateReward,
  deleteReward,
};
