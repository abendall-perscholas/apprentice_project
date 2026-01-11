# STORY-013: Create Cart Page

**Module:** React (320)  
**Date Range:** 2/12 - 2/23  
**Story Points:** 5

---

## What You're Building

The shopping cart page where users review their selected rewards, adjust quantities, and proceed to checkout to redeem their points.

---

## Deliverables

| File | Purpose |
|------|---------|
| `pages/Cart/CartPage.tsx` | Shopping cart page |
| `pages/Cart/CartPage.module.css` | Cart page styles |
| `pages/Cart/index.ts` | Barrel export |

---

## What It Should Look Like

```
┌─────────────────────────────────────────────────────────────────────┐
│  [Header]                                              🛒 3 items   │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│  Your Cart (3 items)                                                │
│  ═══════════════════════════════════════════════════════════════   │
│                                                                     │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │ [img] │ Amazon $25 Gift Card         │ [-] 2 [+] │ 1,000 pts │   │
│  │       │ Gift Cards                   │           │  [Remove] │   │
│  ├───────┼──────────────────────────────┼───────────┼───────────┤   │
│  │ [img] │ Wireless Headphones          │ [-] 1 [+] │ 1,200 pts │   │
│  │       │ Electronics                  │           │  [Remove] │   │
│  ├───────┼──────────────────────────────┼───────────┼───────────┤   │
│  │ [img] │ Company Hoodie               │ [-] 1 [+] │   800 pts │   │
│  │       │ Apparel                      │           │  [Remove] │   │
│  └───────┴──────────────────────────────┴───────────┴───────────┘   │
│                                                                     │
│  ┌──────────────────────────────────────────┐                      │
│  │  Order Summary                           │                      │
│  │  ────────────────────────────────────    │                      │
│  │  Subtotal (4 items):        3,000 pts    │                      │
│  │  Your Balance:              5,000 pts    │                      │
│  │  ────────────────────────────────────    │                      │
│  │  After Order:               2,000 pts    │                      │
│  │                                          │                      │
│  │  [       Place Order       ]             │                      │
│  └──────────────────────────────────────────┘                      │
│                                                                     │
├─────────────────────────────────────────────────────────────────────┤
│  [Footer]                                                           │
└─────────────────────────────────────────────────────────────────────┘
```

### Empty Cart State
```
┌─────────────────────────────────────────────────────────────────────┐
│                                                                     │
│                        🛒                                           │
│                                                                     │
│                  Your cart is empty                                 │
│                                                                     │
│            Browse our rewards to find something you love!           │
│                                                                     │
│                     [Browse Rewards]                                │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Insufficient Points State
```
┌──────────────────────────────────────────┐
│  Order Summary                           │
│  ────────────────────────────────────    │
│  Subtotal (4 items):        8,000 pts    │
│  Your Balance:              5,000 pts    │
│  ────────────────────────────────────    │
│  ⚠️ You need 3,000 more points           │
│                                          │
│  [  Place Order (disabled)  ]            │
└──────────────────────────────────────────┘
```

---

## Acceptance Criteria

```gherkin
Given I view my cart with items
When the page loads
Then I should see all cart items with images, names, quantities
And I should see the total points cost
And I should see my current balance

Given I click the + button on an item
When the quantity increases
Then the line item total should update
And the cart total should update

Given I click the - button when quantity is 1
When the quantity would become 0
Then the item should be removed from cart

Given my cart total exceeds my balance
When I view the summary
Then I should see "You need X more points"
And the Place Order button should be disabled

Given my cart total is within my balance
When I click Place Order
Then I should see a confirmation modal
And if I confirm, the order should be created
And I should be redirected to the orders page
```

---

## Your Task

**File:** `pages/Cart/CartPage.tsx`

```tsx
import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth, useCart, useToast } from '@/context';
import { orderService } from '@/services';
import { Button, Card, Modal, Loading } from '@/components/common';
import { formatPoints } from '@/utils';
import styles from './CartPage.module.css';

