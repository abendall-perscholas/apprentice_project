# STORY-012: Create HomePage and RewardsPage

**Module:** React (320)  
**Date Range:** 2/12 - 2/23  
**Story Points:** 8

---

## What You're Building

The two main public-facing pages: a home page with hero section and featured rewards, and the rewards catalog page where users browse and filter all available rewards.

---

## Deliverables

| File | Purpose |
|------|---------|
| `pages/Home/HomePage.tsx` | Landing page with hero and features |
| `pages/Home/HomePage.module.css` | Home page styles |
| `pages/Rewards/RewardsPage.tsx` | Rewards catalog with filters |
| `pages/Rewards/RewardsPage.module.css` | Rewards page styles |
| `components/rewards/RewardCard/RewardCard.tsx` | Individual reward card |
| `components/rewards/RewardCard/RewardCard.module.css` | Reward card styles |

---

## What They Should Look Like

### Home Page
```
┌─────────────────────────────────────────────────────────────────────┐
│  [Header]                                                           │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │                      HERO SECTION                            │   │
│  │                                                              │   │
│  │     🏆 Earn Points. Get Rewards.                            │   │
│  │                                                              │   │
│  │     Recognize your achievements and redeem                   │   │
│  │     amazing rewards from our catalog.                        │   │
│  │                                                              │   │
│  │     [Browse Rewards]    [Learn More]                        │   │
│  └─────────────────────────────────────────────────────────────┘   │
│                                                                     │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │                   HOW IT WORKS                               │   │
│  │                                                              │   │
│  │  ┌─────────┐    ┌─────────┐    ┌─────────┐                  │   │
│  │  │ 1. Earn │    │ 2. Shop │    │ 3. Enjoy│                  │   │
│  │  │ Points  │    │ Rewards │    │ Rewards │                  │   │
│  │  └─────────┘    └─────────┘    └─────────┘                  │   │
│  └─────────────────────────────────────────────────────────────┘   │
│                                                                     │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │                  FEATURED REWARDS                            │   │
│  │                                                              │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐    │   │
│  │  │ [Image]  │  │ [Image]  │  │ [Image]  │  │ [Image]  │    │   │
│  │  │ Gift Card│  │ Headphone│  │ Backpack │  │ Watch    │    │   │
│  │  │ 500 pts  │  │ 1200 pts │  │ 800 pts  │  │ 2000 pts │    │   │
│  │  └──────────┘  └──────────┘  └──────────┘  └──────────┘    │   │
│  │                                                              │   │
│  │                    [View All Rewards]                        │   │
│  └─────────────────────────────────────────────────────────────┘   │
│                                                                     │
├─────────────────────────────────────────────────────────────────────┤
│  [Footer]                                                           │
└─────────────────────────────────────────────────────────────────────┘
```

### Rewards Page
```
┌─────────────────────────────────────────────────────────────────────┐
│  [Header]                                                           │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│  Rewards Catalog                           🔍 [Search rewards...]   │
│  ───────────────────────────────────────────────────────────────   │
│                                                                     │
│  Categories: [All] [Electronics] [Gift Cards] [Apparel] [More]     │
│                                                                     │
│  Showing 24 rewards                        Sort: [Points: Low-High] │
│                                                                     │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐              │
│  │   [Image]    │  │   [Image]    │  │   [Image]    │              │
│  │              │  │              │  │              │              │
│  │ Amazon $25   │  │ Spotify Sub  │  │ Coffee Mug   │              │
│  │ Gift Cards   │  │ Subscriptions│  │ Merchandise  │              │
│  │              │  │              │  │              │              │
│  │ 500 pts      │  │ 300 pts      │  │ 150 pts      │              │
│  │ In Stock: 50 │  │ In Stock: 20 │  │ In Stock: 100│              │
│  │              │  │              │  │              │              │
│  │ [Add to Cart]│  │ [Add to Cart]│  │ [Add to Cart]│              │
│  └──────────────┘  └──────────────┘  └──────────────┘              │
│                                                                     │
│                        [Load More]                                  │
│                                                                     │
├─────────────────────────────────────────────────────────────────────┤
│  [Footer]                                                           │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Acceptance Criteria

```gherkin
Given I visit the home page
When the page loads
Then I should see a hero section with call-to-action buttons
And I should see featured rewards (limit 4)

Given I am on the rewards page
When the page loads
Then I should see all available rewards in a grid
And each reward should show image, name, points, and stock

Given I click a category filter
When the filter is applied
Then only rewards in that category should show
And the URL should update with the filter

Given I type in the search box
When I pause typing for 300ms
Then rewards should filter to match the search term

Given I click "Add to Cart" on a reward
When I am logged in
Then the reward should be added to my cart
And I should see a success toast

Given I click "Add to Cart" on a reward
When I am NOT logged in
Then I should be redirected to login
```

---

## Your Task

### Step 1: Create RewardCard Component

**File:** `components/rewards/RewardCard/RewardCard.tsx`

```tsx
import { Reward } from '@/types';
import { useAuth, useCart } from '@/context';
import { useNavigate } from 'react-router-dom';
import { Button, Card } from '@/components/common';
import { formatPoints } from '@/utils';
import styles from './RewardCard.module.css';

