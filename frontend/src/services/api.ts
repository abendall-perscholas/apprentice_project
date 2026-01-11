/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * API CLIENT - Axios Configuration
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Lesson 308A.3: Promises & 308A.4: AJAX
 * 
 * Related Lessons:
 * - 308A.3: Promises and async/await
 * - 308A.4: AJAX and Data Fetching
 * - 317.1: TypeScript (typed responses)
 * 
 * This module configures Axios for API communication with the backend.
 * 
 * Key Features:
 * 1. Base URL configuration
 * 2. Request interceptor: Adds JWT token to Authorization header
 * 3. Response interceptor: Handles errors consistently
 * 4. Token refresh handling (for future implementation)
 * 
 * Axios vs Fetch:
 * - Axios automatically transforms JSON
 * - Axios has built-in interceptors for cross-cutting concerns
 * - Axios has better error handling (non-2xx throws)
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import type { ErrorResponse } from '@/types';
import axios, { AxiosError, InternalAxiosRequestConfig } from 'axios';

// Create axios instance with base configuration
const api = axios.create({
  baseURL: '/api',
  timeout: 10000, // 10 second timeout
  headers: {
    'Content-Type': 'application/json',
  },
});

// ════════════════════════════════════════════════════════════════════════════════
// TOKEN MANAGEMENT
// ════════════════════════════════════════════════════════════════════════════════

const TOKEN_KEY = 'auth_token';

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function setToken(token: string): void {
  localStorage.setItem(TOKEN_KEY, token);
}

export function removeToken(): void {
  localStorage.removeItem(TOKEN_KEY);
}

// ════════════════════════════════════════════════════════════════════════════════
// REQUEST INTERCEPTOR
// ════════════════════════════════════════════════════════════════════════════════

/**
 * Add JWT token to every request if available.
 * 
 * INSTRUCTOR NOTE: Interceptors are middleware for HTTP requests.
 * This pattern keeps authentication logic centralized rather than
 * repeating it in every API call.
 */
api.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = getToken();
    
    if (token && config.headers) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    
    return config;
  },
  (error: AxiosError) => {
    return Promise.reject(error);
  }
);

// ════════════════════════════════════════════════════════════════════════════════
// RESPONSE INTERCEPTOR
// ════════════════════════════════════════════════════════════════════════════════

/**
 * Handle API responses and errors consistently.
 * 
 * INSTRUCTOR NOTE: This centralizes error handling so components
 * don't need to parse error responses individually.
 */
api.interceptors.response.use(
  // Success: just return the response
  (response) => response,
  
  // Error: transform to a consistent format
  (error: AxiosError<ErrorResponse>) => {
    // Handle network errors
    if (!error.response) {
      return Promise.reject({
        message: 'Network error. Please check your connection.',
        status: 0,
      });
    }
    
    const { status, data } = error.response;
    
    // Handle 401 Unauthorized - token expired or invalid
    if (status === 401) {
      removeToken();
      // Optionally redirect to login
      // window.location.href = '/login';
    }
    
    // Return the error response from the backend
    return Promise.reject({
      message: data?.message || 'An unexpected error occurred',
      status,
      validationErrors: data?.validationErrors,
    });
  }
);

export default api;
