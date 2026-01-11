# STORY-007: Create Card and Modal Components

**Module:** Web Design Foundations (326)  
**Date Range:** 2/2 - 2/4  
**Story Points:** 5

---

## What You're Building

Reusable Card and Modal components that form the visual backbone of the platform. Cards display rewards, and Modals handle confirmations and detailed views.

---

## Deliverables

| File | Purpose |
|------|---------|
| `components/common/Card/Card.tsx` | Flexible card container |
| `components/common/Card/Card.module.css` | Card styles |
| `components/common/Modal/Modal.tsx` | Modal dialog |
| `components/common/Modal/Modal.module.css` | Modal styles with overlay |

---

## What They Should Look Like

### Card Component
```
┌─────────────────────────────┐
│  ┌───────────────────────┐  │
│  │       [Image]         │  │ ← Optional image
│  └───────────────────────┘  │
│                             │
│  Card Title                 │ ← Optional header
│  ─────────────────────────  │
│                             │
│  Card content goes here.    │ ← children
│  Can be any React elements. │
│                             │
│  ─────────────────────────  │
│  [Action]        [Action]   │ ← Optional footer
└─────────────────────────────┘
```

### Modal Component
```
┌─────────────────────────────────────────────────────────────┐
│░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░│
│░░░░░░░░░░░░┌───────────────────────────────┐░░░░░░░░░░░░░░░░│
│░░░░░░░░░░░░│  Modal Title              [X] │░░░░░░░░░░░░░░░░│
│░░░░░░░░░░░░│───────────────────────────────│░░░░░░░░░░░░░░░░│
│░░░░░░░░░░░░│                               │░░░░░░░░░░░░░░░░│
│░░░░░░░░░░░░│  Modal content here...        │░░░░░░░░░░░░░░░░│
│░░░░░░░░░░░░│                               │░░░░░░░░░░░░░░░░│
│░░░░░░░░░░░░│───────────────────────────────│░░░░░░░░░░░░░░░░│
│░░░░░░░░░░░░│           [Cancel]  [Confirm] │░░░░░░░░░░░░░░░░│
│░░░░░░░░░░░░└───────────────────────────────┘░░░░░░░░░░░░░░░░│
│░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░│
└─────────────────────────────────────────────────────────────┘
  ↑ Semi-transparent overlay (clicking closes modal)
```

---

## Acceptance Criteria

```gherkin
Given a Card component
When I render it with children
Then the children should appear inside the card
And the card should have shadow and rounded corners

Given a Card with image prop
When I render it
Then the image should appear at the top of the card

Given a Modal with isOpen={true}
When I view the page
Then the modal should appear centered on screen
And a dark overlay should cover the background

Given an open Modal
When I click the overlay or X button
Then the modal should close (call onClose)

Given an open Modal
When I press the Escape key
Then the modal should close
```

---

## Your Task

### Step 1: Create Card Component

**File:** `components/common/Card/Card.tsx`

```tsx
import { ReactNode } from 'react';
import styles from './Card.module.css';

interface CardProps {
  children: ReactNode;
  image?: string;
  imageAlt?: string;
  title?: string;
  footer?: ReactNode;
  className?: string;
  onClick?: () => void;
  hoverable?: boolean;
}

export function Card({
  children,
  image,
  imageAlt = '',
  title,
  footer,
  className,
  onClick,
  hoverable = false,
}: CardProps) {
  return (
    <article 
      className={`
        ${styles.card}
        ${hoverable ? styles.hoverable : ''}
        ${onClick ? styles.clickable : ''}
        ${className || ''}
      `}
      onClick={onClick}
    >
      {/* TODO: Render image if provided */}
      {image && (
        <div className={styles.imageContainer}>
          <img src={image} alt={imageAlt} className={styles.image} />
        </div>
      )}
      
      {/* TODO: Render title if provided */}
      {title && (
        <header className={styles.header}>
          <h3 className={styles.title}>{title}</h3>
        </header>
      )}
      
      {/* TODO: Render children in body */}
      <div className={styles.body}>
        {children}
      </div>
      
      {/* TODO: Render footer if provided */}
      {footer && (
        <footer className={styles.footer}>
          {footer}
        </footer>
      )}
    </article>
  );
}
```

### Step 2: Style the Card

**File:** `components/common/Card/Card.module.css`

```css
.card {
  /* TODO: Card container styles */
  background: white;
  border-radius: var(--border-radius);
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  
  /* TODO: Add transition for hover effects */
}

.hoverable:hover {
  /* TODO: Lift effect on hover */
  /* transform: translateY(-2px) */
  /* box-shadow: increase */
}

.clickable {
  cursor: pointer;
}

.imageContainer {
  /* TODO: Image container */
  width: 100%;
  aspect-ratio: 16 / 9;
  overflow: hidden;
}

.image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.header {
  padding: var(--spacing-md);
  border-bottom: 1px solid var(--color-gray-100);
}

.title {
  margin: 0;
  font-size: var(--font-size-lg);
}

.body {
  padding: var(--spacing-md);
}

.footer {
  padding: var(--spacing-md);
  border-top: 1px solid var(--color-gray-100);
  
  /* TODO: Use flexbox to align footer items */
  display: flex;
  justify-content: flex-end;
  gap: var(--spacing-sm);
}
```

### Step 3: Create Modal Component

**File:** `components/common/Modal/Modal.tsx`