interface RewardCardProps {
  reward: Reward;
}

export function RewardCard({ reward }: RewardCardProps) {
  const { isAuthenticated } = useAuth();
  const { addToCart, cart } = useCart();
  const navigate = useNavigate();
  
  // Check if already in cart
  const cartItem = cart.items.find((item) => item.reward.id === reward.id);
  const quantityInCart = cartItem?.quantity || 0;
  
  const handleAddToCart = () => {
    // TODO: If not logged in, redirect to login
    if (!isAuthenticated) {
      navigate('/login', { state: { from: { pathname: '/rewards' } } });
      return;
    }
    
    // TODO: Add to cart
    addToCart(reward);
  };
  
  const isOutOfStock = reward.quantity <= 0;
  
  return (
    <Card className={styles.card} hoverable>
      {/* TODO: Reward image */}
      <div className={styles.imageContainer}>
        <img 
          src={reward.imageUrl || '/placeholder-reward.jpg'} 
          alt={reward.name}
          className={styles.image}
        />
        {/* TODO: Category badge */}
        <span className={styles.category}>{reward.category}</span>
      </div>
      
      {/* TODO: Reward info */}
      <div className={styles.content}>
        <h3 className={styles.name}>{reward.name}</h3>
        <p className={styles.description}>{reward.description}</p>
        
        <div className={styles.footer}>
          {/* TODO: Points cost */}
          <span className={styles.points}>
            {formatPoints(reward.pointCost)}
          </span>
          
          {/* TODO: Stock info */}
          <span className={styles.stock}>
            {isOutOfStock 
              ? 'Out of Stock' 
              : `In Stock: ${reward.quantity}`}
          </span>
        </div>
        
        {/* TODO: Add to cart button */}
        <Button
          onClick={handleAddToCart}
          disabled={isOutOfStock}
          fullWidth
        >
          {quantityInCart > 0 
            ? `Add Another (${quantityInCart} in cart)` 
            : 'Add to Cart'}
        </Button>
      </div>
    </Card>
  );
}
```

### Step 2: Create RewardsPage

**File:** `pages/Rewards/RewardsPage.tsx`

```tsx
import { useState, useEffect, useMemo } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Reward } from '@/types';
import { rewardService } from '@/services';
import { RewardCard } from '@/components/rewards/RewardCard';
import { Input, Loading } from '@/components/common';
import styles from './RewardsPage.module.css';

// Categories for filtering
const CATEGORIES = ['All', 'Electronics', 'Gift Cards', 'Apparel', 'Experiences', 'Food'];

export function RewardsPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  
  // State
  const [rewards, setRewards] = useState<Reward[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  
  // Get filter values from URL
  const category = searchParams.get('category') || 'All';
  const search = searchParams.get('search') || '';
  
  // Fetch rewards on mount
  useEffect(() => {
    async function fetchRewards() {
      try {
        setIsLoading(true);
        const data = await rewardService.getRewards();
        setRewards(data);
      } catch (err) {
        setError(err instanceof Error ? err.message : 'Failed to load rewards');
      } finally {
        setIsLoading(false);
      }
    }
    
    fetchRewards();
  }, []);
  
  // Filter rewards based on category and search
  const filteredRewards = useMemo(() => {
    let result = rewards;
    
    // TODO: Filter by category
    if (category && category !== 'All') {
      result = result.filter((r) => r.category === category);
    }
    
    // TODO: Filter by search term
    if (search) {
      const searchLower = search.toLowerCase();
      result = result.filter((r) => 
        r.name.toLowerCase().includes(searchLower) ||
        r.description.toLowerCase().includes(searchLower)
      );
    }
    
    return result;
  }, [rewards, category, search]);
  
  // Update URL params when filters change
  const handleCategoryChange = (newCategory: string) => {
    setSearchParams((prev) => {
      if (newCategory === 'All') {
        prev.delete('category');
      } else {
        prev.set('category', newCategory);
      }
      return prev;
    });
  };
  
  const handleSearchChange = (value: string) => {
    setSearchParams((prev) => {
      if (value) {
        prev.set('search', value);
      } else {
        prev.delete('search');
      }
      return prev;
    });
  };
  
  // Debounced search
  const [searchInput, setSearchInput] = useState(search);
  
  useEffect(() => {
    const timer = setTimeout(() => {
      handleSearchChange(searchInput);
    }, 300);
    
    return () => clearTimeout(timer);
  }, [searchInput]);
  
  if (error) {
    return (
      <div className={styles.error}>
        <h2>Error loading rewards</h2>
        <p>{error}</p>
      </div>
    );
  }
  
  return (
    <div className={styles.container}>
      {/* TODO: Page header */}
      <header className={styles.header}>
        <h1>Rewards Catalog</h1>
        
        {/* TODO: Search input */}
        <div className={styles.search}>
          <Input
            type="text"
            placeholder="Search rewards..."
            value={searchInput}
            onChange={(e) => setSearchInput(e.target.value)}
          />
        </div>
      </header>
      
      {/* TODO: Category filters */}
      <nav className={styles.filters}>
        {CATEGORIES.map((cat) => (
          <button
            key={cat}
            className={`${styles.filterButton} ${category === cat ? styles.active : ''}`}
            onClick={() => handleCategoryChange(cat)}
          >
            {cat}
          </button>
        ))}
      </nav>
      
      {/* TODO: Results count */}
      <p className={styles.count}>
        Showing {filteredRewards.length} reward{filteredRewards.length !== 1 ? 's' : ''}
      </p>
      
      {/* TODO: Loading state */}
      {isLoading ? (
        <Loading message="Loading rewards..." />
      ) : filteredRewards.length === 0 ? (
        <div className={styles.empty}>
          <p>No rewards found matching your criteria.</p>
        </div>
      ) : (
        /* TODO: Rewards grid */
        <div className={styles.grid}>
          {filteredRewards.map((reward) => (
            <RewardCard key={reward.id} reward={reward} />
          ))}
        </div>
      )}
    </div>
  );
}
```

### Step 3: Create HomePage

**File:** `pages/Home/HomePage.tsx`

```tsx
import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { Reward } from '@/types';
import { rewardService } from '@/services';
import { useAuth } from '@/context';
import { Button, Loading } from '@/components/common';
import { RewardCard } from '@/components/rewards/RewardCard';
import { formatPoints } from '@/utils';
import styles from './HomePage.module.css';

