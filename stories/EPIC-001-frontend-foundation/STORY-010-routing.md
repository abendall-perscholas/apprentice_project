# STORY-010: Create Protected Routes and App Router

**Module:** TypeScript (317) + React (320)  
**Date Range:** 2/11 - 2/12  
**Story Points:** 3

---

## What You're Building

The routing configuration for the application and a ProtectedRoute component that guards authenticated pages from unauthorized access.

---

## Deliverables

| File | Purpose |
|------|---------|
| `components/common/ProtectedRoute/ProtectedRoute.tsx` | Route guard component |
| `components/common/Loading/Loading.tsx` | Loading spinner component |
| `App.tsx` | Main app with router configuration |

---

## Route Structure

| Path | Component | Protected | Admin Only |
|------|-----------|-----------|------------|
| `/` | HomePage | No | No |
| `/login` | LoginPage | No | No |
| `/register` | RegisterPage | No | No |
| `/rewards` | RewardsPage | No | No |
| `/cart` | CartPage | Yes | No |
| `/orders` | OrdersPage | Yes | No |
| `/profile` | ProfilePage | Yes | No |
| `/admin` | AdminDashboard | Yes | Yes |
| `/admin/rewards` | ManageRewards | Yes | Yes |
| `/admin/orders` | ManageOrders | Yes | Yes |
| `/admin/users` | ManageUsers | Yes | Yes |
| `*` | ErrorPage (404) | No | No |

---

## Acceptance Criteria

```gherkin
Given I am not logged in
When I try to access /cart
Then I should be redirected to /login
And after login I should return to /cart

Given I am logged in as an employee
When I try to access /admin
Then I should be redirected to home
And I should see an error message

Given I am logged in as an admin
When I access /admin
Then I should see the admin dashboard

Given I navigate to a non-existent route
When the page loads
Then I should see a 404 error page
```

---

## Your Task

### Step 1: Create Loading Component

**File:** `components/common/Loading/Loading.tsx`

```tsx
import styles from './Loading.module.css';

interface LoadingProps {
  size?: 'sm' | 'md' | 'lg';
  fullScreen?: boolean;
  message?: string;
}

export function Loading({ 
  size = 'md', 
  fullScreen = false,
  message 
}: LoadingProps) {
  const content = (
    <div className={`${styles.container} ${styles[size]}`}>
      {/* TODO: Create spinner */}
      <div className={styles.spinner} />
      
      {/* TODO: Show message if provided */}
      {message && <p className={styles.message}>{message}</p>}
    </div>
  );
  
  // TODO: If fullScreen, wrap in overlay
  if (fullScreen) {
    return (
      <div className={styles.fullScreen}>
        {content}
      </div>
    );
  }
  
  return content;
}
```

**File:** `components/common/Loading/Loading.module.css`

```css
.container {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--spacing-sm);
}

.spinner {
  /* TODO: Create spinning circle */
  border: 3px solid var(--color-gray-200);
  border-top-color: var(--color-primary);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* Sizes */
.sm .spinner { width: 16px; height: 16px; }
.md .spinner { width: 32px; height: 32px; }
.lg .spinner { width: 48px; height: 48px; }

.fullScreen {
  position: fixed;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.8);
  z-index: 999;
}

.message {
  color: var(--color-gray-600);
}
```

### Step 2: Create ProtectedRoute Component

**File:** `components/common/ProtectedRoute/ProtectedRoute.tsx`

```tsx
import { ReactNode } from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '@/context';
import { Loading } from '../Loading';

interface ProtectedRouteProps {
  children: ReactNode;
  adminOnly?: boolean;
}

export function ProtectedRoute({ children, adminOnly = false }: ProtectedRouteProps) {
  const { user, isLoading, isAuthenticated } = useAuth();
  const location = useLocation();
  
  // TODO: Show loading while auth state is being determined
  if (isLoading) {
    return <Loading fullScreen message="Loading..." />;
  }
  
  // TODO: Redirect to login if not authenticated
  // Pass current location so we can redirect back after login
  if (!isAuthenticated) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }
  
  // TODO: Check admin access if required
  if (adminOnly && user?.role !== 'ADMIN') {
    // Redirect non-admins to home
    return <Navigate to="/" replace />;
  }
  
  // TODO: Render children if all checks pass
  return <>{children}</>;
}
```

