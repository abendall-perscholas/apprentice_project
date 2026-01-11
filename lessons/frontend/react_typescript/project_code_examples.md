# React & TypeScript Lessons - Project Code Examples

## Overview

This guide maps each React (320H) and TypeScript (317) lesson to specific code examples in the Employee Engagement Platform. Use these real-world examples to reinforce lesson concepts.

---

## Module 317: TypeScript

### Lesson 317.1: Introduction to TypeScript

**Key Concepts:** Type annotations, interfaces, union types, generics

**Project Examples:**

| Concept | File | Description |
|---------|------|-------------|
| Interfaces | `src/types/models.ts` | User, Reward, Order interfaces |
| Union Types | `src/types/models.ts#L27` | `Role = 'ADMIN' \| 'EMPLOYEE'` |
| Generic Types | `src/types/api.ts` | `PaginatedResponse<T>` |
| Type Exports | `src/types/index.ts` | Barrel file pattern |

**Code Highlight:**
```typescript
// src/types/models.ts
export type Role = 'ADMIN' | 'EMPLOYEE';
export type OrderStatus = 'PENDING' | 'APPROVED' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED' | 'COMPLETED';

export interface User {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  role: Role;
  pointBalance: number;
}
```

---

## Module 320H: React

### Lesson 320H.1: Introduction to React

**Key Concepts:** JSX, components, component structure, virtual DOM

**Project Examples:**

| Concept | File | Description |
|---------|------|-------------|
| Functional Component | `src/pages/Home/HomePage.tsx` | Basic page component |
| JSX Syntax | `src/App.tsx` | Root component with JSX |
| Component Imports | `src/pages/index.ts` | Barrel file pattern |

**Learning Path:**
1. Read `HomePage.tsx` - simplest page component
2. Examine `App.tsx` - component hierarchy
3. Review folder structure in `src/pages/`

---

### Lesson 320H.2: React State and Props

**Key Concepts:** Props, prop types, component communication

**Project Examples:**

| Concept | File | Description |
|---------|------|-------------|
| Props Interface | `src/components/common/Button/Button.tsx` | `ButtonProps` interface |
| Children Prop | `src/components/common/Card/Card.tsx` | Composition pattern |
| Props Drilling | `src/pages/Profile/ProfilePage.tsx` | User data from context |

**Code Highlight:**
```typescript
// src/components/common/Button/Button.tsx
export interface ButtonProps extends HTMLButtonElement {
  variant?: 'primary' | 'secondary' | 'danger';
  size?: 'sm' | 'md' | 'lg';
  loading?: boolean;
  children: ReactNode;
}
```

---

### Lesson 320H.3: React Hooks: useState

**Key Concepts:** State management, setter functions, state updates

**Project Examples:**

| Concept | File | Description |
|---------|------|-------------|
| Simple State | `src/pages/Auth/LoginPage.tsx` | Form input state |
| Boolean State | `src/components/layout/Header/Header.tsx` | Menu toggle |
| Object State | `src/pages/Admin/ManageRewards.tsx` | Form data object |
| Array State | `src/pages/Rewards/RewardsPage.tsx` | Rewards list |

**Code Highlight:**
```typescript
// src/pages/Auth/LoginPage.tsx
const [email, setEmail] = useState('');
const [password, setPassword] = useState('');
const [errors, setErrors] = useState<FormErrors>({});
const [isSubmitting, setIsSubmitting] = useState(false);
```

**Pattern: Loading/Error/Data State**
```typescript
// Common pattern in data-fetching components
const [data, setData] = useState<Reward[]>([]);
const [loading, setLoading] = useState(true);
const [error, setError] = useState<string | null>(null);
```

---

### Lesson 320H.4: Thinking in React

**Key Concepts:** Component hierarchy, single responsibility, composition

**Project Examples:**

