/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * BUTTON COMPONENT - Reusable Button with Variants
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Lesson 320H.2: React State and Props
 * 
 * Related Lessons:
 * - 320H.2: Props interface design and typing
 * - 320H.6: useRef for forwardRef pattern
 * - 317.1: TypeScript interfaces and union types
 * 
 * This component demonstrates:
 * 1. TypeScript interface for props with union types (317.1)
 * 2. Composition pattern with children prop (320H.2)
 * 3. CSS modules for scoped styling (307.3)
 * 4. Forward ref for DOM access (320H.6)
 * 5. Polymorphic component pattern (button or link)
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { classNames } from '@/utils';
import { forwardRef, type ButtonHTMLAttributes, type ReactNode } from 'react';
import styles from './Button.module.css';

// ════════════════════════════════════════════════════════════════════════════════
// TYPES
// ════════════════════════════════════════════════════════════════════════════════

export type ButtonVariant = 'primary' | 'secondary' | 'danger' | 'ghost' | 'outline';
export type ButtonSize = 'sm' | 'md' | 'lg';

export interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  /** Visual style variant */
  variant?: ButtonVariant;
  /** Size of the button */
  size?: ButtonSize;
  /** Full width button */
  fullWidth?: boolean;
  /** Show loading spinner */
  isLoading?: boolean;
  /** Icon to show before text */
  leftIcon?: ReactNode;
  /** Icon to show after text */
  rightIcon?: ReactNode;
  /** Button content */
  children: ReactNode;
}

// ════════════════════════════════════════════════════════════════════════════════
// COMPONENT
// ════════════════════════════════════════════════════════════════════════════════

/**
 * Button - A versatile button component with multiple variants and states.
 * 
 * @example
 * // Primary button
 * <Button variant="primary" onClick={handleClick}>Save</Button>
 * 
 * // Loading state
 * <Button isLoading disabled>Saving...</Button>
 * 
 * // With icon
 * <Button leftIcon={<PlusIcon />}>Add Item</Button>
 */
const Button = forwardRef<HTMLButtonElement, ButtonProps>(
  function Button(
    {
      variant = 'primary',
      size = 'md',
      fullWidth = false,
      isLoading = false,
      leftIcon,
      rightIcon,
      disabled,
      className,
      children,
      ...props
    },
    ref
  ) {
    const buttonClasses = classNames(
      styles.button,
      styles[variant],
      styles[size],
      fullWidth && styles.fullWidth,
      isLoading && styles.loading,
      className
    );

    return (
      <button
        ref={ref}
        className={buttonClasses}
        disabled={disabled || isLoading}
        {...props}
      >
        {isLoading && (
          <span className={styles.spinner} aria-hidden="true">
            <svg viewBox="0 0 24 24" fill="none" className={styles.spinnerIcon}>
              <circle
                cx="12"
                cy="12"
                r="10"
                stroke="currentColor"
                strokeWidth="3"
                strokeLinecap="round"
                strokeDasharray="32"
                strokeDashoffset="12"
              />
            </svg>
          </span>
        )}
        {!isLoading && leftIcon && (
          <span className={styles.leftIcon}>{leftIcon}</span>
        )}
        <span className={styles.content}>{children}</span>
        {!isLoading && rightIcon && (
          <span className={styles.rightIcon}>{rightIcon}</span>
        )}
      </button>
    );
  }
);

export default Button;
