/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * CART CONTEXT - Shopping Cart State Management
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Lesson 320H.10: React Hooks: useContext
 * 
 * Related Lessons:
 * - 320H.10: useContext for global state sharing
 * - 320H.3: useState for cart items state
 * - 320H.7: useEffect for localStorage persistence
 * 
 * Cart Context manages the shopping cart state:
 * - Items in cart with quantities
 * - Add/remove/update operations
 * - Total calculations
 * - Checkout process
 * 
 * The cart is stored in localStorage for persistence across sessions.
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { orderService } from '@/services';
import type { CartItem, CreateOrderRequest, Order, Reward } from '@/types';
import { storage } from '@/utils';
import {
    createContext,
    useCallback,
    useContext,
    useEffect,
    useMemo,
    useState,
    type ReactNode
} from 'react';
import { useAuth } from './AuthContext';
import { useToast } from './ToastContext';

// ════════════════════════════════════════════════════════════════════════════════
// CONSTANTS
// ════════════════════════════════════════════════════════════════════════════════

const CART_STORAGE_KEY = 'engagement_cart';

// ════════════════════════════════════════════════════════════════════════════════
// TYPES
// ════════════════════════════════════════════════════════════════════════════════

interface CartContextValue {
  items: CartItem[];
  totalPoints: number;
  itemCount: number;
  isCheckingOut: boolean;
  
  addToCart: (reward: Reward, quantity?: number) => void;
  removeFromCart: (rewardId: number) => void;
  updateQuantity: (rewardId: number, quantity: number) => void;
  clearCart: () => void;
  checkout: () => Promise<Order>;
  
  // Helper to check if a reward is in the cart
  getCartItem: (rewardId: number) => CartItem | undefined;
  isInCart: (rewardId: number) => boolean;
}

// ════════════════════════════════════════════════════════════════════════════════
// CONTEXT CREATION
// ════════════════════════════════════════════════════════════════════════════════

const CartContext = createContext<CartContextValue | undefined>(undefined);

// ════════════════════════════════════════════════════════════════════════════════
// PROVIDER COMPONENT
// ════════════════════════════════════════════════════════════════════════════════

interface CartProviderProps {
  children: ReactNode;
}

