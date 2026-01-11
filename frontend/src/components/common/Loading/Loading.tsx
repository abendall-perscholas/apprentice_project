/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * LOADING COMPONENT - Spinners and Skeletons
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Module 320: React (Loading States)
 * 
 * Loading indicators provide feedback during async operations.
 * Two types:
 * 1. Spinner - for buttons and small areas
 * 2. Skeleton - for content placeholders
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { classNames } from '@/utils';
import styles from './Loading.module.css';

// ════════════════════════════════════════════════════════════════════════════════
// SPINNER
// ════════════════════════════════════════════════════════════════════════════════

export type SpinnerSize = 'sm' | 'md' | 'lg';

export interface SpinnerProps {
  /** Size of the spinner */
  size?: SpinnerSize;
  /** Custom color (uses CSS currentColor by default) */
  color?: string;
  /** Accessible label */
  label?: string;
  /** Additional class name */
  className?: string;
}

/**
 * Spinner - Animated loading indicator
 */
export function Spinner({ 
  size = 'md', 
  color,
  label = 'Loading...',
  className 
}: SpinnerProps) {
  return (
    <div 
      className={classNames(styles.spinner, styles[`spinner-${size}`], className)}
      style={color ? { color } : undefined}
      role="status"
      aria-label={label}
    >
      <svg viewBox="0 0 24 24" fill="none">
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
      <span className="sr-only">{label}</span>
    </div>
  );
}

// ════════════════════════════════════════════════════════════════════════════════
// SKELETON
// ════════════════════════════════════════════════════════════════════════════════

export interface SkeletonProps {
  /** Width (px, %, or CSS value) */
  width?: string | number;
  /** Height (px, %, or CSS value) */
  height?: string | number;
  /** Border radius */
  rounded?: boolean | 'sm' | 'md' | 'lg' | 'full';
  /** Additional class name */
  className?: string;
}

/**
 * Skeleton - Content placeholder with shimmer animation
 */
export function Skeleton({ 
  width = '100%', 
  height = '1em',
  rounded = 'md',
  className 
}: SkeletonProps) {
  const borderRadius = typeof rounded === 'boolean' 
    ? (rounded ? 'var(--border-radius-md)' : '0')
    : `var(--border-radius-${rounded})`;
  
  return (
    <div
      className={classNames(styles.skeleton, className)}
      style={{
        width: typeof width === 'number' ? `${width}px` : width,
        height: typeof height === 'number' ? `${height}px` : height,
        borderRadius,
      }}
      aria-hidden="true"
    />
  );
}

// ════════════════════════════════════════════════════════════════════════════════
// LOADING OVERLAY
// ════════════════════════════════════════════════════════════════════════════════

export interface LoadingOverlayProps {
  /** Whether to show the overlay */
  isLoading: boolean;
  /** Label for screen readers */
  label?: string;
}

/**
 * LoadingOverlay - Full-screen loading state
 */
export function LoadingOverlay({ 
  isLoading, 
  label = 'Loading content...' 
}: LoadingOverlayProps) {
  if (!isLoading) return null;
  
  return (
    <div className={styles.overlay}>
      <Spinner size="lg" label={label} />
      <p className={styles.overlayText}>{label}</p>
    </div>
  );
}

// ════════════════════════════════════════════════════════════════════════════════
// PAGE LOADING
// ════════════════════════════════════════════════════════════════════════════════

export interface PageLoadingProps {
  /** Optional loading text to display */
  text?: string;
}

/**
 * PageLoading - Centered spinner for page-level loading
 */
export function PageLoading({ text }: PageLoadingProps) {
  return (
    <div className={styles.pageLoading}>
      <Spinner size="lg" label={text} />
      {text && <p className={styles.pageLoadingText}>{text}</p>}
    </div>
  );
}

export default { Spinner, Skeleton, LoadingOverlay, PageLoading };
