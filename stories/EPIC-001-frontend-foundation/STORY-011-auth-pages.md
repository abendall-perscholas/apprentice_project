# STORY-011: Create Login and Register Pages

**Module:** React (320)  
**Date Range:** 2/12 - 2/23  
**Story Points:** 5

---

## What You're Building

The authentication pages where users log in or create new accounts. These are complete pages with forms, validation, error handling, and integration with AuthContext.

---

## Deliverables

| File | Purpose |
|------|---------|
| `pages/Auth/Login/LoginPage.tsx` | Login form page |
| `pages/Auth/Login/LoginPage.module.css` | Login page styles |
| `pages/Auth/Login/index.ts` | Barrel export |
| `pages/Auth/Register/RegisterPage.tsx` | Registration form page |
| `pages/Auth/Register/RegisterPage.module.css` | Register page styles |
| `pages/Auth/Register/index.ts` | Barrel export |

---

## What They Should Look Like

### Login Page
```
┌─────────────────────────────────────────────────────────────┐
│  [Header]                                                   │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│                    ┌─────────────────────┐                  │
│                    │  🔐 Welcome Back    │                  │
│                    │                     │                  │
│                    │  Email              │                  │
│                    │  ┌─────────────────┐│                  │
│                    │  │                 ││                  │
│                    │  └─────────────────┘│                  │
│                    │                     │                  │
│                    │  Password           │                  │
│                    │  ┌─────────────────┐│                  │
│                    │  │ ••••••••        ││                  │
│                    │  └─────────────────┘│                  │
│                    │                     │                  │
│                    │  [    Sign In    ]  │                  │
│                    │                     │                  │
│                    │  Don't have an      │                  │
│                    │  account? Register  │                  │
│                    └─────────────────────┘                  │
│                                                             │
├─────────────────────────────────────────────────────────────┤
│  [Footer]                                                   │
└─────────────────────────────────────────────────────────────┘
```

### Register Page
```
┌─────────────────────────────────────────────────────────────┐
│                    ┌─────────────────────┐                  │
│                    │  📝 Create Account  │                  │
│                    │                     │                  │
│                    │  First Name         │                  │
│                    │  ┌─────────────────┐│                  │
│                    │  │                 ││                  │
│                    │  └─────────────────┘│                  │
│                    │                     │                  │
│                    │  Last Name          │                  │
│                    │  ┌─────────────────┐│                  │
│                    │  │                 ││                  │
│                    │  └─────────────────┘│                  │
│                    │                     │                  │
│                    │  Email              │                  │
│                    │  ┌─────────────────┐│                  │
│                    │  │                 ││                  │
│                    │  └─────────────────┘│                  │
│                    │                     │                  │
│                    │  Password           │                  │
│                    │  ┌─────────────────┐│                  │
│                    │  │                 ││                  │
│                    │  └─────────────────┘│                  │
│                    │  • 8+ characters    │                  │
│                    │  • Uppercase letter │                  │
│                    │  • Number           │                  │
│                    │                     │                  │
│                    │  Confirm Password   │                  │
│                    │  ┌─────────────────┐│                  │
│                    │  │                 ││                  │
│                    │  └─────────────────┘│                  │
│                    │                     │                  │
│                    │  [   Register    ]  │                  │
│                    │                     │                  │
│                    │  Already have an    │                  │
│                    │  account? Sign in   │                  │
│                    └─────────────────────┘                  │
└─────────────────────────────────────────────────────────────┘
```

---

## Acceptance Criteria

```gherkin
Given I am on the login page
When I submit with valid credentials
Then I should be logged in and redirected
And I should see a welcome toast

Given I am on the login page
When I submit with invalid credentials
Then I should see an error message
And I should remain on the login page

Given I am on the register page
When I submit with mismatched passwords
Then I should see "Passwords do not match" error
And the form should not submit

Given I am on the register page
When I submit with a weak password
Then I should see password requirement errors
And the form should not submit

Given I am already logged in
When I navigate to /login
Then I should be redirected to home
```

---

## Your Task

### Step 1: Create Login Page

**File:** `pages/Auth/Login/LoginPage.tsx`

