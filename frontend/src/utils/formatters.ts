/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * UTILITY FUNCTIONS - Formatters
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Module 308.5: Functions
 * 
 * Pure functions for formatting data for display.
 * These functions have no side effects and always return the same output
 * for the same input (referential transparency).
 * ═══════════════════════════════════════════════════════════════════════════════
 */

/**
 * Format points with thousands separator.
 * @example formatPoints(1500) → "1,500 pts"
 */
export function formatPoints(points: number): string {
  return `${points.toLocaleString()} pts`;
}

/**
 * Format points as currency-like display (without "pts" suffix).
 * @example formatPointsShort(1500) → "1,500"
 */
export function formatPointsShort(points: number): string {
  return points.toLocaleString();
}

/**
 * Format ISO date string to human-readable date.
 * @example formatDate("2024-01-15T10:30:00Z") → "Jan 15, 2024"
 */
export function formatDate(isoString: string): string {
  const date = new Date(isoString);
  return date.toLocaleDateString('en-US', {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
  });
}

/**
 * Format ISO date string to human-readable date and time.
 * @example formatDateTime("2024-01-15T10:30:00Z") → "Jan 15, 2024 at 10:30 AM"
 */
export function formatDateTime(isoString: string): string {
  const date = new Date(isoString);
  return date.toLocaleDateString('en-US', {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
    hour: 'numeric',
    minute: '2-digit',
    hour12: true,
  });
}

/**
 * Format relative time (e.g., "2 hours ago", "3 days ago").
 * @example formatRelativeTime("2024-01-15T10:30:00Z") → "2 days ago"
 */
export function formatRelativeTime(isoString: string): string {
  const date = new Date(isoString);
  const now = new Date();
  const diffMs = now.getTime() - date.getTime();
  const diffSeconds = Math.floor(diffMs / 1000);
  const diffMinutes = Math.floor(diffSeconds / 60);
  const diffHours = Math.floor(diffMinutes / 60);
  const diffDays = Math.floor(diffHours / 24);

  if (diffSeconds < 60) {
    return 'just now';
  } else if (diffMinutes < 60) {
    return `${diffMinutes} minute${diffMinutes !== 1 ? 's' : ''} ago`;
  } else if (diffHours < 24) {
    return `${diffHours} hour${diffHours !== 1 ? 's' : ''} ago`;
  } else if (diffDays < 7) {
    return `${diffDays} day${diffDays !== 1 ? 's' : ''} ago`;
  } else {
    return formatDate(isoString);
  }
}

/**
 * Capitalize first letter of each word.
 * @example capitalize("john doe") → "John Doe"
 */
export function capitalize(str: string): string {
  return str
    .toLowerCase()
    .split(' ')
    .map(word => word.charAt(0).toUpperCase() + word.slice(1))
    .join(' ');
}

/**
 * Truncate string with ellipsis if too long.
 * @example truncate("This is a long string", 10) → "This is a..."
 */
export function truncate(str: string, maxLength: number): string {
  if (str.length <= maxLength) return str;
  return str.slice(0, maxLength).trim() + '...';
}

/**
 * Get user's initials from name.
 * @example getInitials("John", "Doe") → "JD"
 */
export function getInitials(firstName: string, lastName: string): string {
  return `${firstName.charAt(0)}${lastName.charAt(0)}`.toUpperCase();
}
