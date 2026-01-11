/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * UTILITY FUNCTIONS - Validators
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Module 316.4: Form Validation
 * 
 * Pure validation functions that return null if valid, or error message string.
 * Used for client-side form validation before submission.
 * 
 * Note: Always validate on the server too - client validation is for UX only!
 * ═══════════════════════════════════════════════════════════════════════════════
 */

/**
 * Validation result - null if valid, or error message string.
 */
export type ValidationResult = string | null;

/**
 * Check if a value is not empty (after trimming whitespace).
 */
export function validateRequired(value: string, fieldName: string = 'This field'): ValidationResult {
  if (!value || value.trim().length === 0) {
    return `${fieldName} is required`;
  }
  return null;
}

/**
 * Check if a string meets minimum length requirement.
 */
export function validateMinLength(
  value: string,
  minLength: number,
  fieldName: string = 'This field'
): ValidationResult {
  if (value.length < minLength) {
    return `${fieldName} must be at least ${minLength} characters`;
  }
  return null;
}

/**
 * Check if a string does not exceed maximum length.
 */
export function validateMaxLength(
  value: string,
  maxLength: number,
  fieldName: string = 'This field'
): ValidationResult {
  if (value.length > maxLength) {
    return `${fieldName} must be no more than ${maxLength} characters`;
  }
  return null;
}

/**
 * Validate email format using regex.
 * 
 * INSTRUCTOR NOTE: This regex covers most common email formats.
 * For production, consider using a library or server-side validation.
 */
export function validateEmail(email: string): ValidationResult {
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  
  const required = validateRequired(email, 'Email');
  if (required) return required;
  
  if (!emailRegex.test(email)) {
    return 'Please enter a valid email address';
  }
  return null;
}

/**
 * Validate password strength.
 * Requirements: min 8 chars, at least 1 uppercase, 1 lowercase, 1 number.
 */
export function validatePassword(password: string): ValidationResult {
  const required = validateRequired(password, 'Password');
  if (required) return required;
  
  if (password.length < 8) {
    return 'Password must be at least 8 characters';
  }
  
  if (!/[A-Z]/.test(password)) {
    return 'Password must contain at least one uppercase letter';
  }
  
  if (!/[a-z]/.test(password)) {
    return 'Password must contain at least one lowercase letter';
  }
  
  if (!/[0-9]/.test(password)) {
    return 'Password must contain at least one number';
  }
  
  return null;
}

/**
 * Validate that two passwords match.
 */
export function validatePasswordMatch(password: string, confirmPassword: string): ValidationResult {
  if (password !== confirmPassword) {
    return 'Passwords do not match';
  }
  return null;
}

/**
 * Validate a positive integer (for quantities, etc.).
 */
export function validatePositiveInteger(
  value: number,
  fieldName: string = 'This field'
): ValidationResult {
  if (!Number.isInteger(value) || value < 1) {
    return `${fieldName} must be a positive whole number`;
  }
  return null;
}

/**
 * Validate quantity does not exceed available stock.
 */
export function validateQuantityInStock(
  quantity: number,
  availableStock: number
): ValidationResult {
  const positiveCheck = validatePositiveInteger(quantity, 'Quantity');
  if (positiveCheck) return positiveCheck;
  
  if (quantity > availableStock) {
    return `Only ${availableStock} items available in stock`;
  }
  return null;
}
