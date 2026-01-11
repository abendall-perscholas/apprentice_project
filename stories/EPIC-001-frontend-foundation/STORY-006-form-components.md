# STORY-006: Create Form Components (Button, Input)

**Module:** DOM Manipulation (316)  
**Date Range:** 1/27 - 1/30  
**Story Points:** 5

---

## What You're Building

Reusable form components that will be used throughout the application for all user interactions: login forms, registration, search boxes, admin forms, and more.

---

## Deliverables

| File | Purpose |
|------|---------|
| `components/common/Button/Button.tsx` | Reusable button with variants |
| `components/common/Button/Button.module.css` | Button styles |
| `components/common/Input/Input.tsx` | Form input with label and error |
| `components/common/Input/Input.module.css` | Input styles |

---

## Component Specifications

### Button Component

| Prop | Type | Description |
|------|------|-------------|
| `variant` | `'primary' \| 'secondary' \| 'danger' \| 'ghost'` | Button style |
| `size` | `'sm' \| 'md' \| 'lg'` | Button size |
| `disabled` | `boolean` | Disable the button |
| `loading` | `boolean` | Show loading spinner |
| `fullWidth` | `boolean` | Make button full width |
| `type` | `'button' \| 'submit' \| 'reset'` | Button type |
| `onClick` | `() => void` | Click handler |
| `children` | `ReactNode` | Button content |

### Input Component

| Prop | Type | Description |
|------|------|-------------|
| `label` | `string` | Input label |
| `name` | `string` | Input name (for forms) |
| `type` | `'text' \| 'email' \| 'password' \| 'number'` | Input type |
| `placeholder` | `string` | Placeholder text |
| `value` | `string` | Controlled value |
| `onChange` | `(e: ChangeEvent) => void` | Change handler |
| `error` | `string` | Error message to display |
| `disabled` | `boolean` | Disable the input |
| `required` | `boolean` | Mark as required |

---

## What They Should Look Like

### Button Variants
```
┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐
│   Add to Cart   │  │     Cancel      │  │     Delete      │
│   (Primary)     │  │   (Secondary)   │  │    (Danger)     │
│   Blue bg       │  │   Gray outline  │  │    Red bg       │
└─────────────────┘  └─────────────────┘  └─────────────────┘

┌─────────────────┐  ┌─────────────────┐
│   Loading...    │  │   Disabled      │
│   [spinner]     │  │   (grayed out)  │
└─────────────────┘  └─────────────────┘
```

### Input States
```
Normal:
┌──────────────────────────────────────┐
│ Email                                │
│ ┌──────────────────────────────────┐ │
│ │ user@example.com                 │ │
│ └──────────────────────────────────┘ │
└──────────────────────────────────────┘

Error:
┌──────────────────────────────────────┐
│ Email                           *    │
│ ┌──────────────────────────────────┐ │
│ │ invalid-email          (red bdr)│ │
│ └──────────────────────────────────┘ │
│ ⚠ Please enter a valid email         │
└──────────────────────────────────────┘
```

---

## Acceptance Criteria

```gherkin
Given a Button with variant="primary"
When I render it
Then it should have primary styling (solid background)
And it should be clickable

Given a Button with loading={true}
When I render it
Then it should show a loading spinner
And it should be disabled

Given an Input with error="Invalid email"
When I render it
Then the input should have error styling (red border)
And the error message should appear below the input

Given an Input with required={true}
When I render it
Then the label should show a required indicator (*)
```

---

## Your Task

### Step 1: Create Button Component

**File:** `components/common/Button/Button.tsx`

```tsx
import { ReactNode, ButtonHTMLAttributes } from 'react';
import styles from './Button.module.css';

// TODO: Define ButtonProps interface
interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: 'primary' | 'secondary' | 'danger' | 'ghost';
  size?: 'sm' | 'md' | 'lg';
  loading?: boolean;
  fullWidth?: boolean;
  children: ReactNode;
}

export function Button({
  variant = 'primary',
  size = 'md',
  loading = false,
  fullWidth = false,
  disabled,
  children,
  className,
  ...props
}: ButtonProps) {
  // TODO: Build className string combining:
  // - styles.button (base)
  // - styles[variant] (variant style)
  // - styles[size] (size style)
  // - fullWidth && styles.fullWidth
  // - loading && styles.loading
  // - className (custom class)
  
  const buttonClass = `
    ${styles.button}
    ${styles[variant]}
    ${styles[size]}
    ${fullWidth ? styles.fullWidth : ''}
    ${loading ? styles.loading : ''}
    ${className || ''}
  `.trim();
  
  return (
    <button
      className={buttonClass}
      disabled={disabled || loading}
      {...props}
    >
      {/* TODO: Show spinner when loading */}
      {loading && <span className={styles.spinner}>⟳</span>}
      
      {/* TODO: Hide text when loading, or show both */}
      <span className={loading ? styles.hidden : ''}>
        {children}
      </span>
    </button>
  );
}
```

