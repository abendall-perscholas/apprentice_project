/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * TOAST CONTEXT - Global Notification System
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Lesson 320H.10: React Hooks: useContext
 * 
 * Related Lessons:
 * - 320H.10: useContext for global state
 * - 320H.3: useState for toast queue
 * - 320H.7: useEffect for auto-dismiss timer
 * - 317.1: TypeScript union types
 * 
 * Toast notifications provide non-blocking feedback to users.
 * This context manages a queue of toasts that display temporarily.
 * 
 * Toast Types:
 * - success: Green - positive actions completed
 * - error: Red - something went wrong
 * - warning: Yellow - caution or validation issues
 * - info: Blue - neutral information
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { generateId } from '@/utils';
import {
    createContext,
    useCallback,
    useContext,
    useEffect,
    useMemo,
    useRef,
    useState,
    type ReactNode
} from 'react';

// ════════════════════════════════════════════════════════════════════════════════
// TYPES
// ════════════════════════════════════════════════════════════════════════════════

export type ToastType = 'success' | 'error' | 'warning' | 'info';

export interface Toast {
  id: string;
  message: string;
  type: ToastType;
  duration: number;
}

interface ToastContextValue {
  toasts: Toast[];
  showToast: (message: string, type?: ToastType, duration?: number) => void;
  removeToast: (id: string) => void;
  clearToasts: () => void;
}

// ════════════════════════════════════════════════════════════════════════════════
// CONSTANTS
// ════════════════════════════════════════════════════════════════════════════════

const DEFAULT_DURATION = 5000; // 5 seconds
const MAX_TOASTS = 5; // Maximum visible toasts

// ════════════════════════════════════════════════════════════════════════════════
// CONTEXT CREATION
// ════════════════════════════════════════════════════════════════════════════════

const ToastContext = createContext<ToastContextValue | undefined>(undefined);

// ════════════════════════════════════════════════════════════════════════════════
// PROVIDER COMPONENT
// ════════════════════════════════════════════════════════════════════════════════

interface ToastProviderProps {
  children: ReactNode;
}

export function ToastProvider({ children }: ToastProviderProps) {
  const [toasts, setToasts] = useState<Toast[]>([]);
  
  /**
   * Track timeout IDs for cleanup.
   * 
   * INSTRUCTOR NOTE (Lesson 320H.7 - useEffect cleanup):
   * We must track timeout IDs so we can clear them when:
   * - The toast is manually dismissed
   * - The component unmounts
   * This prevents memory leaks and React state update warnings.
   */
  const timeoutRefs = useRef<Map<string, NodeJS.Timeout>>(new Map());
  
  /**
   * Cleanup all timeouts on unmount.
   */
  useEffect(() => {
    return () => {
      timeoutRefs.current.forEach((timeoutId) => clearTimeout(timeoutId));
      timeoutRefs.current.clear();
    };
  }, []);
  
  /**
   * Remove a toast by ID.
   */
  const removeToast = useCallback((id: string) => {
    // Clear the timeout for this toast if it exists
    const timeoutId = timeoutRefs.current.get(id);
    if (timeoutId) {
      clearTimeout(timeoutId);
      timeoutRefs.current.delete(id);
    }
    setToasts(current => current.filter(toast => toast.id !== id));
  }, []);
  
  /**
   * Show a new toast notification.
   */
  const showToast = useCallback((
    message: string, 
    type: ToastType = 'info',
    duration: number = DEFAULT_DURATION
  ) => {
    const id = generateId();
    
    const newToast: Toast = {
      id,
      message,
      type,
      duration,
    };
    
    setToasts(current => {
      // Limit max toasts - remove oldest if at limit
      const updated = [...current, newToast];
      if (updated.length > MAX_TOASTS) {
        // Clean up timeouts for removed toasts
        const removedToasts = updated.slice(0, updated.length - MAX_TOASTS);
        removedToasts.forEach(toast => {
          const timeoutId = timeoutRefs.current.get(toast.id);
          if (timeoutId) {
            clearTimeout(timeoutId);
            timeoutRefs.current.delete(toast.id);
          }
        });
        return updated.slice(-MAX_TOASTS);
      }
      return updated;
    });
    
    // Auto-remove after duration (with proper cleanup tracking)
    if (duration > 0) {
      const timeoutId = setTimeout(() => {
        timeoutRefs.current.delete(id);
        removeToast(id);
      }, duration);
      timeoutRefs.current.set(id, timeoutId);
    }
  }, [removeToast]);
  
  /**
   * Clear all toasts.
   */
  const clearToasts = useCallback(() => {
    // Clear all pending timeouts
    timeoutRefs.current.forEach((timeoutId) => clearTimeout(timeoutId));
    timeoutRefs.current.clear();
    setToasts([]);
  }, []);
  
  // Memoize context value
  const value = useMemo<ToastContextValue>(() => ({
    toasts,
    showToast,
    removeToast,
    clearToasts,
  }), [toasts, showToast, removeToast, clearToasts]);
  
  return (
    <ToastContext.Provider value={value}>
      {children}
    </ToastContext.Provider>
  );
}

// ════════════════════════════════════════════════════════════════════════════════
// CUSTOM HOOK
// ════════════════════════════════════════════════════════════════════════════════

/**
 * useToast - Hook to show toast notifications.
 * 
 * @example
 * function SaveButton() {
 *   const { showToast } = useToast();
 *   
 *   const handleSave = async () => {
 *     try {
 *       await api.save();
 *       showToast('Saved successfully!', 'success');
 *     } catch (error) {
 *       showToast('Failed to save', 'error');
 *     }
 *   };
 *   
 *   return <button onClick={handleSave}>Save</button>;
 * }
 */
export function useToast(): ToastContextValue {
  const context = useContext(ToastContext);
  
  if (context === undefined) {
    throw new Error('useToast must be used within a ToastProvider');
  }
  
  return context;
}

export default ToastContext;