### Step 3: Configure App Router

**File:** `App.tsx`

```tsx
import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { ToastProvider, AuthProvider, CartProvider } from '@/context';
import { Layout } from '@/components/layout/Layout';
import { ProtectedRoute } from '@/components/common/ProtectedRoute';

// Pages - you'll create these in upcoming stories
import { HomePage } from '@/pages/Home';
import { LoginPage } from '@/pages/Auth/Login';
import { RegisterPage } from '@/pages/Auth/Register';
import { RewardsPage } from '@/pages/Rewards';
import { CartPage } from '@/pages/Cart';
import { OrdersPage } from '@/pages/Orders';
import { ProfilePage } from '@/pages/Profile';
import { AdminDashboard } from '@/pages/Admin/Dashboard';
import { ManageRewards } from '@/pages/Admin/ManageRewards';
import { ManageOrders } from '@/pages/Admin/ManageOrders';
import { ManageUsers } from '@/pages/Admin/ManageUsers';
import { ErrorPage } from '@/pages/Error';

function App() {
  return (
    <BrowserRouter>
      <ToastProvider>
        <AuthProvider>
          <CartProvider>
            <Layout>
              <Routes>
                {/* Public routes */}
                <Route path="/" element={<HomePage />} />
                <Route path="/login" element={<LoginPage />} />
                <Route path="/register" element={<RegisterPage />} />
                <Route path="/rewards" element={<RewardsPage />} />
                
                {/* Protected routes - require login */}
                <Route path="/cart" element={
                  <ProtectedRoute>
                    <CartPage />
                  </ProtectedRoute>
                } />
                
                <Route path="/orders" element={
                  <ProtectedRoute>
                    <OrdersPage />
                  </ProtectedRoute>
                } />
                
                <Route path="/profile" element={
                  <ProtectedRoute>
                    <ProfilePage />
                  </ProtectedRoute>
                } />
                
                {/* Admin routes - require admin role */}
                <Route path="/admin" element={
                  <ProtectedRoute adminOnly>
                    <AdminDashboard />
                  </ProtectedRoute>
                } />
                
                <Route path="/admin/rewards" element={
                  <ProtectedRoute adminOnly>
                    <ManageRewards />
                  </ProtectedRoute>
                } />
                
                <Route path="/admin/orders" element={
                  <ProtectedRoute adminOnly>
                    <ManageOrders />
                  </ProtectedRoute>
                } />
                
                <Route path="/admin/users" element={
                  <ProtectedRoute adminOnly>
                    <ManageUsers />
                  </ProtectedRoute>
                } />
                
                {/* 404 catch-all */}
                <Route path="*" element={<ErrorPage />} />
              </Routes>
            </Layout>
          </CartProvider>
        </AuthProvider>
      </ToastProvider>
    </BrowserRouter>
  );
}

export default App;
```

---

## Redirect After Login

In your LoginPage, use the saved location to redirect back:

```tsx
import { useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '@/context';

function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  
  // Get the page they tried to visit, or default to home
  const from = (location.state as { from?: Location })?.from?.pathname || '/';
  
  const handleSubmit = async (email: string, password: string) => {
    await login(email, password);
    navigate(from, { replace: true }); // Go back to where they came from
  };
}
```

---

## Verification

- [ ] Public routes accessible without login
- [ ] /cart redirects to /login when not authenticated
- [ ] After login, user is sent back to original destination
- [ ] /admin redirects employees to home
- [ ] Admins can access all /admin routes
- [ ] Loading spinner shows while auth is initializing
- [ ] Unknown routes show 404 page

---

## Learning Objectives

After completing this story, you should understand:
- [ ] React Router v6 (Routes, Route, Navigate)
- [ ] useLocation and useNavigate hooks
- [ ] Protecting routes with wrapper components
- [ ] Passing state through navigation
- [ ] Route parameters and catch-all routes
