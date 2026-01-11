# STORY-009: Create Context Providers (Auth & Cart)

**Module:** Advanced JavaScript (308A)  
**Date Range:** 2/5 - 2/10  
**Story Points:** 5

---

## What You're Building

React Context providers that manage global state: AuthContext for user authentication and CartContext for shopping cart. These will be used throughout the application.

---

## Deliverables

| File | Purpose |
|------|---------|
| `context/AuthContext.tsx` | Authentication state & methods |
| `context/CartContext.tsx` | Shopping cart state & methods |
| `context/ToastContext.tsx` | Global toast notifications |
| `context/index.ts` | Barrel export |

---

## State Architecture

```
App
├── ToastProvider         (Toast notifications)
│   └── AuthProvider      (User authentication)
│       └── CartProvider  (Shopping cart - depends on auth)
│           └── Layout
│               └── Pages...
```

---

## Acceptance Criteria

```gherkin
Given I log in successfully
When the login completes
Then the user should be stored in AuthContext
And isAuthenticated should be true
And the Header should show my name

Given I add an item to cart
When I navigate to another page
Then the cart should still contain my items
And the cart badge should show the count

Given I log out
When the logout completes
Then the user should be null
And the cart should be cleared
And I should be redirected to home

Given the page loads with a stored token
When AuthContext initializes
Then it should fetch and restore the user
And show a loading state while fetching
```

---

## Your Task

### Step 1: Create Toast Context

**File:** `context/ToastContext.tsx`

```tsx
import { createContext, useContext, useState, ReactNode, useCallback } from 'react';

// Toast types
type ToastType = 'success' | 'error' | 'warning' | 'info';

interface Toast {
  id: string;
  message: string;
  type: ToastType;
}

interface ToastContextType {
  toasts: Toast[];
  showToast: (message: string, type?: ToastType) => void;
  removeToast: (id: string) => void;
}

const ToastContext = createContext<ToastContextType | null>(null);

export function ToastProvider({ children }: { children: ReactNode }) {
  const [toasts, setToasts] = useState<Toast[]>([]);
  
  const showToast = useCallback((message: string, type: ToastType = 'info') => {
    const id = Date.now().toString();
    const toast: Toast = { id, message, type };
    
    // TODO: Add toast to array
    setToasts((prev) => [...prev, toast]);
    
    // TODO: Auto-remove after 5 seconds
    setTimeout(() => {
      removeToast(id);
    }, 5000);
  }, []);
  
  const removeToast = useCallback((id: string) => {
    // TODO: Remove toast by id
    setToasts((prev) => prev.filter((t) => t.id !== id));
  }, []);
  
  return (
    <ToastContext.Provider value={{ toasts, showToast, removeToast }}>
      {children}
    </ToastContext.Provider>
  );
}

export function useToast() {
  const context = useContext(ToastContext);
  if (!context) {
    throw new Error('useToast must be used within a ToastProvider');
  }
  return context;
}
```

### Step 2: Create Auth Context

**File:** `context/AuthContext.tsx`

```tsx
import { createContext, useContext, useState, useEffect, ReactNode } from 'react';
import { User } from '@/types';
import { authService, getToken, clearToken } from '@/services';
import { useToast } from './ToastContext';

interface AuthContextType {
  user: User | null;
  isLoading: boolean;
  isAuthenticated: boolean;
  login: (email: string, password: string) => Promise<void>;
  register: (email: string, password: string, firstName: string, lastName: string) => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthContextType | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const { showToast } = useToast();
  
  // Check for existing token on mount
  useEffect(() => {
    async function loadUser() {
      const token = getToken();
      
      if (token) {
        try {
          // TODO: Fetch current user from API
          const currentUser = await authService.getCurrentUser();
          setUser(currentUser);
        } catch (error) {
          // Token invalid, clear it
          clearToken();
        }
      }
      
      setIsLoading(false);
    }
    
    loadUser();
  }, []);
  
  const login = async (email: string, password: string) => {
    try {
      // TODO: Call auth service login
      const loggedInUser = await authService.login({ email, password });
      setUser(loggedInUser);
      showToast(`Welcome back, ${loggedInUser.firstName}!`, 'success');
    } catch (error) {
      showToast(error instanceof Error ? error.message : 'Login failed', 'error');
      throw error;
    }
  };
  
  const register = async (
    email: string, 
    password: string, 
    firstName: string, 
    lastName: string
  ) => {
    try {
      // TODO: Call auth service register
      const newUser = await authService.register({ 
        email, 
        password, 
        firstName, 
        lastName 
      });
      setUser(newUser);
      showToast(`Welcome, ${newUser.firstName}!`, 'success');
    } catch (error) {
      showToast(error instanceof Error ? error.message : 'Registration failed', 'error');
      throw error;
    }
  };
  
  const logout = () => {
    // TODO: Clear token and user
    authService.logout();
    setUser(null);
    showToast('You have been logged out', 'info');
  };
  
  return (
    <AuthContext.Provider 
      value={{
        user,
        isLoading,
        isAuthenticated: !!user,
        login,
        register,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}
```

### Step 3: Create Cart Context

**File:** `context/CartContext.tsx`

