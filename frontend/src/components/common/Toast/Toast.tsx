/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * TOAST COMPONENT - Notification Display
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Lesson 320H.10: React Hooks: useContext
 * 
 * Related Lessons:
 * - 320H.10: useContext (consuming ToastContext)
 * - 320H.7: useEffect for auto-dismiss timer
 * 
 * This component renders the toast notifications from ToastContext.
 * It should be placed once in the app, typically in the Layout.
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { useToast, type Toast as ToastType } from '@/context';
import { classNames } from '@/utils';
import styles from './Toast.module.css';

// ════════════════════════════════════════════════════════════════════════════════
// ICONS
// ════════════════════════════════════════════════════════════════════════════════

const icons = {
  success: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14" />
      <polyline points="22 4 12 14.01 9 11.01" />
    </svg>
  ),
  error: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <circle cx="12" cy="12" r="10" />
      <line x1="15" y1="9" x2="9" y2="15" />
      <line x1="9" y1="9" x2="15" y2="15" />
    </svg>
  ),
  warning: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z" />
      <line x1="12" y1="9" x2="12" y2="13" />
      <line x1="12" y1="17" x2="12.01" y2="17" />
    </svg>
  ),
  info: (
    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <circle cx="12" cy="12" r="10" />
      <line x1="12" y1="16" x2="12" y2="12" />
      <line x1="12" y1="8" x2="12.01" y2="8" />
    </svg>
  ),
};

// ════════════════════════════════════════════════════════════════════════════════
// SINGLE TOAST
// ════════════════════════════════════════════════════════════════════════════════

interface ToastItemProps {
  toast: ToastType;
  onDismiss: () => void;
}

function ToastItem({ toast, onDismiss }: ToastItemProps) {
  return (
    <div 
      className={classNames(styles.toast, styles[toast.type])}
      role="alert"
    >
      <span className={styles.icon}>
        {icons[toast.type]}
      </span>
      <p className={styles.message}>{toast.message}</p>
      <button
        type="button"
        className={styles.dismissButton}
        onClick={onDismiss}
        aria-label="Dismiss notification"
      >
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
          <path d="M6 18L18 6M6 6l12 12" />
        </svg>
      </button>
    </div>
  );
}

// ════════════════════════════════════════════════════════════════════════════════
// TOAST CONTAINER
// ════════════════════════════════════════════════════════════════════════════════

/**
 * ToastContainer - Renders all active toasts.
 * Place this component once in your app layout.
 */
export function ToastContainer() {
  const { toasts, removeToast } = useToast();
  
  if (toasts.length === 0) return null;
  
  return (
    <div className={styles.container} aria-live="polite">
      {toasts.map(toast => (
        <ToastItem
          key={toast.id}
          toast={toast}
          onDismiss={() => removeToast(toast.id)}
        />
      ))}
    </div>
  );
}

export default ToastContainer;
