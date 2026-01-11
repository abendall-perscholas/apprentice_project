# STORY-017: Create Error Handling and Toast Components

**Module:** React (320)  
**Date Range:** 2/12 - 2/23  
**Story Points:** 3

---

## What You're Building

The error handling infrastructure for the application: an ErrorBoundary to catch React errors, an Error page for 404s and other errors, and a Toast component to display notifications from the ToastContext.

---

## Deliverables

| File | Purpose |
|------|---------|
| `components/common/ErrorBoundary/ErrorBoundary.tsx` | React error boundary |
| `components/common/Toast/Toast.tsx` | Toast notification component |
| `components/common/Toast/Toast.module.css` | Toast styles |
| `pages/Error/ErrorPage.tsx` | 404 and error page |
| `pages/Error/ErrorPage.module.css` | Error page styles |

---

## What They Should Look Like

### Toast Notifications
```
                                    ┌─────────────────────────────────┐
                                    │ ✓ Item added to cart            │
                                    │                             [X] │
                                    └─────────────────────────────────┘
                                    
                                    ┌─────────────────────────────────┐
                                    │ ⚠ Session expired. Please login │
                                    │                             [X] │
                                    └─────────────────────────────────┘
                                    
                                    ┌─────────────────────────────────┐
                                    │ ✗ Failed to place order         │
                                    │                             [X] │
                                    └─────────────────────────────────┘
```

### Error Page (404)
```
┌─────────────────────────────────────────────────────────────────────┐
│  [Header]                                                           │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│                                                                     │
│                            😕                                       │
│                                                                     │
│                          404                                        │
│                                                                     │
│                   Page Not Found                                    │
│                                                                     │
│        The page you're looking for doesn't exist or                 │
│              has been moved to another location.                    │
│                                                                     │
│                    [Go to Home]                                     │
│                                                                     │
│                                                                     │
├─────────────────────────────────────────────────────────────────────┤
│  [Footer]                                                           │
└─────────────────────────────────────────────────────────────────────┘
```

### Error Boundary (Crash Recovery)
```
┌─────────────────────────────────────────────────────────────────────┐
│                                                                     │
│                           ⚠️                                        │
│                                                                     │
│              Something went wrong                                   │
│                                                                     │
│      We're sorry, but something unexpected happened.                │
│               Please try refreshing the page.                       │
│                                                                     │
│            [Refresh Page]    [Go to Home]                          │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Acceptance Criteria

```gherkin
Given a toast is triggered
When the toast appears
Then it should slide in from the top-right
And auto-dismiss after 5 seconds
And have a close button for manual dismissal

Given a component throws an error
When the ErrorBoundary catches it
Then a fallback UI should display
And the user should have options to recover

Given I navigate to a non-existent route
When the 404 page loads
Then I should see a friendly error message
And a button to return home
```

---

## Your Task

### Step 1: Create Toast Component

**File:** `components/common/Toast/Toast.tsx`

```tsx
import { useToast } from '@/context';
import styles from './Toast.module.css';

// Icons for different toast types
const TOAST_ICONS = {
  success: '✓',
  error: '✗',
  warning: '⚠',
  info: 'ℹ',
};

export function ToastContainer() {
  const { toasts, removeToast } = useToast();
  
  return (
    <div className={styles.container}>
      {toasts.map((toast) => (
        <div
          key={toast.id}
          className={`${styles.toast} ${styles[toast.type]}`}
          role="alert"
        >
          {/* TODO: Icon */}
          <span className={styles.icon}>
            {TOAST_ICONS[toast.type]}
          </span>
          
          {/* TODO: Message */}
          <span className={styles.message}>{toast.message}</span>
          
          {/* TODO: Close button */}
          <button
            className={styles.closeButton}
            onClick={() => removeToast(toast.id)}
            aria-label="Close notification"
          >
            ✕
          </button>
        </div>
      ))}
    </div>
  );
}
```

**File:** `components/common/Toast/Toast.module.css`

```css
.container {
  /* TODO: Position fixed at top-right */
  position: fixed;
  top: calc(var(--header-height) + var(--spacing-md));
  right: var(--spacing-md);
  z-index: 1001;
  
  /* Stack toasts vertically */
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
  
  /* Limit width */
  max-width: 400px;
  width: 100%;
}

