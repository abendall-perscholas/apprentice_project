import { ErrorBoundary, ProtectedRoute } from '@/components/common';
import { Layout } from '@/components/layout';
import { AuthProvider, CartProvider, ToastProvider } from '@/context';
import { Route, Routes } from 'react-router-dom';

// Public Pages
import { LoginPage, RegisterPage } from '@/pages/Auth';
import { HomePage } from '@/pages/Home';

// Protected Pages (Employee + Admin)
import { CartPage } from '@/pages/Cart';
import { OrdersPage } from '@/pages/Orders';
import ProfilePage from '@/pages/Profile/ProfilePage';
import { RewardsPage } from '@/pages/Rewards';

// Admin Pages
import { AdminDashboard, AdminOrders, AdminRewards, AdminUsers } from '@/pages/Admin';

// Error Pages
import NotFoundPage from '@/pages/Error/NotFoundPage';

/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * INSTRUCTOR NOTES - See Lesson 320H.8: React Router & 320H.10: useContext
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * Related Lessons:
 * - 320H.8: React Router (routing configuration below)
 * - 320H.10: useContext (provider hierarchy)
 * - 320H.4: Thinking in React (component organization)
 * 
 * App.tsx is the root component that sets up:
 * 
 * 1. Context Providers (outermost to innermost):
 *    - ToastProvider: Global notifications
 *    - AuthProvider: Authentication state (user, token, login/logout)
 *    - CartProvider: Shopping cart state
 * 
 * 2. React Router Configuration:
 *    - Public routes: Home, Login, Register
 *    - Protected routes: Require authentication
 *    - Admin routes: Require ADMIN role
 * 
 * 3. Layout Wrapper:
 *    - Consistent header/footer across pages
 *    - Responsive sidebar for cart
 * 
 * Provider Order Matters:
 * - ErrorBoundary outermost to catch all errors
 * - ToastProvider outside so auth errors can show toasts
 * - AuthProvider before CartProvider (cart needs user ID)
 * ═══════════════════════════════════════════════════════════════════════════════
 */
function App() {
  return (
    <ErrorBoundary>
      <ToastProvider>
        <AuthProvider>
          <CartProvider>
            <Layout>
              <Routes>
                {/* ══════════════════════════════════════════════════════════════ */}
                {/* PUBLIC ROUTES - No authentication required */}
                {/* ══════════════════════════════════════════════════════════════ */}
                <Route path="/" element={<HomePage />} />
                <Route path="/login" element={<LoginPage />} />
                <Route path="/register" element={<RegisterPage />} />

              {/* ══════════════════════════════════════════════════════════════ */}
              {/* PROTECTED ROUTES - Require authentication (EMPLOYEE or ADMIN) */}
              {/* ══════════════════════════════════════════════════════════════ */}
              <Route
                path="/rewards"
                element={
                  <ProtectedRoute>
                    <RewardsPage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/cart"
                element={
                  <ProtectedRoute>
                    <CartPage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/orders"
                element={
                  <ProtectedRoute>
                    <OrdersPage />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/profile"
                element={
                  <ProtectedRoute>
                    <ProfilePage />
                  </ProtectedRoute>
                }
              />

              {/* ══════════════════════════════════════════════════════════════ */}
              {/* ADMIN ROUTES - Require ADMIN role */}
              {/* ══════════════════════════════════════════════════════════════ */}
              <Route
                path="/admin"
                element={
                  <ProtectedRoute requiredRole="ADMIN">
                    <AdminDashboard />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/admin/rewards"
                element={
                  <ProtectedRoute requiredRole="ADMIN">
                    <AdminRewards />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/admin/orders"
                element={
                  <ProtectedRoute requiredRole="ADMIN">
                    <AdminOrders />
                  </ProtectedRoute>
                }
              />
              <Route
                path="/admin/users"
                element={
                  <ProtectedRoute requiredRole="ADMIN">
                    <AdminUsers />
                  </ProtectedRoute>
                }
              />

              {/* ══════════════════════════════════════════════════════════════ */}
              {/* 404 - Catch all unmatched routes */}
              {/* ══════════════════════════════════════════════════════════════ */}
              <Route path="*" element={<NotFoundPage />} />
            </Routes>
          </Layout>
        </CartProvider>
      </AuthProvider>
    </ToastProvider>
    </ErrorBoundary>
  );
}

export default App;
