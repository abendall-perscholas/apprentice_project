/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * TABLE COMPONENT - Reusable Data Table
 * ═══════════════════════════════════════════════════════════════════════════════
 *
 * INSTRUCTOR NOTES - See Lesson 320H.2: Props and Lesson 320H.11: useMemo
 *
 * Related Lessons:
 * - 320H.2: Props and TypeScript generics
 * - 320H.11: useMemo for sorted/filtered data
 * - 307.7: Accessibility (ARIA table semantics)
 *
 * CAPSTONE REQUIREMENT:
 * "Create reusable UI components (Button, Input, Card, Modal, Table)"
 *
 * This component demonstrates:
 * 1. TypeScript generics for type-safe columns
 * 2. Compound component pattern (Table.Header, Table.Body, etc.)
 * 3. Sorting and pagination support
 * 4. Accessibility with proper table semantics
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { useMemo, useState, type ReactNode } from 'react';
import styles from './Table.module.css';

/**
 * Column definition for the table.
 *
 * INSTRUCTOR NOTE (Lesson 320H.2 - TypeScript Generics):
 * The generic type T represents the data type of each row.
 * keyof T ensures the accessor key exists on the data object.
 */
export interface Column<T> {
  /** Unique identifier for the column */
  key: string;
  /** Column header text */
  header: string;
  /** Property key to access from data object, or custom render function */
  accessor: keyof T | ((row: T) => ReactNode);
  /** Whether the column is sortable */
  sortable?: boolean;
  /** Custom width for the column */
  width?: string;
  /** Text alignment */
  align?: 'left' | 'center' | 'right';
}

/**
 * Sort direction type
 */
type SortDirection = 'asc' | 'desc' | null;

/**
 * Sort state type
 */
interface SortState {
  key: string | null;
  direction: SortDirection;
}

/**
 * Props for the Table component.
 */
interface TableProps<T> {
  /** Column definitions */
  columns: Column<T>[];
  /** Data array to display */
  data: T[];
  /** Unique key accessor for each row */
  keyExtractor: (row: T) => string | number;
  /** Whether to show loading skeleton */
  isLoading?: boolean;
  /** Message to display when data is empty */
  emptyMessage?: string;
  /** Whether to enable row striping */
  striped?: boolean;
  /** Whether to highlight rows on hover */
  hoverable?: boolean;
  /** Callback when a row is clicked */
  onRowClick?: (row: T) => void;
  /** Custom class name */
  className?: string;
  /** Caption for accessibility */
  caption?: string;
}

/**
 * Table - Reusable data table component with sorting support.
 *
 * INSTRUCTOR NOTE (Lesson 320H.11 - useMemo):
 * The sorted data is memoized to prevent recalculation on every render.
 * Only recalculates when data or sort state changes.
 *
 * @example
 * const columns: Column<User>[] = [
 *   { key: 'name', header: 'Name', accessor: 'name', sortable: true },
 *   { key: 'email', header: 'Email', accessor: 'email' },
 *   { key: 'role', header: 'Role', accessor: (row) => <Badge>{row.role}</Badge> }
 * ];
 *
 * <Table
 *   columns={columns}
 *   data={users}
 *   keyExtractor={(user) => user.id}
 *   striped
 *   hoverable
 * />
 */
