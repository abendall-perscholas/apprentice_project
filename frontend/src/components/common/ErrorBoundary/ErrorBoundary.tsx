/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * ERROR BOUNDARY COMPONENT - React Error Handling
 * ═══════════════════════════════════════════════════════════════════════════════
 *
 * INSTRUCTOR NOTES - See Lesson 320H.7: useEffect and Error Handling
 *
 * Related Lessons:
 * - 320H.7: Error handling patterns in React
 * - 320H.4: Component lifecycle and class components
 *
 * Error Boundaries are React components that catch JavaScript errors anywhere
 * in their child component tree, log those errors, and display a fallback UI.
 *
 * Key Points:
 * 1. Error boundaries catch errors during rendering, in lifecycle methods,
 *    and in constructors of the whole tree below them.
 * 2. They do NOT catch errors in event handlers, async code, or SSR.
 * 3. As of React 19, Error Boundaries must be class components.
 * 4. Use getDerivedStateFromError() to update state after an error.
 * 5. Use componentDidCatch() to log error information.
 *
 * CAPSTONE CONNECTION:
 * Production applications should always have error boundaries to prevent
 * the entire app from crashing due to a single component error.
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { Component, type ErrorInfo, type ReactNode } from 'react';
import styles from './ErrorBoundary.module.css';

// ════════════════════════════════════════════════════════════════════════════════
// TYPES
// ════════════════════════════════════════════════════════════════════════════════

interface ErrorBoundaryProps {
  /** Child components to wrap */
  children: ReactNode;
  /** Optional custom fallback UI */
  fallback?: ReactNode;
  /** Optional callback when error is caught */
  onError?: (error: Error, errorInfo: ErrorInfo) => void;
}

interface ErrorBoundaryState {
  hasError: boolean;
  error: Error | null;
}

// ════════════════════════════════════════════════════════════════════════════════
// COMPONENT
// ════════════════════════════════════════════════════════════════════════════════

/**
 * ErrorBoundary - Catches and handles React rendering errors.
 *
 * INSTRUCTOR NOTE (Lesson 320H.7):
 * This is one of the few cases where we MUST use a class component.
 * The getDerivedStateFromError and componentDidCatch lifecycle methods
 * are not available as hooks.
 *
 * @example
 * // Wrap your app or specific components
 * <ErrorBoundary>
 *   <App />
 * </ErrorBoundary>
 *
 * @example
 * // With custom fallback
 * <ErrorBoundary fallback={<CustomErrorPage />}>
 *   <RiskyComponent />
 * </ErrorBoundary>
 */
class ErrorBoundary extends Component<ErrorBoundaryProps, ErrorBoundaryState> {
  constructor(props: ErrorBoundaryProps) {
    super(props);
    this.state = {
      hasError: false,
      error: null,
    };
  }

  /**
   * Update state when an error is thrown.
   *
   * INSTRUCTOR NOTE: This static method is called during the "render" phase,
   * so side-effects are not permitted. Use componentDidCatch for side-effects.
   */
  static getDerivedStateFromError(error: Error): ErrorBoundaryState {
    return {
      hasError: true,
      error,
    };
  }

  /**
   * Log error information.
   *
   * INSTRUCTOR NOTE: This method is called during the "commit" phase,
   * so side-effects are permitted here (logging, analytics, etc.).
   */
  componentDidCatch(error: Error, errorInfo: ErrorInfo): void {
    // Log to console in development
    console.error('ErrorBoundary caught an error:', error);
    console.error('Component stack:', errorInfo.componentStack);

    // Call optional error handler
    this.props.onError?.(error, errorInfo);

    // In production, you would send this to an error tracking service
    // Example: Sentry.captureException(error, { extra: errorInfo });
  }

  /**
   * Reset the error state to retry rendering.
   */
  handleReset = (): void => {
    this.setState({
      hasError: false,
      error: null,
    });
  };

  /**
   * Reload the page (hard reset).
   */
  handleReload = (): void => {
    window.location.reload();
  };

  render(): ReactNode {
    if (this.state.hasError) {
      // Use custom fallback if provided
      if (this.props.fallback) {
        return this.props.fallback;
      }

      // Default error UI
      return (
        <div className={styles.container} role="alert">
          <div className={styles.content}>
            <div className={styles.icon} aria-hidden="true">
              ⚠️
            </div>
            <h1 className={styles.title}>Something went wrong</h1>
            <p className={styles.message}>
              We're sorry, but something unexpected happened. Please try again.
            </p>
            
            {/* Show error details in development */}
            {process.env.NODE_ENV === 'development' && this.state.error && (
              <details className={styles.details}>
                <summary>Error Details</summary>
                <pre className={styles.errorText}>
                  {this.state.error.toString()}
                  {'\n\n'}
                  {this.state.error.stack}
                </pre>
              </details>
            )}

            <div className={styles.actions}>
              <button
                type="button"
                className={styles.primaryButton}
                onClick={this.handleReset}
              >
                Try Again
              </button>
              <button
                type="button"
                className={styles.secondaryButton}
                onClick={this.handleReload}
              >
                Reload Page
              </button>
            </div>
          </div>
        </div>
      );
    }

    return this.props.children;
  }
}

export default ErrorBoundary;