export function CartPage() {
  const { user } = useAuth();
  const { cart, updateQuantity, removeFromCart, clearCart } = useCart();
  const { showToast } = useToast();
  const navigate = useNavigate();
  
  const [showConfirmModal, setShowConfirmModal] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);
  
  // Calculate if user has enough points
  const balance = user?.pointsBalance || 0;
  const canAfford = balance >= cart.totalPoints;
  const pointsNeeded = cart.totalPoints - balance;
  const remainingAfterOrder = balance - cart.totalPoints;
  
  // Handle quantity change
  const handleQuantityChange = (rewardId: number, delta: number) => {
    const item = cart.items.find((i) => i.reward.id === rewardId);
    if (!item) return;
    
    const newQuantity = item.quantity + delta;
    
    if (newQuantity <= 0) {
      removeFromCart(rewardId);
    } else {
      updateQuantity(rewardId, newQuantity);
    }
  };
  
  // Handle order submission
  const handlePlaceOrder = async () => {
    setIsSubmitting(true);
    
    try {
      // TODO: Create order request from cart items
      const orderRequest = {
        items: cart.items.map((item) => ({
          rewardId: item.reward.id,
          quantity: item.quantity,
        })),
      };
      
      // TODO: Submit order to API
      await orderService.createOrder(orderRequest);
      
      // TODO: Clear cart and redirect
      clearCart();
      showToast('Order placed successfully!', 'success');
      navigate('/orders');
    } catch (error) {
      showToast(
        error instanceof Error ? error.message : 'Failed to place order',
        'error'
      );
    } finally {
      setIsSubmitting(false);
      setShowConfirmModal(false);
    }
  };
  
  // Empty cart state
  if (cart.items.length === 0) {
    return (
      <div className={styles.empty}>
        <span className={styles.emptyIcon}>🛒</span>
        <h2>Your cart is empty</h2>
        <p>Browse our rewards to find something you love!</p>
        <Link to="/rewards">
          <Button>Browse Rewards</Button>
        </Link>
      </div>
    );
  }
  
  return (
    <div className={styles.container}>
      <h1 className={styles.title}>
        Your Cart ({cart.itemCount} item{cart.itemCount !== 1 ? 's' : ''})
      </h1>
      
      <div className={styles.content}>
        {/* Cart Items */}
        <div className={styles.items}>
          {cart.items.map((item) => (
            <div key={item.reward.id} className={styles.cartItem}>
              {/* TODO: Item image */}
              <img
                src={item.reward.imageUrl || '/placeholder-reward.jpg'}
                alt={item.reward.name}
                className={styles.itemImage}
              />
              
              {/* TODO: Item details */}
              <div className={styles.itemDetails}>
                <h3 className={styles.itemName}>{item.reward.name}</h3>
                <p className={styles.itemCategory}>{item.reward.category}</p>
                <p className={styles.itemUnitPrice}>
                  {formatPoints(item.reward.pointCost)} each
                </p>
              </div>
              
              {/* TODO: Quantity controls */}
              <div className={styles.quantityControls}>
                <button
                  className={styles.quantityBtn}
                  onClick={() => handleQuantityChange(item.reward.id, -1)}
                  aria-label="Decrease quantity"
                >
                  −
                </button>
                <span className={styles.quantity}>{item.quantity}</span>
                <button
                  className={styles.quantityBtn}
                  onClick={() => handleQuantityChange(item.reward.id, 1)}
                  aria-label="Increase quantity"
                >
                  +
                </button>
              </div>
              
              {/* TODO: Line total */}
              <div className={styles.itemTotal}>
                <span className={styles.totalPoints}>
                  {formatPoints(item.reward.pointCost * item.quantity)}
                </span>
                <button
                  className={styles.removeBtn}
                  onClick={() => removeFromCart(item.reward.id)}
                >
                  Remove
                </button>
              </div>
            </div>
          ))}
        </div>
        
        {/* Order Summary */}
        <Card className={styles.summary}>
          <h2 className={styles.summaryTitle}>Order Summary</h2>
          
          <div className={styles.summaryRow}>
            <span>Subtotal ({cart.itemCount} items)</span>
            <span>{formatPoints(cart.totalPoints)}</span>
          </div>
          
          <div className={styles.summaryRow}>
            <span>Your Balance</span>
            <span>{formatPoints(balance)}</span>
          </div>
          
          <div className={styles.divider} />
          
          {canAfford ? (
            <div className={styles.summaryRow}>
              <span>After Order</span>
              <span className={styles.remaining}>
                {formatPoints(remainingAfterOrder)}
              </span>
            </div>
          ) : (
            <div className={styles.insufficientWarning}>
              ⚠️ You need {formatPoints(pointsNeeded)} more points
            </div>
          )}
          
          <Button
            onClick={() => setShowConfirmModal(true)}
            disabled={!canAfford}
            fullWidth
            size="lg"
          >
            Place Order
          </Button>
        </Card>
      </div>
      
      {/* Confirmation Modal */}
      <Modal
        isOpen={showConfirmModal}
        onClose={() => setShowConfirmModal(false)}
        title="Confirm Order"
        footer={
          <>
            <Button 
              variant="secondary" 
              onClick={() => setShowConfirmModal(false)}
            >
              Cancel
            </Button>
            <Button 
              onClick={handlePlaceOrder}
              loading={isSubmitting}
            >
              Confirm Order
            </Button>
          </>
        }
      >
        <p>
          Are you sure you want to place this order for{' '}
          <strong>{formatPoints(cart.totalPoints)}</strong>?
        </p>
        <p>
          Your new balance will be{' '}
          <strong>{formatPoints(remainingAfterOrder)}</strong>.
        </p>
      </Modal>
    </div>
  );
}
```

**File:** `pages/Cart/CartPage.module.css`

```css
.container {
  max-width: var(--max-width);
  margin: 0 auto;
  padding: var(--spacing-lg);
}

