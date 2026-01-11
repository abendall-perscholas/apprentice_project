/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * PROTECTED ROUTE - Authentication/Authorization Guard
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Lesson 320H.8: React Router
 * 
 * Related Lessons:
 * - 320H.8: React Router (Navigate, useLocation)
 * - 320H.10: useContext (useAuth hook)
 * 
 * ProtectedRoute wraps routes that require authentication.
 * It redirects unauthenticated users to the login page.
 * For admin routes, it also checks the user's role.
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { useAuth } from '@/context';
import type { Role } from '@/types';
import type { ReactNode } from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { PageLoading } from '../Loading';

// ════════════════════════════════════════════════════════════════════════════════
// TYPES
// ════════════════════════════════════════════════════════════════════════════════

export interface ProtectedRouteProps {
  /** Required role (optional - if not set, just requires authentication) */
  requiredRole?: Role;
  /** Child components to render if authorized */
  children: ReactNode;
}

// ════════════════════════════════════════════════════════════════════════════════
// COMPONENT
// ════════════════════════════════════════════════════════════════════════════════

/**
 * ProtectedRoute - Route guard component.
 * 
 * @example
 * // Require authentication (any role)
 * <Route path="/orders" element={
 *   <ProtectedRoute>
 *     <OrdersPage />
 *   </ProtectedRoute>
 * } />
 * 
 * // Require specific role
 * <Route path="/admin" element={
 *   <ProtectedRoute requiredRole="ADMIN">
 *     <AdminDashboard />
 *   </ProtectedRoute>
 * } />
 */
function ProtectedRoute({ requiredRole, children }: ProtectedRouteProps) {
  const { user, isAuthenticated, isLoading } = useAuth();
  const location = useLocation();
  
  // Show loading while checking auth status
  if (isLoading) {
    return <PageLoading />;
  }
  
  // Redirect to login if not authenticated
  if (!isAuthenticated) {
    // Save the attempted URL so we can redirect after login
    return <Navigate to="/login" state={{ from: location }} replace />;
  }
  
  // Check role if required
  if (requiredRole && user?.role !== requiredRole) {
    // User is authenticated but doesn't have required role
    // Redirect to home or show unauthorized page
    return <Navigate to="/" replace />;
  }
  
  // User is authenticated (and has required role if specified)
  return <>{children}</>;
}

export default ProtectedRoute;
