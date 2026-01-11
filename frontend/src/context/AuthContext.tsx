/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * AUTH CONTEXT - Global Authentication State
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Lesson 320H.10: React Hooks: useContext
 * 
 * React Context provides a way to pass data through the component tree
 * without having to pass props down manually at every level.
 * 
 * Related Lessons:
 * - 320H.10: useContext fundamentals (this pattern)
 * - 320H.7: useEffect for session restoration
 * - 320H.3: useState for local state management
 * 
 * Auth Context manages:
 * 1. Current user state (null when logged out)
 * 2. Authentication status (loading, authenticated, unauthenticated)
 * 3. Login/Logout/Register operations
 * 4. Session restoration on page refresh
 * 
 * Pattern: Provider + Custom Hook
 * - AuthProvider wraps the app to provide state
 * - useAuth() hook to consume state in any component
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { authService, getToken } from '@/services';
import type { LoginRequest, RegisterRequest, User } from '@/types';
import {
    createContext,
    useCallback,
    useContext,
    useEffect,
    useMemo,
    useState,
    type ReactNode
} from 'react';
import { useNavigate } from 'react-router-dom';

// ════════════════════════════════════════════════════════════════════════════════
// TYPES
// ════════════════════════════════════════════════════════════════════════════════

interface AuthState {
  user: User | null;
  isAuthenticated: boolean;
  isLoading: boolean;
}

interface AuthContextValue extends AuthState {
  login: (credentials: LoginRequest) => Promise<void>;
  register: (userData: RegisterRequest) => Promise<void>;
  logout: () => void;
  refreshUser: () => Promise<void>;
}

// ════════════════════════════════════════════════════════════════════════════════
// CONTEXT CREATION
// ════════════════════════════════════════════════════════════════════════════════

/**
 * Create the context with undefined default.
 * We use undefined to detect if useAuth is called outside provider.
 */
const AuthContext = createContext<AuthContextValue | undefined>(undefined);

// ════════════════════════════════════════════════════════════════════════════════
// PROVIDER COMPONENT
// ════════════════════════════════════════════════════════════════════════════════

interface AuthProviderProps {
  children: ReactNode;
}

/**
 * AuthProvider - Wraps the application to provide auth state.
 * 
 * INSTRUCTOR NOTE: The provider pattern isolates state logic
 * and makes it available to any descendant component.
 */
export function AuthProvider({ children }: AuthProviderProps) {
  const navigate = useNavigate();
  
  // State
  const [user, setUser] = useState<User | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  
  // Derived state
  const isAuthenticated = user !== null;
  
  /**
   * Attempt to restore session on mount.
   * If a token exists, validate it by fetching current user.
   */
  useEffect(() => {
    async function restoreSession() {
      const token = getToken();
      
      if (!token) {
        setIsLoading(false);
        return;
      }
      
      try {
        const userData = await authService.getCurrentUser();
        setUser(userData);
      } catch {
        // Token invalid or expired - clear it
        authService.logout();
      } finally {
        setIsLoading(false);
      }
    }
    
    restoreSession();
  }, []);
  
  /**
   * Login with email and password.
   */
  const login = useCallback(async (credentials: LoginRequest) => {
    setIsLoading(true);
    try {
      const response = await authService.login(credentials);
      setUser(response.user);
      navigate('/rewards');
    } finally {
      setIsLoading(false);
    }
  }, [navigate]);
  
  /**
   * Register a new account.
   */
  const register = useCallback(async (userData: RegisterRequest) => {
    setIsLoading(true);
    try {
      const response = await authService.register(userData);
      setUser(response.user);
      navigate('/rewards');
    } finally {
      setIsLoading(false);
    }
  }, [navigate]);
  
  /**
   * Log out the current user.
   */
  const logout = useCallback(() => {
    authService.logout();
    setUser(null);
    navigate('/login');
  }, [navigate]);
  
  /**
   * Refresh user data (e.g., after points change).
   */
  const refreshUser = useCallback(async () => {
    if (!isAuthenticated) return;
    
    try {
      const userData = await authService.getCurrentUser();
      setUser(userData);
    } catch {
      // If refresh fails, log out
      logout();
    }
  }, [isAuthenticated, logout]);
  
  /**
   * Memoize context value to prevent unnecessary re-renders.
   * 
   * INSTRUCTOR NOTE: useMemo ensures the value object is only
   * recreated when its dependencies change, preventing child
   * components from re-rendering unnecessarily.
   */
  const value = useMemo<AuthContextValue>(() => ({
    user,
    isAuthenticated,
    isLoading,
    login,
    register,
    logout,
    refreshUser,
  }), [user, isAuthenticated, isLoading, login, register, logout, refreshUser]);
  
  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
}

// ════════════════════════════════════════════════════════════════════════════════
// CUSTOM HOOK
// ════════════════════════════════════════════════════════════════════════════════

/**
 * useAuth - Hook to access auth state and operations.
 * 
 * INSTRUCTOR NOTE: Custom hooks that wrap useContext provide
 * better error messages and TypeScript inference.
 * 
 * @example
 * function MyComponent() {
 *   const { user, isAuthenticated, logout } = useAuth();
 *   
 *   if (!isAuthenticated) {
 *     return <Navigate to="/login" />;
 *   }
 *   
 *   return <p>Welcome, {user.firstName}!</p>;
 * }
 */
export function useAuth(): AuthContextValue {
  const context = useContext(AuthContext);
  
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  
  return context;
}

export default AuthContext;