| Concept | File | Description |
|---------|------|-------------|
| Component Composition | `src/components/common/Card/Card.tsx` | Card.Header, Card.Body, Card.Footer |
| Layout Composition | `src/components/layout/Layout/Layout.tsx` | Header + Main + Footer |
| Page Hierarchy | `src/App.tsx` | Routes → Layout → Pages |

**Component Tree:**
```
App
├── ToastProvider
│   └── AuthProvider
│       └── CartProvider
│           └── Routes
│               └── Layout
│                   ├── Header
│                   ├── Main (page content)
│                   ├── Footer
│                   └── ToastContainer
```

---

### Lesson 320H.5: Interactive React Components

**Key Concepts:** Event handling, controlled inputs, form submission

**Project Examples:**

| Concept | File | Description |
|---------|------|-------------|
| Form Handling | `src/pages/Auth/LoginPage.tsx` | Login form |
| Click Events | `src/pages/Cart/CartPage.tsx` | Quantity buttons |
| Toggle State | `src/components/layout/Header/Header.tsx` | Mobile menu |
| Modal Interaction | `src/pages/Admin/ManageRewards.tsx` | Add/Edit modal |

**Code Highlight:**
```typescript
// src/pages/Auth/LoginPage.tsx
const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
  e.preventDefault();
  setIsSubmitting(true);
  
  try {
    await login(email, password);
    navigate(from, { replace: true });
  } catch (err) {
    setErrors({ general: 'Invalid credentials' });
  } finally {
    setIsSubmitting(false);
  }
};
```

---

### Lesson 320H.6: React Hooks: useRef

**Key Concepts:** DOM references, mutable values, focus management

**Project Examples:**

| Concept | File | Description |
|---------|------|-------------|
| Focus Management | `src/components/common/Modal/Modal.tsx` | Focus trap in modal |
| DOM Reference | `src/components/common/Modal/Modal.tsx` | Modal content ref |

**Code Highlight:**
```typescript
// src/components/common/Modal/Modal.tsx
const contentRef = useRef<HTMLDivElement>(null);

useEffect(() => {
  if (isOpen && contentRef.current) {
    contentRef.current.focus();
  }
}, [isOpen]);
```

---

### Lesson 320H.7: React Hooks: useEffect

**Key Concepts:** Side effects, dependencies, cleanup

**Project Examples:**

| Concept | File | Description |
|---------|------|-------------|
| Data Fetching | `src/pages/Rewards/RewardsPage.tsx` | Load rewards on mount |
| Cleanup Pattern | `src/pages/Orders/OrdersPage.tsx` | isMounted flag |
| Session Restore | `src/context/AuthContext.tsx` | Check token on mount |
| Keyboard Events | `src/components/common/Modal/Modal.tsx` | Escape key handler |

**Code Highlight - Data Fetching with Cleanup:**
```typescript
// src/pages/Rewards/RewardsPage.tsx
useEffect(() => {
  let isMounted = true;
  
  const fetchData = async () => {
    try {
      const data = await rewardService.getActiveRewards();
      if (isMounted) {
        setRewards(data);
      }
    } catch (err) {
      if (isMounted) {
        setError('Failed to load rewards');
      }
    } finally {
      if (isMounted) {
        setLoading(false);
      }
    }
  };
  
  fetchData();
  
  return () => {
    isMounted = false;
  };
}, []);
```

---

### Lesson 320H.8: React Router

**Key Concepts:** Routes, navigation, URL parameters, protected routes

**Project Examples:**

| Concept | File | Description |
|---------|------|-------------|
| Route Config | `src/App.tsx` | All application routes |
| Protected Route | `src/components/common/ProtectedRoute/ProtectedRoute.tsx` | Auth guard |
| Navigation | `src/pages/Auth/LoginPage.tsx` | `useNavigate` hook |
| Active Links | `src/components/layout/Header/Header.tsx` | `NavLink` component |
| Location State | `src/components/common/ProtectedRoute/ProtectedRoute.tsx` | Redirect after login |