.title {
  margin-bottom: var(--spacing-lg);
}

.content {
  display: grid;
  grid-template-columns: 1fr 350px;
  gap: var(--spacing-lg);
}

@media (max-width: 900px) {
  .content {
    grid-template-columns: 1fr;
  }
}

/* Cart Items */
.items {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
}

.cartItem {
  display: grid;
  grid-template-columns: 80px 1fr auto auto;
  gap: var(--spacing-md);
  align-items: center;
  padding: var(--spacing-md);
  background: white;
  border-radius: var(--border-radius);
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.itemImage {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: var(--border-radius);
}

.itemDetails {
  /* Item info styling */
}

.itemName {
  margin: 0 0 var(--spacing-xs);
  font-size: var(--font-size-lg);
}

.itemCategory {
  color: var(--color-gray-500);
  font-size: var(--font-size-sm);
  margin: 0;
}

.itemUnitPrice {
  font-size: var(--font-size-sm);
  margin: var(--spacing-xs) 0 0;
}

/* Quantity Controls */
.quantityControls {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.quantityBtn {
  width: 32px;
  height: 32px;
  border: 1px solid var(--color-gray-300);
  border-radius: 4px;
  background: white;
  cursor: pointer;
  font-size: 1.2rem;
}

.quantityBtn:hover {
  background: var(--color-gray-100);
}

.quantity {
  min-width: 24px;
  text-align: center;
  font-weight: 500;
}

/* Item Total */
.itemTotal {
  text-align: right;
}

.totalPoints {
  font-weight: 600;
  font-size: var(--font-size-lg);
}

.removeBtn {
  display: block;
  background: none;
  border: none;
  color: var(--color-error);
  cursor: pointer;
  font-size: var(--font-size-sm);
  margin-top: var(--spacing-xs);
}

/* Summary Card */
.summary {
  height: fit-content;
  position: sticky;
  top: calc(var(--header-height) + var(--spacing-lg));
}

.summaryTitle {
  margin: 0 0 var(--spacing-md);
}

.summaryRow {
  display: flex;
  justify-content: space-between;
  margin-bottom: var(--spacing-sm);
}

.divider {
  border-top: 1px solid var(--color-gray-200);
  margin: var(--spacing-md) 0;
}

.remaining {
  font-weight: 600;
  color: var(--color-success);
}

.insufficientWarning {
  background: rgba(239, 68, 68, 0.1);
  color: var(--color-error);
  padding: var(--spacing-sm);
  border-radius: var(--border-radius);
  margin-bottom: var(--spacing-md);
  text-align: center;
}

/* Empty State */
.empty {
  text-align: center;
  padding: var(--spacing-xl) * 2;
}

.emptyIcon {
  font-size: 4rem;
  display: block;
  margin-bottom: var(--spacing-md);
}
```

---

## Verification

- [ ] Cart page displays all cart items
- [ ] Quantity + and - buttons work correctly
- [ ] Minus button removes item when quantity is 1
- [ ] Remove button removes item from cart
- [ ] Order summary shows correct totals
- [ ] Insufficient points warning appears when needed
- [ ] Place Order button is disabled when can't afford
- [ ] Confirmation modal appears on Place Order click
- [ ] Successful order clears cart and redirects to orders

---

## Learning Objectives

After completing this story, you should understand:
- [ ] Consuming multiple contexts in one component
- [ ] Controlled quantity inputs
- [ ] Derived state (totals, affordability)
- [ ] Confirmation patterns with modals
- [ ] Empty state design
- [ ] Sticky positioning for summary sidebar
