/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * AUTH SERVICE - Authentication API Operations
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Lesson 308A.3: Promises, 308A.4: AJAX
 * 
 * Related Lessons:
 * - 308A.3: Promises and async/await
 * - 308A.4: AJAX and Data Fetching
 * - 317.1: TypeScript for typed request/response
 * - 309.7: Spring Security & JWT (backend integration)
 * 
 * This service handles all authentication-related API calls.
 * 
 * Authentication Flow:
 * 1. User submits credentials (login) or user data (register)
 * 2. Backend validates and returns JWT token + user data
 * 3. Frontend stores token and user in AuthContext
 * 4. Token is sent with every subsequent request via interceptor
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import type {
    LoginRequest,
    LoginResponse,
    RegisterRequest,
    RegisterResponse,
    UserResponse
} from '@/types';
import api, { removeToken, setToken } from './api';

/**
 * Log in with email and password.
 * @returns User data and JWT token
 */
export async function login(credentials: LoginRequest): Promise<LoginResponse> {
  const response = await api.post<LoginResponse>('/auth/login', credentials);
  
  // Store the token for future requests
  setToken(response.data.token);
  
  return response.data;
}

/**
 * Register a new user account.
 * @returns User data and JWT token (auto-logged in)
 */
export async function register(userData: RegisterRequest): Promise<RegisterResponse> {
  const response = await api.post<RegisterResponse>('/auth/register', userData);
  
  // Store the token (user is logged in after registration)
  setToken(response.data.token);
  
  return response.data;
}

/**
 * Log out the current user.
 * Clears the stored token.
 */
export function logout(): void {
  removeToken();
}

/**
 * Get the current user's profile.
 * Used to validate token and restore session on page refresh.
 */
export async function getCurrentUser(): Promise<UserResponse> {
  const response = await api.get<UserResponse>('/users/me');
  return response.data;
}

/**
 * Refresh the current user's data (e.g., after points change).
 */
export async function refreshUserData(): Promise<UserResponse> {
  return getCurrentUser();
}

export default {
  login,
  register,
  logout,
  getCurrentUser,
  refreshUserData,
};