**Code Highlight:**
```typescript
// src/App.tsx
<Routes>
  {/* Public Routes */}
  <Route path="/" element={<HomePage />} />
  <Route path="/login" element={<LoginPage />} />
  
  {/* Protected Routes - Employee */}
  <Route path="/rewards" element={
    <ProtectedRoute>
      <RewardsPage />
    </ProtectedRoute>
  } />
  
  {/* Protected Routes - Admin Only */}
  <Route path="/admin/*" element={
    <ProtectedRoute requiredRole="ADMIN">
      <AdminRoutes />
    </ProtectedRoute>
  } />
</Routes>
```

---

### Lesson 320H.9: React Hooks: useReducer

**Key Concepts:** Complex state, actions, reducers

**Project Examples:**

The current project uses `useState` for most state management, but `useReducer` would be ideal for:
- Cart state with multiple actions (add, remove, update quantity, clear)
- Form state with validation

**Suggested Enhancement:**
```typescript
// Example: Cart with useReducer (teaching opportunity)
type CartAction = 
  | { type: 'ADD_ITEM'; payload: CartItem }
  | { type: 'REMOVE_ITEM'; payload: number }
  | { type: 'UPDATE_QUANTITY'; payload: { id: number; quantity: number } }
  | { type: 'CLEAR' };

function cartReducer(state: CartItem[], action: CartAction): CartItem[] {
  switch (action.type) {
    case 'ADD_ITEM':
      return [...state, action.payload];
    // ... other cases
  }
}
```

---

### Lesson 320H.10: React Hooks: useContext

**Key Concepts:** Global state, Provider pattern, custom hooks

**Project Examples:**

| Concept | File | Description |
|---------|------|-------------|
| Auth Context | `src/context/AuthContext.tsx` | User state, login/logout |
| Cart Context | `src/context/CartContext.tsx` | Shopping cart state |
| Toast Context | `src/context/ToastContext.tsx` | Notification queue |
| Custom Hook | `src/context/AuthContext.tsx#useAuth` | `useAuth()` hook |

**Code Highlight - Context Pattern:**
```typescript
// src/context/AuthContext.tsx

// 1. Create context with default value
const AuthContext = createContext<AuthContextType | undefined>(undefined);

// 2. Provider component wraps app
export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  
  const value = useMemo(() => ({
    user,
    isAuthenticated: !!user,
    login,
    logout,
    register,
  }), [user]);
  
  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
}

// 3. Custom hook for consuming context
export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within AuthProvider');
  }
  return context;
}
```

---

### Lesson 320H.11: React Performance: useMemo and useCallback

**Key Concepts:** Memoization, preventing unnecessary re-renders, referential equality, performance optimization

**Learning Objectives:**
- Understand when React re-renders components
- Use `useMemo` to cache expensive calculations
- Use `useCallback` to maintain function reference stability
- Identify when memoization is beneficial vs. premature optimization

**Why Performance Optimization Matters:**

React re-renders components when:
1. State changes
2. Props change
3. Parent component re-renders

Without memoization, every re-render:
- Recalculates all values
- Creates new function references
- Can trigger unnecessary child re-renders

**Project Examples:**

| Concept | File | Description |
|---------|------|-------------|
| useMemo for context value | `src/context/AuthContext.tsx` | Prevents context consumers from re-rendering |
| useMemo for filtered data | `src/pages/Rewards/RewardsPage.tsx` | Caches filtered/sorted rewards list |
| useCallback for handlers | `src/pages/Cart/CartPage.tsx` | Stable function refs for child components |
| useCallback in context | `src/context/CartContext.tsx` | Stable add/remove functions |