.toast {
  /* TODO: Toast styling */
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  padding: var(--spacing-sm) var(--spacing-md);
  border-radius: var(--border-radius);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  
  /* Animation */
  animation: slideIn 0.3s ease-out;
}

@keyframes slideIn {
  from {
    transform: translateX(100%);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}

/* Toast type variants */
.success {
  background: #22C55E;
  color: white;
}

.error {
  background: #EF4444;
  color: white;
}

.warning {
  background: #F59E0B;
  color: white;
}

.info {
  background: #3B82F6;
  color: white;
}

.icon {
  font-size: 1.2rem;
  flex-shrink: 0;
}

.message {
  flex: 1;
}

.closeButton {
  background: none;
  border: none;
  color: inherit;
  cursor: pointer;
  padding: var(--spacing-xs);
  opacity: 0.8;
}

.closeButton:hover {
  opacity: 1;
}
```

### Step 2: Create ErrorBoundary Component

**File:** `components/common/ErrorBoundary/ErrorBoundary.tsx`

```tsx
import { Component, ReactNode } from 'react';
import { Button } from '../Button';
import styles from './ErrorBoundary.module.css';

interface Props {
  children: ReactNode;
  fallback?: ReactNode;
}

interface State {
  hasError: boolean;
  error: Error | null;
}

export class ErrorBoundary extends Component<Props, State> {
  constructor(props: Props) {
    super(props);
    this.state = { hasError: false, error: null };
  }
  
  // This lifecycle method catches errors in child components
  static getDerivedStateFromError(error: Error): State {
    return { hasError: true, error };
  }
  
  // Log error details
  componentDidCatch(error: Error, errorInfo: React.ErrorInfo) {
    console.error('ErrorBoundary caught an error:', error, errorInfo);
    // TODO: You could send this to an error reporting service
  }
  
  handleRefresh = () => {
    window.location.reload();
  };
  
  handleGoHome = () => {
    window.location.href = '/';
  };
  
  render() {
    if (this.state.hasError) {
      // If custom fallback provided, use it
      if (this.props.fallback) {
        return this.props.fallback;
      }
      
      // Default fallback UI
      return (
        <div className={styles.container}>
          <span className={styles.icon}>⚠️</span>
          <h1 className={styles.title}>Something went wrong</h1>
          <p className={styles.message}>
            We're sorry, but something unexpected happened.
            Please try refreshing the page.
          </p>
          
          {/* Show error in development */}
          {process.env.NODE_ENV === 'development' && this.state.error && (
            <pre className={styles.errorDetails}>
              {this.state.error.message}
            </pre>
          )}
          
          <div className={styles.actions}>
            <Button onClick={this.handleRefresh}>
              Refresh Page
            </Button>
            <Button variant="secondary" onClick={this.handleGoHome}>
              Go to Home
            </Button>
          </div>
        </div>
      );
    }
    
    return this.props.children;
  }
}
```

**File:** `components/common/ErrorBoundary/ErrorBoundary.module.css`

```css
.container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  padding: var(--spacing-xl);
  text-align: center;
}

.icon {
  font-size: 4rem;
  margin-bottom: var(--spacing-md);
}

.title {
  margin: 0 0 var(--spacing-sm);
  font-size: var(--font-size-2xl);
}

.message {
  color: var(--color-gray-600);
  margin: 0 0 var(--spacing-lg);
  max-width: 400px;
}

.errorDetails {
  background: var(--color-gray-100);
  padding: var(--spacing-md);
  border-radius: var(--border-radius);
  font-size: var(--font-size-sm);
  color: var(--color-error);
  max-width: 600px;
  overflow-x: auto;
  margin-bottom: var(--spacing-lg);
}