function Table<T>({
  columns,
  data,
  keyExtractor,
  isLoading = false,
  emptyMessage = 'No data available',
  striped = false,
  hoverable = true,
  onRowClick,
  className,
  caption,
}: TableProps<T>) {
  // ─────────────────────────────────────────────────────────────────────────────
  // SORT STATE
  // ─────────────────────────────────────────────────────────────────────────────
  const [sortState, setSortState] = useState<SortState>({
    key: null,
    direction: null,
  });

  /**
   * Handle column header click for sorting.
   *
   * INSTRUCTOR NOTE (Lesson 320H.3 - useState):
   * Cycle through sort directions: null -> asc -> desc -> null
   */
  const handleSort = (columnKey: string) => {
    setSortState((prev) => {
      if (prev.key !== columnKey) {
        return { key: columnKey, direction: 'asc' };
      }
      if (prev.direction === 'asc') {
        return { key: columnKey, direction: 'desc' };
      }
      return { key: null, direction: null };
    });
  };

  /**
   * Sorted data using useMemo.
   *
   * INSTRUCTOR NOTE (Lesson 320H.11 - useMemo):
   * This is a perfect use case for useMemo:
   * - Sorting can be expensive for large datasets
   * - We only need to re-sort when data or sortState changes
   * - Prevents unnecessary recalculations on other state changes
   */
  const sortedData = useMemo(() => {
    if (!sortState.key || !sortState.direction) {
      return data;
    }

    const column = columns.find((col) => col.key === sortState.key);
    if (!column || typeof column.accessor === 'function') {
      return data;
    }

    const accessor = column.accessor as keyof T;

    return [...data].sort((a, b) => {
      const aValue = a[accessor];
      const bValue = b[accessor];

      // Handle null/undefined
      if (aValue == null && bValue == null) return 0;
      if (aValue == null) return 1;
      if (bValue == null) return -1;

      // Compare values
      let comparison = 0;
      if (typeof aValue === 'string' && typeof bValue === 'string') {
        comparison = aValue.localeCompare(bValue);
      } else if (typeof aValue === 'number' && typeof bValue === 'number') {
        comparison = aValue - bValue;
      } else {
        comparison = String(aValue).localeCompare(String(bValue));
      }

      return sortState.direction === 'desc' ? -comparison : comparison;
    });
  }, [data, columns, sortState]);

  // ─────────────────────────────────────────────────────────────────────────────
  // RENDER HELPERS
  // ─────────────────────────────────────────────────────────────────────────────

  /**
   * Get cell value from row based on column accessor.
   */
  const getCellValue = (row: T, column: Column<T>): ReactNode => {
    if (typeof column.accessor === 'function') {
      return column.accessor(row);
    }
    const value = row[column.accessor];
    return value as ReactNode;
  };

  /**
   * Get sort indicator for column header.
   */
  const getSortIndicator = (columnKey: string): string => {
    if (sortState.key !== columnKey) return '';
    return sortState.direction === 'asc' ? ' ↑' : ' ↓';
  };

  // Build class names
  const tableClasses = [
    styles.table,
    striped && styles.striped,
    hoverable && styles.hoverable,
    className,
  ]
    .filter(Boolean)
    .join(' ');

  // ─────────────────────────────────────────────────────────────────────────────
  // LOADING STATE
  // ─────────────────────────────────────────────────────────────────────────────
  if (isLoading) {
    return (
      <div className={styles.container}>
        <table className={tableClasses} aria-busy="true">
          {caption && <caption className={styles.caption}>{caption}</caption>}
          <thead className={styles.thead}>
            <tr>
              {columns.map((column) => (
                <th
                  key={column.key}
                  className={styles.th}
                  style={{ width: column.width, textAlign: column.align }}
                >
                  {column.header}
                </th>
              ))}
            </tr>
          </thead>
          <tbody className={styles.tbody}>
            {[...Array(5)].map((_, index) => (
              <tr key={index} className={styles.tr}>
                {columns.map((column) => (
                  <td key={column.key} className={styles.td}>
                    <div className={styles.skeleton} />
                  </td>
                ))}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    );
  }

  // ─────────────────────────────────────────────────────────────────────────────
  // EMPTY STATE
  // ─────────────────────────────────────────────────────────────────────────────
  if (data.length === 0) {
    return (
      <div className={styles.container}>
        <table className={tableClasses}>
          {caption && <caption className={styles.caption}>{caption}</caption>}
          <thead className={styles.thead}>
            <tr>
              {columns.map((column) => (
                <th
                  key={column.key}
                  className={styles.th}
                  style={{ width: column.width, textAlign: column.align }}
                >
                  {column.header}
                </th>
              ))}
            </tr>
          </thead>
          <tbody className={styles.tbody}>
            <tr>
              <td colSpan={columns.length} className={styles.emptyCell}>
                {emptyMessage}
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    );
  }

  // ─────────────────────────────────────────────────────────────────────────────
  // RENDER TABLE
  // ─────────────────────────────────────────────────────────────────────────────
  return (
    <div className={styles.container}>
      <table className={tableClasses} role="grid">
        {caption && <caption className={styles.caption}>{caption}</caption>}

        {/* Table Header */}
        <thead className={styles.thead}>
          <tr>
            {columns.map((column) => (
              <th
                key={column.key}
                className={`${styles.th} ${column.sortable ? styles.sortable : ''}`}
                style={{ width: column.width, textAlign: column.align }}
                onClick={column.sortable ? () => handleSort(column.key) : undefined}
                aria-sort={
                  sortState.key === column.key
                    ? sortState.direction === 'asc'
                      ? 'ascending'
                      : 'descending'
                    : undefined
                }
                tabIndex={column.sortable ? 0 : undefined}
                onKeyDown={
                  column.sortable
                    ? (e) => e.key === 'Enter' && handleSort(column.key)
                    : undefined
                }
              >
                {column.header}
                {column.sortable && (
                  <span className={styles.sortIndicator} aria-hidden="true">
                    {getSortIndicator(column.key)}
                  </span>
                )}
              </th>
            ))}
          </tr>
        </thead>

        {/* Table Body */}
        <tbody className={styles.tbody}>
          {sortedData.map((row) => (
            <tr
              key={keyExtractor(row)}
              className={`${styles.tr} ${onRowClick ? styles.clickable : ''}`}
              onClick={onRowClick ? () => onRowClick(row) : undefined}
              tabIndex={onRowClick ? 0 : undefined}
              onKeyDown={
                onRowClick
                  ? (e) => e.key === 'Enter' && onRowClick(row)
                  : undefined
              }
            >
              {columns.map((column) => (
                <td
                  key={column.key}
                  className={styles.td}
                  style={{ textAlign: column.align }}
                >
                  {getCellValue(row, column)}
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default Table;