**Code Highlight - useMemo for Expensive Calculations:**
```typescript
// src/pages/Rewards/RewardsPage.tsx

function RewardsPage() {
  const [rewards, setRewards] = useState<Reward[]>([]);
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedCategory, setSelectedCategory] = useState<string>('all');
  const [sortBy, setSortBy] = useState<'name' | 'points'>('name');

  // ❌ BAD: Filters and sorts on EVERY render
  // const filteredRewards = rewards
  //   .filter(r => r.name.toLowerCase().includes(searchTerm.toLowerCase()))
  //   .filter(r => selectedCategory === 'all' || r.category === selectedCategory)
  //   .sort((a, b) => sortBy === 'name' ? a.name.localeCompare(b.name) : a.pointCost - b.pointCost);

  // ✅ GOOD: Only recalculates when dependencies change
  const filteredRewards = useMemo(() => {
    console.log('Filtering rewards...'); // Only logs when actually recalculating
    return rewards
      .filter(r => r.name.toLowerCase().includes(searchTerm.toLowerCase()))
      .filter(r => selectedCategory === 'all' || r.category === selectedCategory)
      .sort((a, b) => sortBy === 'name' 
        ? a.name.localeCompare(b.name) 
        : a.pointCost - b.pointCost
      );
  }, [rewards, searchTerm, selectedCategory, sortBy]);

  return (
    <div>
      {filteredRewards.map(reward => (
        <RewardCard key={reward.id} reward={reward} />
      ))}
    </div>
  );
}
```

**Code Highlight - useCallback for Stable Function References:**
```typescript
// src/context/CartContext.tsx

export function CartProvider({ children }: { children: ReactNode }) {
  const [items, setItems] = useState<CartItem[]>([]);

  // ❌ BAD: New function created on every render
  // const addToCart = (reward: Reward, quantity: number) => {
  //   setItems(prev => [...prev, { reward, quantity }]);
  // };

  // ✅ GOOD: Same function reference unless setItems changes
  const addToCart = useCallback((reward: Reward, quantity: number) => {
    setItems(prev => {
      const existing = prev.find(item => item.reward.id === reward.id);
      if (existing) {
        return prev.map(item =>
          item.reward.id === reward.id
            ? { ...item, quantity: item.quantity + quantity }
            : item
        );
      }
      return [...prev, { reward, quantity }];
    });
  }, []);

  const removeFromCart = useCallback((rewardId: number) => {
    setItems(prev => prev.filter(item => item.reward.id !== rewardId));
  }, []);

  const updateQuantity = useCallback((rewardId: number, quantity: number) => {
    setItems(prev => prev.map(item =>
      item.reward.id === rewardId ? { ...item, quantity } : item
    ));
  }, []);

  const clearCart = useCallback(() => {
    setItems([]);
  }, []);

  // Memoize the total calculation
  const total = useMemo(() => 
    items.reduce((sum, item) => sum + item.reward.pointCost * item.quantity, 0),
    [items]
  );

  // Memoize the context value to prevent unnecessary re-renders
  const value = useMemo(() => ({
    items,
    total,
    addToCart,
    removeFromCart,
    updateQuantity,
    clearCart,
  }), [items, total, addToCart, removeFromCart, updateQuantity, clearCart]);

  return (
    <CartContext.Provider value={value}>
      {children}
    </CartContext.Provider>
  );
}
```

**Code Highlight - useCallback with Event Handlers:**
```typescript
// src/pages/Cart/CartPage.tsx

function CartPage() {
  const { items, updateQuantity, removeFromCart } = useCart();

  // ✅ Stable reference - child components won't re-render unnecessarily
  const handleQuantityChange = useCallback((rewardId: number, newQuantity: number) => {
    if (newQuantity < 1) {
      removeFromCart(rewardId);
    } else {
      updateQuantity(rewardId, newQuantity);
    }
  }, [updateQuantity, removeFromCart]);

  return (
    <div>
      {items.map(item => (
        <CartItem 
          key={item.reward.id}
          item={item}
          onQuantityChange={handleQuantityChange}  // Same reference each render
        />
      ))}
    </div>
  );
}

// Child component can use React.memo for optimization
const CartItem = React.memo(function CartItem({ 
  item, 
  onQuantityChange 
}: CartItemProps) {
  console.log(`Rendering CartItem: ${item.reward.name}`);
  
  return (
    <div>
      <span>{item.reward.name}</span>
      <button onClick={() => onQuantityChange(item.reward.id, item.quantity - 1)}>-</button>
      <span>{item.quantity}</span>
      <button onClick={() => onQuantityChange(item.reward.id, item.quantity + 1)}>+</button>
    </div>
  );
});
```