### Step 2: Style the Button

**File:** `components/common/Button/Button.module.css`

```css
.button {
  /* Base styles */
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-sm);
  border: none;
  border-radius: var(--border-radius);
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  
  /* TODO: Add focus styles for accessibility */
}

.button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* Variants */
.primary {
  /* TODO: Primary button styles */
  /* background: var(--color-primary) */
  /* color: white */
}

.primary:hover:not(:disabled) {
  /* TODO: Darker on hover */
}

.secondary {
  /* TODO: Secondary button styles */
  /* background: transparent */
  /* border: 1px solid var(--color-gray-300) */
}

.danger {
  /* TODO: Danger button styles */
  /* background: var(--color-error) */
  /* color: white */
}

.ghost {
  /* TODO: Ghost button styles */
  /* background: transparent */
  /* No border */
}

/* Sizes */
.sm {
  padding: var(--spacing-xs) var(--spacing-sm);
  font-size: var(--font-size-sm);
}

.md {
  padding: var(--spacing-sm) var(--spacing-md);
  font-size: var(--font-size-base);
}

.lg {
  padding: var(--spacing-md) var(--spacing-lg);
  font-size: var(--font-size-lg);
}

/* Full width */
.fullWidth {
  width: 100%;
}

/* Loading state */
.spinner {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.hidden {
  visibility: hidden;
}
```

### Step 3: Create Input Component

**File:** `components/common/Input/Input.tsx`

```tsx
import { InputHTMLAttributes, forwardRef } from 'react';
import styles from './Input.module.css';

interface InputProps extends InputHTMLAttributes<HTMLInputElement> {
  label?: string;
  error?: string;
}

// Using forwardRef so parent components can access the input element
export const Input = forwardRef<HTMLInputElement, InputProps>(
  ({ label, error, className, id, required, ...props }, ref) => {
    // Generate ID if not provided
    const inputId = id || `input-${props.name}`;
    
    return (
      <div className={styles.inputGroup}>
        {/* TODO: Render label if provided */}
        {label && (
          <label htmlFor={inputId} className={styles.label}>
            {label}
            {required && <span className={styles.required}>*</span>}
          </label>
        )}
        
        {/* TODO: Render input with error class if error exists */}
        <input
          ref={ref}
          id={inputId}
          className={`
            ${styles.input}
            ${error ? styles.inputError : ''}
            ${className || ''}
          `}
          aria-invalid={!!error}
          aria-describedby={error ? `${inputId}-error` : undefined}
          required={required}
          {...props}
        />
        
        {/* TODO: Render error message if error exists */}
        {error && (
          <p id={`${inputId}-error`} className={styles.errorMessage}>
            {error}
          </p>
        )}
      </div>
    );
  }
);

Input.displayName = 'Input';
```

### Step 4: Style the Input

**File:** `components/common/Input/Input.module.css`

```css
.inputGroup {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-xs);
}

.label {
  font-weight: 500;
  color: var(--color-gray-700);
}

.required {
  color: var(--color-error);
  margin-left: 4px;
}

.input {
  /* TODO: Add base input styles */
  /* padding, border, border-radius */
  /* font-size, font-family */
  /* width: 100% */
}

.input:focus {
  /* TODO: Add focus styles */
  /* outline: none */
  /* border-color: var(--color-primary) */
  /* box-shadow for focus ring */
}

.inputError {
  /* TODO: Error state */
  /* border-color: var(--color-error) */
}

.errorMessage {
  color: var(--color-error);
  font-size: var(--font-size-sm);
}
```

---

## Using Your Components

```tsx
// Login form example
import { Button, Input } from '@/components/common';

function LoginForm() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [errors, setErrors] = useState({});
  
  return (
    <form onSubmit={handleSubmit}>
      <Input
        label="Email"
        type="email"
        name="email"
        value={email}
        onChange={(e) => setEmail(e.target.value)}
        error={errors.email}
        required
      />
      
      <Input
        label="Password"
        type="password"
        name="password"
        value={password}
        onChange={(e) => setPassword(e.target.value)}
        error={errors.password}
        required
      />
      
      <Button type="submit" loading={loading} fullWidth>
        Sign In
      </Button>
    </form>
  );
}
```

---

## Verification

- [ ] Button renders with all variants (primary, secondary, danger, ghost)
- [ ] Button shows loading spinner when loading={true}
- [ ] Button is disabled when disabled={true} or loading={true}
- [ ] Input shows label above input field
- [ ] Input shows error message below when error prop is set
- [ ] Input has red border when in error state
- [ ] Both components are keyboard accessible

---

## Learning Objectives

After completing this story, you should understand:
- [ ] React component props and TypeScript interfaces
- [ ] Extending HTML element attributes
- [ ] forwardRef for input refs
- [ ] Controlled components (value + onChange)
- [ ] CSS Modules for scoped styling
- [ ] Accessibility attributes (aria-invalid, aria-describedby)
