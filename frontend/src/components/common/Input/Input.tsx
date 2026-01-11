/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * INPUT COMPONENT - Reusable Form Input
 * ═══════════════════════════════════════════════════════════════════════════════
 *
 * INSTRUCTOR NOTES - See Lesson 320H.2: Props and Lesson 320H.5: Interactive Components
 *
 * Related Lessons:
 * - 320H.2: Props for component configuration
 * - 320H.5: Form handling and validation
 * - 307.7: Accessibility (ARIA labels, error states)
 *
 * CAPSTONE REQUIREMENT:
 * "Create reusable UI components (Button, Input, Card, Modal, Table)"
 *
 * This component demonstrates:
 * 1. Controlled input pattern
 * 2. Form validation integration
 * 3. Accessibility with aria-describedby
 * 4. TypeScript prop typing
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { forwardRef, useId, type InputHTMLAttributes } from 'react';
import styles from './Input.module.css';

/**
 * Input variants for different use cases
 */
type InputVariant = 'default' | 'filled' | 'outline';

/**
 * Input sizes
 */
type InputSize = 'sm' | 'md' | 'lg';

/**
 * Props for the Input component.
 *
 * INSTRUCTOR NOTE (Lesson 320H.2 - Props):
 * We extend InputHTMLAttributes to inherit all standard input props
 * (value, onChange, placeholder, disabled, etc.) while adding our custom props.
 */
interface InputProps extends Omit<InputHTMLAttributes<HTMLInputElement>, 'size'> {
  /** Label text displayed above the input */
  label?: string;
  /** Error message to display below the input */
  error?: string;
  /** Helper text displayed below the input (when no error) */
  helperText?: string;
  /** Visual variant of the input */
  variant?: InputVariant;
  /** Size of the input */
  size?: InputSize;
  /** Icon to display at the start of the input */
  startIcon?: React.ReactNode;
  /** Icon to display at the end of the input */
  endIcon?: React.ReactNode;
  /** Whether the input takes full width of container */
  fullWidth?: boolean;
}

/**
 * Input - Reusable form input component with validation support.
 *
 * INSTRUCTOR NOTE (Lesson 320H.5 - Interactive Components):
 * This is a controlled component - the parent manages the value state
 * and passes it down via props. The onChange handler updates the parent's state.
 *
 * @example
 * // Basic usage
 * <Input
 *   label="Email"
 *   type="email"
 *   value={email}
 *   onChange={(e) => setEmail(e.target.value)}
 *   error={errors.email}
 * />
 *
 * @example
 * // With icons
 * <Input
 *   label="Search"
 *   startIcon={<SearchIcon />}
 *   placeholder="Search rewards..."
 * />
 */
const Input = forwardRef<HTMLInputElement, InputProps>(
  (
    {
      label,
      error,
      helperText,
      variant = 'default',
      size = 'md',
      startIcon,
      endIcon,
      fullWidth = false,
      className,
      id,
      disabled,
      required,
      ...rest
    },
    ref
  ) => {
    // Generate unique IDs for accessibility (aria-describedby)
    const generatedId = useId();
    const inputId = id || generatedId;
    const errorId = `${inputId}-error`;
    const helperId = `${inputId}-helper`;

    // Determine which description ID to use for aria-describedby
    const describedBy = error ? errorId : helperText ? helperId : undefined;

    // Build class names
    const containerClasses = [
      styles.container,
      fullWidth && styles.fullWidth,
      className,
    ]
      .filter(Boolean)
      .join(' ');

    const inputClasses = [
      styles.input,
      styles[variant],
      styles[size],
      error && styles.error,
      startIcon && styles.hasStartIcon,
      endIcon && styles.hasEndIcon,
      disabled && styles.disabled,
    ]
      .filter(Boolean)
      .join(' ');

    return (
      <div className={containerClasses}>
        {/* Label */}
        {label && (
          <label htmlFor={inputId} className={styles.label}>
            {label}
            {required && <span className={styles.required} aria-hidden="true"> *</span>}
          </label>
        )}

        {/* Input wrapper for icons */}
        <div className={styles.inputWrapper}>
          {/* Start icon */}
          {startIcon && (
            <span className={styles.startIcon} aria-hidden="true">
              {startIcon}
            </span>
          )}

          {/* Input element */}
          <input
            ref={ref}
            id={inputId}
            className={inputClasses}
            disabled={disabled}
            required={required}
            aria-invalid={!!error}
            aria-describedby={describedBy}
            {...rest}
          />

          {/* End icon */}
          {endIcon && (
            <span className={styles.endIcon} aria-hidden="true">
              {endIcon}
            </span>
          )}
        </div>

        {/* Error message (Lesson 307.7 - Accessibility) */}
        {error && (
          <p id={errorId} className={styles.errorText} role="alert">
            {error}
          </p>
        )}

        {/* Helper text */}
        {!error && helperText && (
          <p id={helperId} className={styles.helperText}>
            {helperText}
          </p>
        )}
      </div>
    );
  }
);

Input.displayName = 'Input';

export default Input;