**When to Use (and When NOT to Use):**

| Use useMemo When... | Don't Use When... |
|---------------------|-------------------|
| Expensive calculations (filtering large arrays, complex math) | Simple calculations |
| Creating objects passed to memoized children | The value is a primitive |
| Deriving state from props/state | The calculation is trivial |

| Use useCallback When... | Don't Use When... |
|-------------------------|-------------------|
| Passing callbacks to memoized children (React.memo) | The child isn't memoized |
| Callbacks are dependencies of other hooks | The function is only used in the parent |
| Context provider values | Simple event handlers with no children |

**Common Mistakes:**

```typescript
// ❌ MISTAKE 1: Missing dependencies
const handleClick = useCallback(() => {
  console.log(count); // 'count' is stale!
}, []); // Should include [count]

// ❌ MISTAKE 2: Memoizing everything (premature optimization)
const name = useMemo(() => `${firstName} ${lastName}`, [firstName, lastName]);
// Just use: const name = `${firstName} ${lastName}`;

// ❌ MISTAKE 3: New object in dependency array
const handleSubmit = useCallback(() => {
  submitForm(formData);
}, [formData]); // If formData is new object each render, useCallback is useless

// ✅ FIX: Use specific values
const handleSubmit = useCallback(() => {
  submitForm({ email, password });
}, [email, password]);
```

**Lab Exercise: GLAB 320H.11.1 - Optimizing Component Re-renders**

1. Add `console.log` statements to identify unnecessary re-renders
2. Implement `useMemo` for the filtered rewards list in `RewardsPage.tsx`
3. Implement `useCallback` for cart handlers in `CartContext.tsx`
4. Wrap `RewardCard` with `React.memo` and verify reduced re-renders
5. Measure performance improvement with React DevTools Profiler

---

## Assignment Mapping

| Assignment | Lesson | Project Component |
|------------|--------|-------------------|
| ALAB 320H.1.1 - React Page Layout | 320H.1 | `HomePage.tsx` |
| GLAB 320H.2.1 - Simple React App | 320H.2 | All components |
| ALAB 320H.3.1 - Rendering Arrays | 320H.3 | `RewardsPage.tsx` |
| PQuiz 320.5 - Reactive Components | 320H.5 | `LoginPage.tsx`, `CartPage.tsx` |
| GLAB 320H.7.1 - Movie Search | 320H.7 | Data fetching pattern |
| GLAB 320H.8.1 - React Router App | 320H.8 | `App.tsx`, `ProtectedRoute.tsx` |
| ALAB 320H.9.1 - Todo List | 320H.9 | (Enhancement opportunity) |
| GLAB 320H.11.1 - Performance Optimization | 320H.11 | `AuthContext.tsx`, `RewardsPage.tsx` |
| KBA 320 - React Fundamentals | All | Entire frontend |

---

## Study Guide: Building the Employee Engagement Platform

### Week 1: Foundation (320H.1-320H.3)
- Understand component structure
- Practice with state management
- Build simple interactive forms

### Week 2: Architecture (320H.4-320H.6)
- Design component hierarchies
- Implement reusable components
- Handle DOM interactions

### Week 3: Data & Routing (320H.7-320H.8)
- Fetch data from APIs
- Implement cleanup patterns
- Set up navigation

### Week 4: State Management & Performance (320H.9-320H.11)
- Global state with Context
- Complex state with useReducer
- Performance optimization with useMemo and useCallback
- Complete application integration
