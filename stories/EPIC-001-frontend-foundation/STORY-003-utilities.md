# STORY-003: Create Utility Functions

**Module:** JavaScript Fundamentals (308)  
**Date Range:** 1/21 - 1/26  
**Story Points:** 3

---

## What You're Building

Reusable utility functions that format data and validate user input throughout the application. These functions will be used in components across the entire platform.

---

## Deliverables

| File | Purpose |
|------|---------|
| `utils/formatters.ts` | Functions to format points, dates, currency |
| `utils/validators.ts` | Functions to validate email, password, required fields |
| `utils/index.ts` | Barrel export |

---

## Where These Will Be Used

| Function | Used In |
|----------|---------|
| `formatPoints(1500)` → "1,500 pts" | RewardCard, Cart, Header points display |
| `formatDate("2026-01-15T...")` → "Jan 15, 2026" | OrdersPage, AdminOrders |
| `formatDateTime(...)` → "Jan 15, 2026 at 3:30 PM" | Order details |
| `validateEmail(email)` | LoginPage, RegisterPage |
| `validatePassword(password)` | RegisterPage |
| `validateRequired(value)` | All forms |

---

## Acceptance Criteria

```gherkin
Given I call formatPoints with 1500
When the function returns
Then I should get "1,500 pts"

Given I call formatPoints with 0
When the function returns
Then I should get "0 pts"

Given I call formatDate with an ISO date string
When the function returns
Then I should get a human-readable format like "Jan 15, 2026"

Given I call validateEmail with "user@example.com"
When the function returns
Then I should get true

Given I call validateEmail with "invalid-email"
When the function returns
Then I should get false

Given I call validatePassword with "Password1"
When the function returns
Then I should get { valid: true, errors: [] }

Given I call validatePassword with "weak"
When the function returns
Then I should get { valid: false, errors: ["Must be at least 8 characters", "Must contain uppercase", "Must contain number"] }
```

---

## Your Task

### Step 1: Create Formatters

**File:** `utils/formatters.ts`

```typescript
/**
 * Format a number as points display
 * @example formatPoints(1500) → "1,500 pts"
 * @example formatPoints(0) → "0 pts"
 */
export function formatPoints(points: number): string {
  // TODO: Use toLocaleString() to add commas
  // TODO: Append " pts" suffix
  // Hint: What if points is negative? Handle that case.
}

/**
 * Format an ISO date string to readable format
 * @example formatDate("2026-01-15T10:30:00Z") → "Jan 15, 2026"
 */
export function formatDate(isoString: string): string {
  // TODO: Create a Date object from the ISO string
  // TODO: Use toLocaleDateString() with options
  // Hint: { month: 'short', day: 'numeric', year: 'numeric' }
}

/**
 * Format an ISO date string to readable date and time
 * @example formatDateTime("2026-01-15T10:30:00Z") → "Jan 15, 2026 at 10:30 AM"
 */
export function formatDateTime(isoString: string): string {
  // TODO: Format both date and time
  // Hint: You can call formatDate() and add time portion
}

/**
 * Format order status for display
 * @example formatStatus("PENDING") → "Pending"
 * @example formatStatus("IN_PROGRESS") → "In Progress"
 */
export function formatStatus(status: string): string {
  // TODO: Convert SCREAMING_CASE to Title Case
  // Hint: toLowerCase(), split('_'), capitalize each word, join(' ')
}
```

### Step 2: Create Validators

**File:** `utils/validators.ts`

```typescript
/**
 * Validation result type
 */
export interface ValidationResult {
  valid: boolean;
  errors: string[];
}

/**
 * Validate an email address
 * @returns true if valid email format
 */
export function validateEmail(email: string): boolean {
  // TODO: Check if email is empty (return false)
  // TODO: Use regex to validate email format
  // Hint: /^[^\s@]+@[^\s@]+\.[^\s@]+$/ is a simple email regex
}

/**
 * Validate a password meets requirements
 * Requirements:
 * - At least 8 characters
 * - At least one uppercase letter
 * - At least one lowercase letter
 * - At least one number
 */
export function validatePassword(password: string): ValidationResult {
  const errors: string[] = [];
  
  // TODO: Check minimum length (8 characters)
  // If fails, push "Must be at least 8 characters" to errors
  
  // TODO: Check for uppercase letter
  // Hint: /[A-Z]/.test(password)
  
  // TODO: Check for lowercase letter
  
  // TODO: Check for number
  
  return {
    valid: errors.length === 0,
    errors
  };
}

/**
 * Validate a field is not empty
 */
export function validateRequired(value: string): boolean {
  // TODO: Return true if value is not empty after trimming
}

/**
 * Validate a field meets minimum length
 */
export function validateMinLength(value: string, minLength: number): boolean {
  // TODO: Return true if value length >= minLength
}

/**
 * Validate two values match (for password confirmation)
 */
export function validateMatch(value1: string, value2: string): boolean {
  // TODO: Return true if values are equal
}
```

### Step 3: Create Barrel Export

**File:** `utils/index.ts`

```typescript
export * from './formatters';
export * from './validators';
```

---

## Testing Your Work

Create a test file or use the browser console:

```typescript
import { formatPoints, formatDate, validateEmail, validatePassword } from '@/utils';

// Test formatPoints
console.log(formatPoints(1500)); // Expected: "1,500 pts"
console.log(formatPoints(0));    // Expected: "0 pts"

// Test formatDate
console.log(formatDate("2026-01-15T10:30:00Z")); // Expected: "Jan 15, 2026"

// Test validateEmail
console.log(validateEmail("user@example.com")); // Expected: true
console.log(validateEmail("invalid"));          // Expected: false

// Test validatePassword
console.log(validatePassword("Password1")); // Expected: { valid: true, errors: [] }
console.log(validatePassword("weak"));      // Expected: { valid: false, errors: [...] }
```

---

## Learning Objectives

After completing this story, you should understand:
- [ ] Pure functions (no side effects, same input = same output)
- [ ] TypeScript function signatures and return types
- [ ] Regular expressions for validation
- [ ] Date formatting in JavaScript
- [ ] Number formatting with toLocaleString()
