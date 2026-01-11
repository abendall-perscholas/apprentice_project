/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * REWARDS PAGE - Browse and Add Rewards to Cart
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Lesson 320H.7: React Hooks: useEffect
 * 
 * Related Lessons:
 * - 320H.7: useEffect for data fetching and cleanup
 * - 320H.3: useState for loading/error/data states
 * - 320H.5: Interactive React Components
 * - 308A.3: Promises and Async JavaScript
 * 
 * This page demonstrates:
 * 1. Data fetching with useEffect (320H.7)
 * 2. Loading and error states (320H.3)
 * 3. Responsive grid layout (307.4)
 * 4. Filter/search functionality (308.4)
 * 5. Integration with Cart context (320H.10)
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { PageLoading } from '@/components/common';
import { RewardCard } from '@/components/rewards';
import { useAuth, useCart, useToast } from '@/context';
import { rewardService } from '@/services';
import type { Reward } from '@/types';
import { useEffect, useMemo, useState } from 'react';
import styles from './RewardsPage.module.css';

function RewardsPage() {
  const { user } = useAuth();
  const { addToCart } = useCart();
  const { showToast } = useToast();
  
  // State
  const [rewards, setRewards] = useState<Reward[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedCategory, setSelectedCategory] = useState<string>('');
  const [sortBy, setSortBy] = useState<'points-asc' | 'points-desc' | 'name'>('name');
  
  /**
   * Fetch rewards on mount.
   * 
   * INSTRUCTOR NOTE - Race Condition Prevention (Module 320: React Lifecycle)
   * 
   * The isMounted flag prevents setting state after the component unmounts.
   * This is a common pattern to prevent:
   * 1. Memory leaks from abandoned async operations
   * 2. React warnings about updating unmounted components
   * 3. Race conditions when data arrives after navigation
   * 
   * The cleanup function runs when the component unmounts or before
   * the effect re-runs (if dependencies change).
   */
  useEffect(() => {
    let isMounted = true;
    
    const fetchRewards = async () => {
      try {
        setLoading(true);
        setError(null);
        const data = await rewardService.getActiveRewards();
        if (isMounted) {
          setRewards(data);
        }
      } catch (err) {
        if (isMounted) {
          const message = err instanceof Error ? err.message : 'Failed to load rewards';
          setError(message);
          showToast(message, 'error');
        }
      } finally {
        if (isMounted) {
          setLoading(false);
        }
      }
    };
    
    fetchRewards();
    
    // Cleanup function - runs on unmount
    return () => {
      isMounted = false;
    };
  }, [showToast]);
  
  /**
   * Get unique categories from rewards.
   */
  const categories = useMemo(() => {
    const cats = new Set(rewards.map((r) => r.category).filter(Boolean));
    return Array.from(cats).sort();
  }, [rewards]);
  
  /**
   * Filter and sort rewards.
   * Module 308.3: Array methods for data transformation
   */
  const filteredRewards = useMemo(() => {
    let result = [...rewards];
    
    // Filter by search query
    if (searchQuery) {
      const query = searchQuery.toLowerCase();
      result = result.filter(
        (r) =>
          r.name.toLowerCase().includes(query) ||
          r.description?.toLowerCase().includes(query)
      );
    }
    
    // Filter by category
    if (selectedCategory) {
      result = result.filter((r) => r.category === selectedCategory);
    }
    
    // Sort
    result.sort((a, b) => {
      switch (sortBy) {
        case 'points-asc':
          return a.pointCost - b.pointCost;
        case 'points-desc':
          return b.pointCost - a.pointCost;
        case 'name':
        default:
          return a.name.localeCompare(b.name);
      }
    });
    
    return result;
  }, [rewards, searchQuery, selectedCategory, sortBy]);
  
  /**
   * Handle adding a reward to the cart.
   * 
   * Note: The addToCart function in CartContext already shows a toast,
   * so we don't add another one here to avoid duplicate notifications.
   */
  const handleAddToCart = (reward: Reward) => {
    addToCart(reward);
  };
  
  if (loading) {
    return <PageLoading text="Loading rewards..." />;
  }
  
  if (error) {
    return (
      <div className={styles.container}>
        <div className={styles.error}>
          <h2>Unable to Load Rewards</h2>
          <p>{error}</p>
          <button onClick={() => window.location.reload()}>
            Try Again
          </button>
        </div>
      </div>
    );
  }
  
  return (
    <div className={styles.container}>
      {/* Page Header */}
      <header className={styles.header}>
        <div className={styles.headerContent}>
          <h1 className={styles.title}>Rewards Catalog</h1>
          <p className={styles.subtitle}>
            Browse {rewards.length} rewards and redeem with your points
          </p>
        </div>
        
        {/* Points Balance */}
        {user && (
          <div className={styles.pointsCard}>
            <span className={styles.pointsLabel}>Your Balance</span>
            <span className={styles.pointsValue}>
              💎 {user.pointsBalance.toLocaleString()} points
            </span>
          </div>
        )}
      </header>
      
      {/* Filters */}
      <div className={styles.filters}>
        {/* Search */}
        <div className={styles.searchWrapper}>
          <svg className={styles.searchIcon} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
            <circle cx="11" cy="11" r="8" />
            <path d="M21 21l-4.35-4.35" />
          </svg>
          <input
            type="text"
            placeholder="Search rewards..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className={styles.searchInput}
          />
        </div>
        
        {/* Category Filter */}
        <select
          value={selectedCategory}
          onChange={(e) => setSelectedCategory(e.target.value)}
          className={styles.select}
        >
          <option value="">All Categories</option>
          {categories.map((cat) => (
            <option key={cat} value={cat}>{cat}</option>
          ))}
        </select>
        
        {/* Sort */}
        <select
          value={sortBy}
          onChange={(e) => setSortBy(e.target.value as typeof sortBy)}
          className={styles.select}
        >
          <option value="name">Sort by Name</option>
          <option value="points-asc">Points: Low to High</option>
          <option value="points-desc">Points: High to Low</option>
        </select>
      </div>
      
      {/* Results Count */}
      {(searchQuery || selectedCategory) && (
        <p className={styles.resultsCount}>
          Showing {filteredRewards.length} of {rewards.length} rewards
        </p>
      )}
      
      {/* Rewards Grid */}
      {filteredRewards.length === 0 ? (
        <div className={styles.empty}>
          <span className={styles.emptyIcon}>🔍</span>
          <h3>No rewards found</h3>
          <p>Try adjusting your search or filters</p>
        </div>
      ) : (
        <div className={styles.grid}>
          {filteredRewards.map((reward) => (
            <RewardCard
              key={reward.id}
              reward={reward}
              userPoints={user?.pointsBalance ?? 0}
              onAddToCart={handleAddToCart}
            />
          ))}
        </div>
      )}
    </div>
  );
}

export default RewardsPage;