export function CartProvider({ children }: CartProviderProps) {
  const { user, refreshUser } = useAuth();
  const { showToast } = useToast();
  
  // State
  const [items, setItems] = useState<CartItem[]>(() => 
    storage.get<CartItem[]>(CART_STORAGE_KEY, [])
  );
  const [isCheckingOut, setIsCheckingOut] = useState(false);
  
  // Computed values
  const totalPoints = useMemo(() => 
    items.reduce((sum, item) => sum + (item.reward.pointCost * item.quantity), 0),
    [items]
  );
  
  const itemCount = useMemo(() =>
    items.reduce((count, item) => count + item.quantity, 0),
    [items]
  );
  
  /**
   * Persist cart to localStorage whenever it changes.
   */
  useEffect(() => {
    storage.set(CART_STORAGE_KEY, items);
  }, [items]);
  
  /**
   * Clear cart when user logs out.
   */
  useEffect(() => {
    if (!user) {
      // Optionally clear cart on logout
      // setItems([]);
    }
  }, [user]);
  
  /**
   * Add a reward to the cart.
   * If already in cart, increase quantity.
   */
  const addToCart = useCallback((reward: Reward, quantity: number = 1) => {
    setItems(currentItems => {
      const existingIndex = currentItems.findIndex(
        item => item.reward.id === reward.id
      );
      
      if (existingIndex >= 0) {
        // Update existing item
        const updated = [...currentItems];
        const newQuantity = updated[existingIndex].quantity + quantity;
        
        // Check stock limit
        if (newQuantity > reward.quantity) {
          showToast(`Only ${reward.quantity} available in stock`, 'warning');
          return currentItems;
        }
        
        updated[existingIndex] = {
          ...updated[existingIndex],
          quantity: newQuantity,
        };
        return updated;
      }
      
      // Add new item
      if (quantity > reward.quantity) {
        showToast(`Only ${reward.quantity} available in stock`, 'warning');
        return currentItems;
      }
      
      return [...currentItems, { reward, quantity }];
    });
    
    showToast(`${reward.name} added to cart`, 'success');
  }, [showToast]);
  
  /**
   * Remove a reward from the cart.
   */
  const removeFromCart = useCallback((rewardId: number) => {
    setItems(currentItems => 
      currentItems.filter(item => item.reward.id !== rewardId)
    );
    showToast('Item removed from cart', 'info');
  }, [showToast]);
  
  /**
   * Update quantity of an item in cart.
   */
  const updateQuantity = useCallback((rewardId: number, quantity: number) => {
    if (quantity < 1) {
      removeFromCart(rewardId);
      return;
    }
    
    setItems(currentItems => {
      return currentItems.map(item => {
        if (item.reward.id !== rewardId) return item;
        
        // Check stock limit
        if (quantity > item.reward.quantity) {
          showToast(`Only ${item.reward.quantity} available in stock`, 'warning');
          return item;
        }
        
        return { ...item, quantity };
      });
    });
  }, [removeFromCart, showToast]);
  
  /**
   * Clear all items from cart.
   */
  const clearCart = useCallback(() => {
    setItems([]);
  }, []);
  
  /**
   * Checkout - submit order to backend.
   */
  const checkout = useCallback(async (): Promise<Order> => {
    if (items.length === 0) {
      throw new Error('Cart is empty');
    }
    
    if (!user) {
      throw new Error('Must be logged in to checkout');
    }
    
    if (totalPoints > user.pointsBalance) {
      throw new Error('Insufficient points balance');
    }
    
    setIsCheckingOut(true);
    
    try {
      const request: CreateOrderRequest = {
        items: items.map(item => ({
          rewardId: item.reward.id,
          quantity: item.quantity,
        })),
      };
      
      const order = await orderService.createOrder(request);
      
      // Clear cart after successful order
      clearCart();
      
      // Refresh user to get updated points balance
      await refreshUser();
      
      showToast('Order placed successfully!', 'success');
      
      return order;
    } finally {
      setIsCheckingOut(false);
    }
  }, [items, user, totalPoints, clearCart, refreshUser, showToast]);
  
  /**
   * Get a specific cart item by reward ID.
   */
  const getCartItem = useCallback((rewardId: number): CartItem | undefined => {
    return items.find(item => item.reward.id === rewardId);
  }, [items]);
  
  /**
   * Check if a reward is in the cart.
   */
  const isInCart = useCallback((rewardId: number): boolean => {
    return items.some(item => item.reward.id === rewardId);
  }, [items]);
  
  // Memoize context value
  const value = useMemo<CartContextValue>(() => ({
    items,
    totalPoints,
    itemCount,
    isCheckingOut,
    addToCart,
    removeFromCart,
    updateQuantity,
    clearCart,
    checkout,
    getCartItem,
    isInCart,
  }), [
    items, 
    totalPoints, 
    itemCount, 
    isCheckingOut,
    addToCart, 
    removeFromCart, 
    updateQuantity, 
    clearCart, 
    checkout,
    getCartItem,
    isInCart,
  ]);
  
  return (
    <CartContext.Provider value={value}>
      {children}
    </CartContext.Provider>
  );
}

// ════════════════════════════════════════════════════════════════════════════════
// CUSTOM HOOK
// ════════════════════════════════════════════════════════════════════════════════

/**
 * useCart - Hook to access cart state and operations.
 * 
 * @example
 * function RewardCard({ reward }) {
 *   const { addToCart, isInCart } = useCart();
 *   
 *   return (
 *     <button onClick={() => addToCart(reward)}>
 *       {isInCart(reward.id) ? 'Add More' : 'Add to Cart'}
 *     </button>
 *   );
 * }
 */
export function useCart(): CartContextValue {
  const context = useContext(CartContext);
  
  if (context === undefined) {
    throw new Error('useCart must be used within a CartProvider');
  }
  
  return context;
}

export default CartContext;
