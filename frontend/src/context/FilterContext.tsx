/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * FILTER CONTEXT - useReducer Example for Complex State
 * ═══════════════════════════════════════════════════════════════════════════════
 *
 * INSTRUCTOR NOTES - See Lesson 320H.3: useState and useReducer
 *
 * Related Lessons:
 * - 320H.3: useState vs useReducer
 * - 320H.10: useContext for global state
 * - 320H.11: useMemo for derived state
 *
 * CAPSTONE REQUIREMENT:
 * "Use useReducer for complex state logic"
 *
 * This context demonstrates:
 * 1. useReducer for complex state management
 * 2. Action types and reducer pattern
 * 3. When to use useReducer vs useState
 * 4. Combining useReducer with useContext
 *
 * When to use useReducer:
 * - Multiple sub-values in state (like filters)
 * - Next state depends on previous state
 * - Complex state transitions
 * - State logic needs to be testable
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import {
    createContext,
    useCallback,
    useContext,
    useMemo,
    useReducer,
    type ReactNode,
} from 'react';

// ─────────────────────────────────────────────────────────────────────────────
// TYPES
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Filter state shape.
 *
 * INSTRUCTOR NOTE: When you have multiple related values that change together,
 * useReducer is often cleaner than multiple useState calls.
 */
interface FilterState {
  searchQuery: string;
  category: string | null;
  sortBy: 'name' | 'pointCost' | 'createdAt';
  sortOrder: 'asc' | 'desc';
  minPoints: number | null;
  maxPoints: number | null;
  showOutOfStock: boolean;
}

/**
 * Action types for the reducer.
 *
 * INSTRUCTOR NOTE: Using a discriminated union for actions provides
 * type safety - TypeScript knows which payload each action has.
 */
type FilterAction =
  | { type: 'SET_SEARCH'; payload: string }
  | { type: 'SET_CATEGORY'; payload: string | null }
  | { type: 'SET_SORT'; payload: { sortBy: FilterState['sortBy']; sortOrder: FilterState['sortOrder'] } }
  | { type: 'SET_POINT_RANGE'; payload: { min: number | null; max: number | null } }
  | { type: 'TOGGLE_OUT_OF_STOCK' }
  | { type: 'RESET_FILTERS' };

/**
 * Context value type.
 */
interface FilterContextValue {
  state: FilterState;
  // Actions
  setSearch: (query: string) => void;
  setCategory: (category: string | null) => void;
  setSort: (sortBy: FilterState['sortBy'], sortOrder: FilterState['sortOrder']) => void;
  setPointRange: (min: number | null, max: number | null) => void;
  toggleOutOfStock: () => void;
  resetFilters: () => void;
  // Derived values
  hasActiveFilters: boolean;
  activeFilterCount: number;
}

// ─────────────────────────────────────────────────────────────────────────────
// INITIAL STATE
// ─────────────────────────────────────────────────────────────────────────────

const initialState: FilterState = {
  searchQuery: '',
  category: null,
  sortBy: 'name',
  sortOrder: 'asc',
  minPoints: null,
  maxPoints: null,
  showOutOfStock: true,
};

// ─────────────────────────────────────────────────────────────────────────────
// REDUCER
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Filter reducer function.
 *
 * INSTRUCTOR NOTE (Lesson 320H.3 - useReducer):
 * The reducer is a pure function that takes the current state and an action,
 * and returns the new state. It should not mutate the state directly.
 *
 * Benefits of using a reducer:
 * 1. All state transitions are in one place
 * 2. Easy to test (pure function)
 * 3. Clear action types make debugging easier
 * 4. Can be extracted and reused
 */
function filterReducer(state: FilterState, action: FilterAction): FilterState {
  switch (action.type) {
    case 'SET_SEARCH':
      return {
        ...state,
        searchQuery: action.payload,
      };

    case 'SET_CATEGORY':
      return {
        ...state,
        category: action.payload,
      };

    case 'SET_SORT':
      return {
        ...state,
        sortBy: action.payload.sortBy,
        sortOrder: action.payload.sortOrder,
      };

    case 'SET_POINT_RANGE':
      return {
        ...state,
        minPoints: action.payload.min,
        maxPoints: action.payload.max,
      };

    case 'TOGGLE_OUT_OF_STOCK':
      return {
        ...state,
        showOutOfStock: !state.showOutOfStock,
      };

    case 'RESET_FILTERS':
      return initialState;

    default:
      // TypeScript will error if we miss a case
      return state;
  }
}