export function HomePage() {
  const { user, isAuthenticated } = useAuth();
  const [featuredRewards, setFeaturedRewards] = useState<Reward[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  
  useEffect(() => {
    async function loadFeatured() {
      try {
        const rewards = await rewardService.getRewards();
        // Get first 4 rewards as "featured"
        setFeaturedRewards(rewards.slice(0, 4));
      } catch (err) {
        console.error('Failed to load featured rewards:', err);
      } finally {
        setIsLoading(false);
      }
    }
    
    loadFeatured();
  }, []);
  
  return (
    <div className={styles.page}>
      {/* TODO: Hero Section */}
      <section className={styles.hero}>
        <div className={styles.heroContent}>
          <h1 className={styles.heroTitle}>
            🏆 Earn Points. Get Rewards.
          </h1>
          <p className={styles.heroSubtitle}>
            Recognize your achievements and redeem amazing rewards from our catalog.
          </p>
          
          {/* TODO: Show points balance if logged in */}
          {isAuthenticated && user && (
            <p className={styles.pointsBalance}>
              Your Balance: <strong>{formatPoints(user.pointsBalance)}</strong>
            </p>
          )}
          
          <div className={styles.heroCta}>
            <Link to="/rewards">
              <Button size="lg">Browse Rewards</Button>
            </Link>
            {!isAuthenticated && (
              <Link to="/register">
                <Button variant="secondary" size="lg">Get Started</Button>
              </Link>
            )}
          </div>
        </div>
      </section>
      
      {/* TODO: How It Works Section */}
      <section className={styles.howItWorks}>
        <h2>How It Works</h2>
        <div className={styles.steps}>
          <div className={styles.step}>
            <span className={styles.stepIcon}>🎯</span>
            <h3>1. Earn Points</h3>
            <p>Complete achievements and get recognized by your manager</p>
          </div>
          <div className={styles.step}>
            <span className={styles.stepIcon}>🛒</span>
            <h3>2. Shop Rewards</h3>
            <p>Browse our catalog of gift cards, merchandise, and experiences</p>
          </div>
          <div className={styles.step}>
            <span className={styles.stepIcon}>🎉</span>
            <h3>3. Enjoy!</h3>
            <p>Redeem your points and enjoy your well-deserved rewards</p>
          </div>
        </div>
      </section>
      
      {/* TODO: Featured Rewards Section */}
      <section className={styles.featured}>
        <h2>Featured Rewards</h2>
        
        {isLoading ? (
          <Loading message="Loading featured rewards..." />
        ) : (
          <div className={styles.featuredGrid}>
            {featuredRewards.map((reward) => (
              <RewardCard key={reward.id} reward={reward} />
            ))}
          </div>
        )}
        
        <Link to="/rewards" className={styles.viewAll}>
          <Button variant="secondary">View All Rewards</Button>
        </Link>
      </section>
    </div>
  );
}
```

---

## Verification

- [ ] Home page displays hero with CTA buttons
- [ ] Home page shows user's points balance when logged in
- [ ] Home page displays 4 featured rewards
- [ ] Rewards page loads and displays all rewards in grid
- [ ] Category filter buttons work and update URL
- [ ] Search filters rewards with debounce
- [ ] "Add to Cart" works when logged in
- [ ] "Add to Cart" redirects to login when not logged in
- [ ] Loading states display while fetching

---

## Learning Objectives

After completing this story, you should understand:
- [ ] useEffect for data fetching
- [ ] useMemo for derived/filtered data
- [ ] Debouncing user input
- [ ] URL search params for filter state
- [ ] Mapping over arrays to render lists
- [ ] Conditional rendering based on state
- [ ] Responsive CSS Grid layouts
