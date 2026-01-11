/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * UTILITY FUNCTIONS - Helpers
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Module 308A.1: Call Stack and Event Loop
 * 
 * General-purpose helper functions used throughout the application.
 * Includes debouncing, class name merging, and other utilities.
 * ═══════════════════════════════════════════════════════════════════════════════
 */

/**
 * Debounce a function to limit how often it can be called.
 * 
 * INSTRUCTOR NOTE: Debouncing is essential for performance when handling
 * rapid events like typing in a search box. Instead of calling the API
 * on every keystroke, we wait until the user pauses.
 * 
 * @example
 * const debouncedSearch = debounce((query) => api.search(query), 300);
 * input.addEventListener('input', (e) => debouncedSearch(e.target.value));
 */
export function debounce<T extends (...args: Parameters<T>) => void>(
  fn: T,
  delay: number
): (...args: Parameters<T>) => void {
  let timeoutId: ReturnType<typeof setTimeout>;
  
  return function (this: unknown, ...args: Parameters<T>) {
    clearTimeout(timeoutId);
    timeoutId = setTimeout(() => fn.apply(this, args), delay);
  };
}

/**
 * Throttle a function to run at most once per interval.
 * Unlike debounce, throttle guarantees the function runs periodically.
 * 
 * @example
 * const throttledScroll = throttle(() => updatePosition(), 100);
 * window.addEventListener('scroll', throttledScroll);
 */
export function throttle<T extends (...args: Parameters<T>) => void>(
  fn: T,
  interval: number
): (...args: Parameters<T>) => void {
  let lastTime = 0;
  
  return function (this: unknown, ...args: Parameters<T>) {
    const now = Date.now();
    if (now - lastTime >= interval) {
      lastTime = now;
      fn.apply(this, args);
    }
  };
}

/**
 * Merge CSS class names, filtering out falsy values.
 * 
 * INSTRUCTOR NOTE: This is a simplified version of the popular 'classnames' library.
 * Useful for conditionally applying CSS classes.
 * 
 * @example
 * classNames('btn', isPrimary && 'btn-primary', isDisabled && 'disabled')
 * // If isPrimary=true, isDisabled=false: "btn btn-primary"
 */
export function classNames(...classes: (string | boolean | undefined | null)[]): string {
  return classes.filter(Boolean).join(' ');
}

/**
 * Sleep for a specified number of milliseconds.
 * Useful for testing loading states or artificial delays.
 * 
 * @example
 * await sleep(1000); // Wait 1 second
 */
export function sleep(ms: number): Promise<void> {
  return new Promise(resolve => setTimeout(resolve, ms));
}

/**
 * Generate a unique ID for client-side use (not for database IDs).
 * Uses crypto API for better randomness.
 */
export function generateId(): string {
  return crypto.randomUUID();
}

/**
 * Safely parse JSON with a fallback value.
 * 
 * @example
 * const data = safeJsonParse(localStorage.getItem('cart'), []);
 */
export function safeJsonParse<T>(json: string | null, fallback: T): T {
  if (!json) return fallback;
  try {
    return JSON.parse(json) as T;
  } catch {
    return fallback;
  }
}

/**
 * Get a query parameter from the current URL.
 */
export function getQueryParam(name: string): string | null {
  const params = new URLSearchParams(window.location.search);
  return params.get(name);
}

/**
 * Check if we're running in development mode.
 */
export function isDevelopment(): boolean {
  return import.meta.env.DEV;
}

/**
 * Check if we're running in production mode.
 */
export function isProduction(): boolean {
  return import.meta.env.PROD;
}

/**
 * Storage wrapper with JSON serialization.
 * Provides type-safe localStorage operations.
 */
export const storage = {
  get<T>(key: string, fallback: T): T {
    const item = localStorage.getItem(key);
    return safeJsonParse(item, fallback);
  },
  
  set<T>(key: string, value: T): void {
    localStorage.setItem(key, JSON.stringify(value));
  },
  
  remove(key: string): void {
    localStorage.removeItem(key);
  },
  
  clear(): void {
    localStorage.clear();
  },
};