```tsx
import { useState, FormEvent } from 'react';
import { Link, useNavigate, useLocation, Navigate } from 'react-router-dom';
import { useAuth } from '@/context';
import { Button, Input } from '@/components/common';
import { validateEmail, validateRequired } from '@/utils';
import styles from './LoginPage.module.css';

interface FormErrors {
  email?: string;
  password?: string;
  general?: string;
}

export function LoginPage() {
  const { login, isAuthenticated, isLoading: authLoading } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  
  // Get redirect destination from location state
  const from = (location.state as { from?: { pathname: string } })?.from?.pathname || '/';
  
  // Form state
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [errors, setErrors] = useState<FormErrors>({});
  const [isSubmitting, setIsSubmitting] = useState(false);
  
  // Redirect if already logged in
  if (isAuthenticated) {
    return <Navigate to={from} replace />;
  }
  
  const validateForm = (): boolean => {
    const newErrors: FormErrors = {};
    
    // TODO: Validate email
    if (!validateRequired(email)) {
      newErrors.email = 'Email is required';
    } else if (!validateEmail(email)) {
      newErrors.email = 'Please enter a valid email';
    }
    
    // TODO: Validate password
    if (!validateRequired(password)) {
      newErrors.password = 'Password is required';
    }
    
    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };
  
  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    
    // TODO: Validate form
    if (!validateForm()) {
      return;
    }
    
    setIsSubmitting(true);
    setErrors({});
    
    try {
      // TODO: Call login from AuthContext
      await login(email, password);
      
      // TODO: Redirect to original destination
      navigate(from, { replace: true });
    } catch (error) {
      // TODO: Show error message
      setErrors({
        general: error instanceof Error ? error.message : 'Login failed'
      });
    } finally {
      setIsSubmitting(false);
    }
  };
  
  return (
    <div className={styles.container}>
      <div className={styles.card}>
        <h1 className={styles.title}>🔐 Welcome Back</h1>
        <p className={styles.subtitle}>Sign in to your account</p>
        
        {/* TODO: Show general error if exists */}
        {errors.general && (
          <div className={styles.error}>{errors.general}</div>
        )}
        
        <form onSubmit={handleSubmit} className={styles.form}>
          {/* TODO: Email input */}
          <Input
            label="Email"
            type="email"
            name="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            error={errors.email}
            placeholder="you@company.com"
            required
          />
          
          {/* TODO: Password input */}
          <Input
            label="Password"
            type="password"
            name="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            error={errors.password}
            placeholder="Enter your password"
            required
          />
          
          {/* TODO: Submit button */}
          <Button 
            type="submit" 
            loading={isSubmitting}
            fullWidth
          >
            Sign In
          </Button>
        </form>
        
        {/* TODO: Link to register */}
        <p className={styles.footer}>
          Don't have an account?{' '}
          <Link to="/register" className={styles.link}>
            Register
          </Link>
        </p>
      </div>
    </div>
  );
}
```

### Step 2: Style Login Page

**File:** `pages/Auth/Login/LoginPage.module.css`

```css
.container {
  /* TODO: Center the card on page */
  min-height: calc(100vh - var(--header-height) - 100px);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--spacing-lg);
}

.card {
  /* TODO: Card styling */
  background: white;
  padding: var(--spacing-xl);
  border-radius: var(--border-radius);
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
  width: 100%;
  max-width: 400px;
}

.title {
  text-align: center;
  margin-bottom: var(--spacing-xs);
}

.subtitle {
  text-align: center;
  color: var(--color-gray-600);
  margin-bottom: var(--spacing-lg);
}

.form {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
}

.error {
  background: rgba(239, 68, 68, 0.1);
  color: var(--color-error);
  padding: var(--spacing-sm) var(--spacing-md);
  border-radius: var(--border-radius);
  margin-bottom: var(--spacing-md);
  text-align: center;
}

.footer {
  text-align: center;
  margin-top: var(--spacing-lg);
  color: var(--color-gray-600);
}

.link {
  color: var(--color-primary);
  text-decoration: none;
}

.link:hover {
  text-decoration: underline;
}
```

### Step 3: Create Register Page

**File:** `pages/Auth/Register/RegisterPage.tsx`