```tsx
import { createContext, useContext, useState, useEffect, ReactNode, useMemo } from 'react';
import { Reward, CartItem, Cart } from '@/types';
import { useAuth } from './AuthContext';
import { useToast } from './ToastContext';

interface CartContextType {
  cart: Cart;
  addToCart: (reward: Reward, quantity?: number) => void;
  removeFromCart: (rewardId: number) => void;
  updateQuantity: (rewardId: number, quantity: number) => void;
  clearCart: () => void;
}

const CartContext = createContext<CartContextType | null>(null);

// Local storage key for cart persistence
const CART_STORAGE_KEY = 'cart_items';

export function CartProvider({ children }: { children: ReactNode }) {
  const [items, setItems] = useState<CartItem[]>([]);
  const { user } = useAuth();
  const { showToast } = useToast();
  
  // Load cart from localStorage on mount
  useEffect(() => {
    const stored = localStorage.getItem(CART_STORAGE_KEY);
    if (stored) {
      try {
        setItems(JSON.parse(stored));
      } catch {
        localStorage.removeItem(CART_STORAGE_KEY);
      }
    }
  }, []);
  
  // Save cart to localStorage when it changes
  useEffect(() => {
    localStorage.setItem(CART_STORAGE_KEY, JSON.stringify(items));
  }, [items]);
  
  // Clear cart when user logs out
  useEffect(() => {
    if (!user) {
      setItems([]);
    }
  }, [user]);
  
  // Calculate cart totals
  const cart = useMemo<Cart>(() => {
    const totalPoints = items.reduce(
      (sum, item) => sum + item.reward.pointCost * item.quantity, 
      0
    );
    const itemCount = items.reduce(
      (sum, item) => sum + item.quantity, 
      0
    );
    
    return { items, totalPoints, itemCount };
  }, [items]);
  
  const addToCart = (reward: Reward, quantity = 1) => {
    setItems((prev) => {
      // TODO: Check if item already in cart
      const existingIndex = prev.findIndex(
        (item) => item.reward.id === reward.id
      );
      
      if (existingIndex >= 0) {
        // TODO: Update quantity if exists
        const updated = [...prev];
        updated[existingIndex] = {
          ...updated[existingIndex],
          quantity: updated[existingIndex].quantity + quantity,
        };
        return updated;
      }
      
      // TODO: Add new item
      return [...prev, { reward, quantity }];
    });
    
    showToast(`Added ${reward.name} to cart`, 'success');
  };
  
  const removeFromCart = (rewardId: number) => {
    setItems((prev) => prev.filter((item) => item.reward.id !== rewardId));
    showToast('Item removed from cart', 'info');
  };
  
  const updateQuantity = (rewardId: number, quantity: number) => {
    if (quantity <= 0) {
      removeFromCart(rewardId);
      return;
    }
    
    setItems((prev) => 
      prev.map((item) =>
        item.reward.id === rewardId
          ? { ...item, quantity }
          : item
      )
    );
  };
  
  const clearCart = () => {
    setItems([]);
    localStorage.removeItem(CART_STORAGE_KEY);
  };
  
  return (
    <CartContext.Provider 
      value={{ cart, addToCart, removeFromCart, updateQuantity, clearCart }}
    >
      {children}
    </CartContext.Provider>
  );
}

export function useCart() {
  const context = useContext(CartContext);
  if (!context) {
    throw new Error('useCart must be used within a CartProvider');
  }
  return context;
}
```

### Step 4: Create Barrel Export

**File:** `context/index.ts`

```typescript
export { ToastProvider, useToast } from './ToastContext';
export { AuthProvider, useAuth } from './AuthContext';
export { CartProvider, useCart } from './CartContext';
```

### Step 5: Wire Up App.tsx

Update your `App.tsx` to use the providers:

```tsx
import { BrowserRouter } from 'react-router-dom';
import { ToastProvider, AuthProvider, CartProvider } from '@/context';
import { Layout } from '@/components/layout';
import { AppRoutes } from './routes';

function App() {
  return (
    <BrowserRouter>
      <ToastProvider>
        <AuthProvider>
          <CartProvider>
            <Layout>
              <AppRoutes />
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

## Usage Examples

```tsx
// In Header component
import { useAuth, useCart } from '@/context';

function Header() {
  const { user, logout } = useAuth();
  const { cart } = useCart();
  
  return (
    <header>
      {user && <span>Welcome, {user.firstName}</span>}
      <span>Cart: {cart.itemCount} items</span>
    </header>
  );
}

// In RewardCard component
import { useCart } from '@/context';

function RewardCard({ reward }) {
  const { addToCart } = useCart();
  
  return (
    <Card>
      <h3>{reward.name}</h3>
      <Button onClick={() => addToCart(reward)}>
        Add to Cart
      </Button>
    </Card>
  );
}
```

---

## Verification

- [ ] AuthContext loads user from stored token on mount
- [ ] Login updates user and shows welcome toast
- [ ] Logout clears user and cart
- [ ] Cart persists to localStorage
- [ ] Cart clears when user logs out
- [ ] Cart badge updates when items are added/removed
- [ ] Toasts auto-dismiss after 5 seconds

---

## Learning Objectives

After completing this story, you should understand:
- [ ] React Context API (createContext, useContext)
- [ ] Custom hooks (useAuth, useCart, useToast)
- [ ] useEffect for side effects
- [ ] useMemo for derived state
- [ ] useCallback for stable function references
- [ ] localStorage for persistence
- [ ] Provider composition pattern