.actions {
  display: flex;
  gap: var(--spacing-sm);
}
```

### Step 3: Create Error Page

**File:** `pages/Error/ErrorPage.tsx`

```tsx
import { useLocation, Link } from 'react-router-dom';
import { Button } from '@/components/common';
import styles from './ErrorPage.module.css';

interface ErrorState {
  status?: number;
  message?: string;
}

export function ErrorPage() {
  const location = useLocation();
  const state = location.state as ErrorState | undefined;
  
  // Default to 404 if no error state provided
  const status = state?.status || 404;
  const message = state?.message || getDefaultMessage(status);
  
  return (
    <div className={styles.container}>
      <span className={styles.emoji}>{getEmoji(status)}</span>
      <h1 className={styles.status}>{status}</h1>
      <h2 className={styles.title}>{getTitle(status)}</h2>
      <p className={styles.message}>{message}</p>
      
      <div className={styles.actions}>
        <Link to="/">
          <Button>Go to Home</Button>
        </Link>
        <Link to="/rewards">
          <Button variant="secondary">Browse Rewards</Button>
        </Link>
      </div>
    </div>
  );
}

function getEmoji(status: number): string {
  switch (status) {
    case 404: return '😕';
    case 403: return '🚫';
    case 500: return '💥';
    default: return '❓';
  }
}

function getTitle(status: number): string {
  switch (status) {
    case 404: return 'Page Not Found';
    case 403: return 'Access Denied';
    case 500: return 'Server Error';
    default: return 'Something Went Wrong';
  }
}

function getDefaultMessage(status: number): string {
  switch (status) {
    case 404:
      return "The page you're looking for doesn't exist or has been moved to another location.";
    case 403:
      return "You don't have permission to access this page.";
    case 500:
      return "We're experiencing technical difficulties. Please try again later.";
    default:
      return 'An unexpected error occurred.';
  }
}
```

**File:** `pages/Error/ErrorPage.module.css`

```css
.container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: calc(100vh - var(--header-height) - 200px);
  padding: var(--spacing-xl);
  text-align: center;
}

.emoji {
  font-size: 5rem;
  margin-bottom: var(--spacing-md);
}

.status {
  font-size: 6rem;
  font-weight: 700;
  margin: 0;
  color: var(--color-gray-300);
  line-height: 1;
}

.title {
  font-size: var(--font-size-2xl);
  margin: var(--spacing-md) 0 var(--spacing-sm);
}

.message {
  color: var(--color-gray-600);
  max-width: 400px;
  margin: 0 0 var(--spacing-lg);
}

.actions {
  display: flex;
  gap: var(--spacing-sm);
}
```

### Step 4: Wire Up Toast in App

Update your `App.tsx` to include the ToastContainer:

```tsx
import { ToastContainer } from '@/components/common/Toast';

function App() {
  return (
    <BrowserRouter>
      <ErrorBoundary>
        <ToastProvider>
          <AuthProvider>
            <CartProvider>
              <Layout>
                <AppRoutes />
              </Layout>
              {/* Add ToastContainer here - outside Layout so it's always visible */}
              <ToastContainer />
            </CartProvider>
          </AuthProvider>
        </ToastProvider>
      </ErrorBoundary>
    </BrowserRouter>
  );
}
```

---

## Verification

- [ ] Toast notifications appear at top-right
- [ ] Toasts slide in with animation
- [ ] Toasts auto-dismiss after 5 seconds
- [ ] Toast close button works
- [ ] Different toast types have different colors
- [ ] 404 page displays for unknown routes
- [ ] 404 page has home button that works
- [ ] ErrorBoundary catches and displays React errors
- [ ] ErrorBoundary shows refresh and home buttons

---

## Learning Objectives

After completing this story, you should understand:
- [ ] React Error Boundaries (class components)
- [ ] Component lifecycle methods (getDerivedStateFromError, componentDidCatch)
- [ ] CSS animations for UX feedback
- [ ] Fixed positioning for notification overlays
- [ ] Error recovery patterns in React