```tsx
import { ReactNode, useEffect, useCallback } from 'react';
import { createPortal } from 'react-dom';
import { Button } from '../Button';
import styles from './Modal.module.css';

interface ModalProps {
  isOpen: boolean;
  onClose: () => void;
  title: string;
  children: ReactNode;
  footer?: ReactNode;
  size?: 'sm' | 'md' | 'lg';
}

export function Modal({
  isOpen,
  onClose,
  title,
  children,
  footer,
  size = 'md',
}: ModalProps) {
  // TODO: Handle Escape key to close modal
  const handleEscape = useCallback((e: KeyboardEvent) => {
    if (e.key === 'Escape') {
      onClose();
    }
  }, [onClose]);
  
  useEffect(() => {
    if (isOpen) {
      // Add event listener when modal opens
      document.addEventListener('keydown', handleEscape);
      // Prevent body scroll when modal is open
      document.body.style.overflow = 'hidden';
    }
    
    // Cleanup
    return () => {
      document.removeEventListener('keydown', handleEscape);
      document.body.style.overflow = '';
    };
  }, [isOpen, handleEscape]);
  
  // Don't render if not open
  if (!isOpen) return null;
  
  // Use createPortal to render modal at document root
  return createPortal(
    <div className={styles.overlay} onClick={onClose}>
      <div 
        className={`${styles.modal} ${styles[size]}`}
        onClick={(e) => e.stopPropagation()} // Prevent close when clicking modal
        role="dialog"
        aria-modal="true"
        aria-labelledby="modal-title"
      >
        {/* TODO: Modal header with title and close button */}
        <header className={styles.header}>
          <h2 id="modal-title" className={styles.title}>{title}</h2>
          <button 
            onClick={onClose}
            className={styles.closeButton}
            aria-label="Close modal"
          >
            ✕
          </button>
        </header>
        
        {/* TODO: Modal body */}
        <div className={styles.body}>
          {children}
        </div>
        
        {/* TODO: Modal footer (optional) */}
        {footer && (
          <footer className={styles.footer}>
            {footer}
          </footer>
        )}
      </div>
    </div>,
    document.body
  );
}
```

### Step 4: Style the Modal

**File:** `components/common/Modal/Modal.module.css`

```css
.overlay {
  /* TODO: Full screen overlay */
  position: fixed;
  inset: 0; /* Same as top:0, right:0, bottom:0, left:0 */
  background: rgba(0, 0, 0, 0.5);
  
  /* TODO: Center the modal */
  display: flex;
  align-items: center;
  justify-content: center;
  
  /* TODO: High z-index */
  z-index: 1000;
}

.modal {
  background: white;
  border-radius: var(--border-radius);
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  max-height: 90vh;
  display: flex;
  flex-direction: column;
  
  /* TODO: Add animation */
  animation: modalSlideIn 0.2s ease-out;
}

@keyframes modalSlideIn {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* Size variants */
.sm { width: 400px; }
.md { width: 500px; }
.lg { width: 700px; }

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-md);
  border-bottom: 1px solid var(--color-gray-100);
}

.title {
  margin: 0;
  font-size: var(--font-size-xl);
}

.closeButton {
  /* TODO: Style close button */
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: var(--color-gray-500);
  padding: var(--spacing-xs);
}

.closeButton:hover {
  color: var(--color-gray-700);
}

.body {
  padding: var(--spacing-md);
  overflow-y: auto;
  flex: 1;
}

.footer {
  padding: var(--spacing-md);
  border-top: 1px solid var(--color-gray-100);
  display: flex;
  justify-content: flex-end;
  gap: var(--spacing-sm);
}

/* Mobile adjustments */
@media (max-width: 768px) {
  .sm, .md, .lg {
    width: calc(100% - 32px);
    margin: var(--spacing-md);
  }
}
```

---

## Usage Examples

```tsx
// Card usage (RewardsPage)
<Card
  image={reward.imageUrl}
  imageAlt={reward.name}
  hoverable
  onClick={() => openRewardDetails(reward)}
  footer={
    <Button onClick={() => addToCart(reward)}>
      Add to Cart - {formatPoints(reward.pointCost)}
    </Button>
  }
>
  <h4>{reward.name}</h4>
  <p>{reward.description}</p>
</Card>

// Modal usage (confirm action)
<Modal
  isOpen={showConfirm}
  onClose={() => setShowConfirm(false)}
  title="Confirm Order"
  footer={
    <>
      <Button variant="secondary" onClick={() => setShowConfirm(false)}>
        Cancel
      </Button>
      <Button onClick={submitOrder}>
        Place Order
      </Button>
    </>
  }
>
  <p>Are you sure you want to place this order for {totalPoints} points?</p>
</Modal>
```

---

## Verification

- [ ] Card renders with optional image, title, body, and footer
- [ ] Card hover effect works when `hoverable` prop is true
- [ ] Modal appears centered with dark overlay
- [ ] Modal closes when clicking overlay, X button, or pressing Escape
- [ ] Modal content is scrollable if too tall
- [ ] Body scroll is locked when modal is open

---

## Learning Objectives

After completing this story, you should understand:
- [ ] React Portals for rendering outside component tree
- [ ] useEffect cleanup for event listeners
- [ ] useCallback for stable function references
- [ ] CSS animations with keyframes
- [ ] Accessibility for dialogs (aria-modal, aria-labelledby)