// ─────────────────────────────────────────────────────────────────────────────
// CONTEXT
// ─────────────────────────────────────────────────────────────────────────────

const FilterContext = createContext<FilterContextValue | undefined>(undefined);

// ─────────────────────────────────────────────────────────────────────────────
// PROVIDER
// ─────────────────────────────────────────────────────────────────────────────

interface FilterProviderProps {
  children: ReactNode;
}

/**
 * Filter Provider component.
 *
 * INSTRUCTOR NOTE (Lesson 320H.10 - useContext):
 * Combines useReducer for state management with useContext for distribution.
 * This is a common pattern for global state in React applications.
 */
export function FilterProvider({ children }: FilterProviderProps) {
  const [state, dispatch] = useReducer(filterReducer, initialState);

  // ─────────────────────────────────────────────────────────────────────────
  // ACTION CREATORS
  // ─────────────────────────────────────────────────────────────────────────
  // Wrap dispatch in useCallback for stable references (Lesson 320H.11)

  const setSearch = useCallback((query: string) => {
    dispatch({ type: 'SET_SEARCH', payload: query });
  }, []);

  const setCategory = useCallback((category: string | null) => {
    dispatch({ type: 'SET_CATEGORY', payload: category });
  }, []);

  const setSort = useCallback(
    (sortBy: FilterState['sortBy'], sortOrder: FilterState['sortOrder']) => {
      dispatch({ type: 'SET_SORT', payload: { sortBy, sortOrder } });
    },
    []
  );

  const setPointRange = useCallback((min: number | null, max: number | null) => {
    dispatch({ type: 'SET_POINT_RANGE', payload: { min, max } });
  }, []);

  const toggleOutOfStock = useCallback(() => {
    dispatch({ type: 'TOGGLE_OUT_OF_STOCK' });
  }, []);

  const resetFilters = useCallback(() => {
    dispatch({ type: 'RESET_FILTERS' });
  }, []);

  // ─────────────────────────────────────────────────────────────────────────
  // DERIVED STATE (Lesson 320H.11 - useMemo)
  // ─────────────────────────────────────────────────────────────────────────

  const hasActiveFilters = useMemo(() => {
    return (
      state.searchQuery !== '' ||
      state.category !== null ||
      state.minPoints !== null ||
      state.maxPoints !== null ||
      !state.showOutOfStock
    );
  }, [state.searchQuery, state.category, state.minPoints, state.maxPoints, state.showOutOfStock]);

  const activeFilterCount = useMemo(() => {
    let count = 0;
    if (state.searchQuery) count++;
    if (state.category) count++;
    if (state.minPoints !== null || state.maxPoints !== null) count++;
    if (!state.showOutOfStock) count++;
    return count;
  }, [state.searchQuery, state.category, state.minPoints, state.maxPoints, state.showOutOfStock]);

  // ─────────────────────────────────────────────────────────────────────────
  // CONTEXT VALUE
  // ─────────────────────────────────────────────────────────────────────────

  const value = useMemo(
    () => ({
      state,
      setSearch,
      setCategory,
      setSort,
      setPointRange,
      toggleOutOfStock,
      resetFilters,
      hasActiveFilters,
      activeFilterCount,
    }),
    [
      state,
      setSearch,
      setCategory,
      setSort,
      setPointRange,
      toggleOutOfStock,
      resetFilters,
      hasActiveFilters,
      activeFilterCount,
    ]
  );

  return <FilterContext.Provider value={value}>{children}</FilterContext.Provider>;
}

// ─────────────────────────────────────────────────────────────────────────────
// CUSTOM HOOK
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Hook to access filter context.
 *
 * @example
 * function RewardFilters() {
 *   const { state, setSearch, setCategory, resetFilters, activeFilterCount } = useFilters();
 *
 *   return (
 *     <div>
 *       <input
 *         value={state.searchQuery}
 *         onChange={(e) => setSearch(e.target.value)}
 *       />
 *       {activeFilterCount > 0 && (
 *         <button onClick={resetFilters}>
 *           Clear {activeFilterCount} filters
 *         </button>
 *       )}
 *     </div>
 *   );
 * }
 */
export function useFilters(): FilterContextValue {
  const context = useContext(FilterContext);
  if (context === undefined) {
    throw new Error('useFilters must be used within a FilterProvider');
  }
  return context;
}

export default FilterContext;