```tsx
import { useState, FormEvent } from 'react';
import { Link, useNavigate, Navigate } from 'react-router-dom';
import { useAuth } from '@/context';
import { Button, Input } from '@/components/common';
import { validateEmail, validatePassword, validateRequired, validateMatch } from '@/utils';
import styles from './RegisterPage.module.css';

interface FormData {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
  confirmPassword: string;
}

interface FormErrors {
  firstName?: string;
  lastName?: string;
  email?: string;
  password?: string;
  confirmPassword?: string;
  general?: string;
}

export function RegisterPage() {
  const { register, isAuthenticated } = useAuth();
  const navigate = useNavigate();
  
  const [formData, setFormData] = useState<FormData>({
    firstName: '',
    lastName: '',
    email: '',
    password: '',
    confirmPassword: '',
  });
  const [errors, setErrors] = useState<FormErrors>({});
  const [isSubmitting, setIsSubmitting] = useState(false);
  
  // Redirect if already logged in
  if (isAuthenticated) {
    return <Navigate to="/" replace />;
  }
  
  const handleChange = (field: keyof FormData) => (
    e: React.ChangeEvent<HTMLInputElement>
  ) => {
    setFormData((prev) => ({ ...prev, [field]: e.target.value }));
    // Clear error when user starts typing
    setErrors((prev) => ({ ...prev, [field]: undefined }));
  };
  
  const validateForm = (): boolean => {
    const newErrors: FormErrors = {};
    
    // TODO: Validate first name
    if (!validateRequired(formData.firstName)) {
      newErrors.firstName = 'First name is required';
    }
    
    // TODO: Validate last name
    if (!validateRequired(formData.lastName)) {
      newErrors.lastName = 'Last name is required';
    }
    
    // TODO: Validate email
    if (!validateRequired(formData.email)) {
      newErrors.email = 'Email is required';
    } else if (!validateEmail(formData.email)) {
      newErrors.email = 'Please enter a valid email';
    }
    
    // TODO: Validate password
    if (!validateRequired(formData.password)) {
      newErrors.password = 'Password is required';
    } else {
      const passwordResult = validatePassword(formData.password);
      if (!passwordResult.valid) {
        newErrors.password = passwordResult.errors.join('. ');
      }
    }
    
    // TODO: Validate password match
    if (!validateMatch(formData.password, formData.confirmPassword)) {
      newErrors.confirmPassword = 'Passwords do not match';
    }
    
    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };
  
  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    
    if (!validateForm()) {
      return;
    }
    
    setIsSubmitting(true);
    setErrors({});
    
    try {
      await register(
        formData.email,
        formData.password,
        formData.firstName,
        formData.lastName
      );
      navigate('/', { replace: true });
    } catch (error) {
      setErrors({
        general: error instanceof Error ? error.message : 'Registration failed'
      });
    } finally {
      setIsSubmitting(false);
    }
  };
  
  return (
    <div className={styles.container}>
      <div className={styles.card}>
        <h1 className={styles.title}>📝 Create Account</h1>
        <p className={styles.subtitle}>Join and start earning rewards</p>
        
        {errors.general && (
          <div className={styles.error}>{errors.general}</div>
        )}
        
        <form onSubmit={handleSubmit} className={styles.form}>
          {/* TODO: Name row - two inputs side by side */}
          <div className={styles.nameRow}>
            <Input
              label="First Name"
              name="firstName"
              value={formData.firstName}
              onChange={handleChange('firstName')}
              error={errors.firstName}
              required
            />
            <Input
              label="Last Name"
              name="lastName"
              value={formData.lastName}
              onChange={handleChange('lastName')}
              error={errors.lastName}
              required
            />
          </div>
          
          <Input
            label="Email"
            type="email"
            name="email"
            value={formData.email}
            onChange={handleChange('email')}
            error={errors.email}
            placeholder="you@company.com"
            required
          />
          
          <Input
            label="Password"
            type="password"
            name="password"
            value={formData.password}
            onChange={handleChange('password')}
            error={errors.password}
            required
          />
          
          {/* TODO: Password requirements hint */}
          <ul className={styles.requirements}>
            <li>At least 8 characters</li>
            <li>At least one uppercase letter</li>
            <li>At least one number</li>
          </ul>
          
          <Input
            label="Confirm Password"
            type="password"
            name="confirmPassword"
            value={formData.confirmPassword}
            onChange={handleChange('confirmPassword')}
            error={errors.confirmPassword}
            required
          />
          
          <Button type="submit" loading={isSubmitting} fullWidth>
            Create Account
          </Button>
        </form>
        
        <p className={styles.footer}>
          Already have an account?{' '}
          <Link to="/login" className={styles.link}>Sign in</Link>
        </p>
      </div>
    </div>
  );
}
```

---

## Verification

- [ ] Login form validates email and password
- [ ] Login submits and redirects on success
- [ ] Login shows error on failure
- [ ] Register validates all fields including password strength
- [ ] Register shows "passwords don't match" error
- [ ] Register creates account and auto-logs in
- [ ] Already logged in users are redirected away

---

## Learning Objectives

After completing this story, you should understand:
- [ ] Controlled form inputs in React
- [ ] Form validation before submission
- [ ] useState for form state and errors
- [ ] Conditional rendering of error messages
- [ ] Form submission with async/await
- [ ] Navigation after successful actions
