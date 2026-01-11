/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * CART PAGE - View and Checkout Cart Items
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Lesson 320H.10: React Hooks: useContext
 * 
 * Related Lessons:
 * - 320H.10: useContext for cart state (useCart hook)
 * - 320H.11: useMemo and useCallback for performance optimization
 * - 320H.3: useState for modal state
 * - 320H.5: Interactive React Components (quantity controls)
 * - 320H.8: React Router (navigation)
 * 
 * This page demonstrates:
 * 1. Cart state management with Context
 * 2. useCallback for stable function references (Lesson 320H.11)
 * 3. Item quantity updates
 * 4. Checkout flow
 * 5. Confirmation modal
 * 
 * CAPSTONE CONNECTION:
 * Students must "Use useMemo and useCallback hooks where appropriate to prevent
 * unnecessary recalculations and re-renders."
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { Button, Card, Modal } from '@/components/common';
import { useAuth, useCart, useToast } from '@/context';
import { formatPoints } from '@/utils';
import { useCallback, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import styles from './CartPage.module.css';

function CartPage() {
  const navigate = useNavigate();
  const { user } = useAuth();
  const { items, totalPoints, removeFromCart, updateQuantity, checkout, clearCart } = useCart();
  const { showToast } = useToast();
  
  const [showConfirmModal, setShowConfirmModal] = useState(false);
  const [isCheckingOut, setIsCheckingOut] = useState(false);
  
  const canAfford = (user?.pointsBalance ?? 0) >= totalPoints;
  const remainingPoints = (user?.pointsBalance ?? 0) - totalPoints;
  
  /**
   * Handle quantity change for an item.
   * 
   * INSTRUCTOR NOTE (Lesson 320H.11 - useCallback):
   * This function is wrapped in useCallback to maintain a stable reference.
   * Without useCallback, this function would be recreated on every render,
   * causing child components that receive it as a prop to re-render.
   * 
   * Dependencies: [removeFromCart, updateQuantity]
   * - These are stable references from CartContext (also wrapped in useCallback)
   * - If these change, we need a new handleQuantityChange reference
   */
  const handleQuantityChange = useCallback((rewardId: number, newQuantity: number) => {
    if (newQuantity < 1) {
      removeFromCart(rewardId);
    } else {
      updateQuantity(rewardId, newQuantity);
    }
  }, [removeFromCart, updateQuantity]);
  
  /**
   * Handle item removal from cart.
   * 
   * INSTRUCTOR NOTE (Lesson 320H.11 - useCallback):
   * Separate callback for remove action to demonstrate the pattern.
   */
  const handleRemoveItem = useCallback((rewardId: number) => {
    removeFromCart(rewardId);
  }, [removeFromCart]);
  
  /**
   * Open confirmation modal.
   * 
   * INSTRUCTOR NOTE (Lesson 320H.11):
   * Simple state setter - useCallback is optional here since
   * setShowConfirmModal is already stable from useState.
   */
  const handleOpenModal = useCallback(() => {
    setShowConfirmModal(true);
  }, []);
  
  /**
   * Close confirmation modal.
   */
  const handleCloseModal = useCallback(() => {
    setShowConfirmModal(false);
  }, []);
  
  /**
   * Handle checkout confirmation.
   * 
   * INSTRUCTOR NOTE (Lesson 320H.11 - useCallback):
   * This callback has more dependencies because it uses:
   * - canAfford (derived state)
   * - showToast, checkout (from context)
   * - navigate (from router)
   * 
   * When any dependency changes, a new function reference is created.
   * Note: The checkout function in CartContext already shows a success toast,
   * so we only show error toasts here to avoid duplication.
   */
  const handleCheckout = useCallback(async () => {
    if (!canAfford) {
      showToast('You do not have enough points', 'error');
      return;
    }
    
    setIsCheckingOut(true);
    try {
      await checkout();
      setShowConfirmModal(false);
      navigate('/orders');
    } catch (error) {
      const message = error instanceof Error ? error.message : 'Checkout failed';
      showToast(message, 'error');
    } finally {
      setIsCheckingOut(false);
    }
  }, [canAfford, showToast, checkout, navigate]);
  
  // Empty Cart State
  if (items.length === 0) {
    return (
      <div className={styles.container}>
        <div className={styles.empty}>
          <span className={styles.emptyIcon}>🛒</span>
          <h2>Your cart is empty</h2>
          <p>Add some rewards to get started</p>
          <Link to="/rewards">
            <Button variant="primary">Browse Rewards</Button>
          </Link>
        </div>
      </div>
    );
  }
  
  return (
    <div className={styles.container}>
      <h1 className={styles.title}>Your Cart</h1>
      
      <div className={styles.layout}>
        {/* Cart Items */}
        <div className={styles.itemsSection}>
          <Card>
            <Card.Body>
              <ul className={styles.itemList}>
                {items.map((item) => (
                  <li key={item.reward.id} className={styles.item}>
                    {/* Item Image */}
                    <div className={styles.itemImage}>
                      {item.reward.imageUrl ? (
                        <img src={item.reward.imageUrl} alt={item.reward.name} />
                      ) : (
                        <span className={styles.imagePlaceholder}>🎁</span>
                      )}
                    </div>
                    
                    {/* Item Details */}
                    <div className={styles.itemDetails}>
                      <h3 className={styles.itemName}>{item.reward.name}</h3>
                      <p className={styles.itemPoints}>
                        {formatPoints(item.reward.pointCost)} points
                      </p>
                    </div>
                    
                    {/* Quantity Controls */}
                    <div className={styles.quantityControl}>
                      <button
                        className={styles.quantityButton}
                        onClick={() => handleQuantityChange(item.reward.id, item.quantity - 1)}
                        aria-label="Decrease quantity"
                      >
                        −
                      </button>
                      <span className={styles.quantity}>{item.quantity}</span>
                      <button
                        className={styles.quantityButton}
                        onClick={() => handleQuantityChange(item.reward.id, item.quantity + 1)}
                        disabled={item.quantity >= item.reward.quantity}
                        aria-label="Increase quantity"
                      >
                        +
                      </button>
                    </div>
                    
                    {/* Item Total */}
                    <div className={styles.itemTotal}>
                      {formatPoints(item.reward.pointCost * item.quantity)}
                    </div>
                    
                    {/* Remove Button */}
                    <button
                      className={styles.removeButton}
                      onClick={() => handleRemoveItem(item.reward.id)}
                      aria-label={`Remove ${item.reward.name}`}
                    >
                      ✕
                    </button>
                  </li>
                ))}
              </ul>
            </Card.Body>
          </Card>
          
          {/* Clear Cart */}
          <button className={styles.clearButton} onClick={clearCart}>
            Clear Cart
          </button>
        </div>
        
        {/* Order Summary */}
        <div className={styles.summarySection}>
          <Card>
            <Card.Header>
              <h2>Order Summary</h2>
            </Card.Header>
            <Card.Body>
              <div className={styles.summaryRow}>
                <span>Subtotal ({items.length} items)</span>
                <span>{formatPoints(totalPoints)} pts</span>
              </div>
              
              <div className={styles.summaryRow}>
                <span>Your Balance</span>
                <span>{formatPoints(user?.pointsBalance ?? 0)} pts</span>
              </div>
              
              <hr className={styles.divider} />
              
              <div className={`${styles.summaryRow} ${styles.total}`}>
                <span>Remaining After Order</span>
                <span className={remainingPoints >= 0 ? styles.positive : styles.negative}>
                  {formatPoints(remainingPoints)} pts
                </span>
              </div>
              
              {!canAfford && (
                <p className={styles.insufficientWarning}>
                  You need {formatPoints(Math.abs(remainingPoints))} more points
                </p>
              )}
            </Card.Body>
            <Card.Footer>
              <Button
                variant="primary"
                size="lg"
                fullWidth
                disabled={!canAfford}
                onClick={handleOpenModal}
              >
                Proceed to Checkout
              </Button>
            </Card.Footer>
          </Card>
        </div>
      </div>
      
      {/* Confirmation Modal */}
      <Modal
        isOpen={showConfirmModal}
        onClose={handleCloseModal}
        title="Confirm Order"
      >
        <div className={styles.modalContent}>
          <p>You are about to redeem:</p>
          <ul className={styles.modalList}>
            {items.map((item) => (
              <li key={item.reward.id}>
                {item.quantity}x {item.reward.name}
              </li>
            ))}
          </ul>
          <p className={styles.modalTotal}>
            <strong>Total: {formatPoints(totalPoints)} points</strong>
          </p>
          <p>This action cannot be undone.</p>
        </div>
        <div className={styles.modalActions}>
          <Button
            variant="outline"
            onClick={handleCloseModal}
            disabled={isCheckingOut}
          >
            Cancel
          </Button>
          <Button
            variant="primary"
            onClick={handleCheckout}
            isLoading={isCheckingOut}
          >
            Confirm Order
          </Button>
        </div>
      </Modal>
    </div>
  );
}

export default CartPage;
