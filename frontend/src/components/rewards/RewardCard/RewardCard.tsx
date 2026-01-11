/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * REWARD CARD COMPONENT - Display a Single Reward
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Module 316.2: DOM Manipulation, 326.1: Design Principles
 * 
 * This component demonstrates:
 * 1. Props interface design
 * 2. Conditional rendering
 * 3. Event handling
 * 4. Visual feedback states
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { Button, Card } from '@/components/common';
import type { Reward } from '@/types';
import { formatPoints, truncate } from '@/utils';
import styles from './RewardCard.module.css';

interface RewardCardProps {
  /** The reward to display */
  reward: Reward;
  /** User's current point balance */
  userPoints?: number;
  /** Callback when Add to Cart is clicked */
  onAddToCart?: (reward: Reward) => void;
  /** Whether the card is in a loading state */
  loading?: boolean;
}

/**
 * RewardCard - Displays a reward with image, details, and add to cart action.
 */
function RewardCard({ reward, userPoints = 0, onAddToCart, loading }: RewardCardProps) {
  const canAfford = userPoints >= reward.pointCost;
  const isOutOfStock = reward.quantity <= 0;
  const isDisabled = !canAfford || isOutOfStock;
  
  const handleAddToCart = () => {
    if (!isDisabled && onAddToCart) {
      onAddToCart(reward);
    }
  };
  
  return (
    <Card className={`${styles.card} ${isDisabled ? styles.disabled : ''}`}>
      {/* Reward Image */}
      <div className={styles.imageWrapper}>
        {reward.imageUrl ? (
          <img 
            src={reward.imageUrl} 
            alt={reward.name}
            className={styles.image}
          />
        ) : (
          <div className={styles.imagePlaceholder}>
            <span className={styles.placeholderIcon}>🎁</span>
          </div>
        )}
        
        {/* Stock Badge */}
        {isOutOfStock && (
          <div className={styles.stockBadge}>Out of Stock</div>
        )}
        {!isOutOfStock && reward.quantity <= 5 && (
          <div className={`${styles.stockBadge} ${styles.lowStock}`}>
            Only {reward.quantity} left
          </div>
        )}
      </div>
      
      {/* Card Content */}
      <Card.Body className={styles.body}>
        {/* Category Tag */}
        {reward.category && (
          <span className={styles.category}>{reward.category}</span>
        )}
        
        {/* Title */}
        <h3 className={styles.title}>{reward.name}</h3>
        
        {/* Description */}
        {reward.description && (
          <p className={styles.description}>
            {truncate(reward.description, 100)}
          </p>
        )}
        
        {/* Points & Action */}
        <div className={styles.footer}>
          <div className={styles.points}>
            <span className={styles.pointsValue}>
              {formatPoints(reward.pointCost)}
            </span>
            <span className={styles.pointsLabel}>points</span>
          </div>
          
          <Button
            variant="primary"
            size="sm"
            onClick={handleAddToCart}
            disabled={isDisabled}
            isLoading={loading}
          >
            {isOutOfStock ? 'Out of Stock' : !canAfford ? 'Not Enough Points' : 'Add to Cart'}
          </Button>
        </div>
        
        {/* Affordability hint */}
        {!isOutOfStock && !canAfford && (
          <p className={styles.needMore}>
            You need {formatPoints(reward.pointCost - userPoints)} more points
          </p>
        )}
      </Card.Body>
    </Card>
  );
}

export default RewardCard;
