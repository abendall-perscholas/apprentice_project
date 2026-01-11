# STORY-015: Create Profile Page

**Module:** React (320)  
**Date Range:** 2/12 - 2/23  
**Story Points:** 3

---

## What You're Building

The user profile page where employees view their account information, points balance, and can update their profile.

---

## Deliverables

| File | Purpose |
|------|---------|
| `pages/Profile/ProfilePage.tsx` | User profile page |
| `pages/Profile/ProfilePage.module.css` | Profile page styles |
| `pages/Profile/index.ts` | Barrel export |

---

## What It Should Look Like

```
┌─────────────────────────────────────────────────────────────────────┐
│  [Header]                                                           │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│  ┌───────────────────────────────────────────────────────────────┐ │
│  │  👤                                                           │ │
│  │  John Smith                                                   │ │
│  │  john.smith@company.com                                       │ │
│  │  Employee since Jan 2024                                      │ │
│  │                                                               │ │
│  │  ┌─────────────────────┐  ┌─────────────────────┐            │ │
│  │  │  💰 5,000 pts       │  │  📦 12 orders       │            │ │
│  │  │  Current Balance    │  │  Lifetime Orders    │            │ │
│  │  └─────────────────────┘  └─────────────────────┘            │ │
│  └───────────────────────────────────────────────────────────────┘ │
│                                                                     │
│  ┌───────────────────────────────────────────────────────────────┐ │
│  │  Edit Profile                                                 │ │
│  │  ─────────────────────────────────────────────────────────    │ │
│  │                                                               │ │
│  │  First Name            Last Name                              │ │
│  │  ┌─────────────────┐   ┌─────────────────┐                   │ │
│  │  │ John            │   │ Smith           │                   │ │
│  │  └─────────────────┘   └─────────────────┘                   │ │
│  │                                                               │ │
│  │  Email (cannot be changed)                                    │ │
│  │  ┌──────────────────────────────────────────┐                │ │
│  │  │ john.smith@company.com (disabled)        │                │ │
│  │  └──────────────────────────────────────────┘                │ │
│  │                                                               │ │
│  │  [Save Changes]                                               │ │
│  └───────────────────────────────────────────────────────────────┘ │
│                                                                     │
│  ┌───────────────────────────────────────────────────────────────┐ │
│  │  Points History                                               │ │
│  │  ─────────────────────────────────────────────────────────    │ │
│  │  Jan 10 │ Order #1234          │ -2,500 pts                  │ │
│  │  Jan 8  │ Recognition Award    │ +500 pts                    │ │
│  │  Jan 5  │ Project Completion   │ +1,000 pts                  │ │
│  │  Jan 1  │ Welcome Bonus        │ +200 pts                    │ │
│  └───────────────────────────────────────────────────────────────┘ │
│                                                                     │
├─────────────────────────────────────────────────────────────────────┤
│  [Footer]                                                           │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Acceptance Criteria

```gherkin
Given I navigate to my profile
When the page loads
Then I should see my name, email, and account info
And I should see my current points balance
And I should see my lifetime order count

Given I edit my first or last name
When I click Save Changes
Then my profile should be updated
And I should see a success message

Given I view points history
When the section loads
Then I should see my recent points transactions
And positive points should be green
And negative points should be red
```

---

## Your Task

**File:** `pages/Profile/ProfilePage.tsx`

```tsx
import { useState, useEffect } from 'react';
import { useAuth, useToast } from '@/context';
import { userService, orderService } from '@/services';
import { PointsLedger } from '@/types';
import { Button, Input, Card, Loading } from '@/components/common';
import { formatPoints, formatDate } from '@/utils';
import styles from './ProfilePage.module.css';

export function ProfilePage() {
  const { user } = useAuth();
  const { showToast } = useToast();
  
  // Profile form state
  const [firstName, setFirstName] = useState(user?.firstName || '');
  const [lastName, setLastName] = useState(user?.lastName || '');
  const [isSaving, setIsSaving] = useState(false);
  
  // Stats
  const [orderCount, setOrderCount] = useState(0);
  const [pointsHistory, setPointsHistory] = useState<PointsLedger[]>([]);
  const [isLoadingStats, setIsLoadingStats] = useState(true);
  
  // Load stats on mount
  useEffect(() => {
    async function loadStats() {
      try {
        // Fetch order count
        const orders = await orderService.getMyOrders();
        setOrderCount(orders.length);
        
        // TODO: Fetch points history if API supports it
        // For now, we'll leave it empty or mock it
        setPointsHistory([]);
      } catch (err) {
        console.error('Failed to load stats:', err);
      } finally {
        setIsLoadingStats(false);
      }
    }
    
    loadStats();
  }, []);
  
  // Update form when user changes
  useEffect(() => {
    if (user) {
      setFirstName(user.firstName);
      setLastName(user.lastName);
    }
  }, [user]);
  
  const handleSaveProfile = async () => {
    if (!firstName.trim() || !lastName.trim()) {
      showToast('First name and last name are required', 'error');
      return;
    }
    
    setIsSaving(true);
    
    try {
      await userService.updateProfile({ firstName, lastName });
      showToast('Profile updated successfully', 'success');
      // Note: You may need to refresh the user in AuthContext
    } catch (error) {
      showToast(
        error instanceof Error ? error.message : 'Failed to update profile',
        'error'
      );
    } finally {
      setIsSaving(false);
    }
  };
  
  if (!user) {
    return <Loading fullScreen message="Loading profile..." />;
  }
  
  return (
    <div className={styles.container}>
      {/* Profile Header Card */}
      <Card className={styles.headerCard}>
        <div className={styles.avatar}>
          <span className={styles.avatarIcon}>👤</span>
        </div>
        
        <div className={styles.userInfo}>
          <h1 className={styles.userName}>
            {user.firstName} {user.lastName}
          </h1>
          <p className={styles.userEmail}>{user.email}</p>
          <p className={styles.userSince}>
            {user.role === 'ADMIN' ? 'Administrator' : 'Employee'}
          </p>
        </div>
        
        {/* Stats */}
        <div className={styles.stats}>
          <div className={styles.statCard}>
            <span className={styles.statIcon}>💰</span>
            <span className={styles.statValue}>
              {formatPoints(user.pointsBalance)}
            </span>
            <span className={styles.statLabel}>Current Balance</span>
          </div>
          
          <div className={styles.statCard}>
            <span className={styles.statIcon}>📦</span>
            <span className={styles.statValue}>
              {isLoadingStats ? '...' : orderCount}
            </span>
            <span className={styles.statLabel}>Lifetime Orders</span>
          </div>
        </div>
      </Card>
      
      {/* Edit Profile Form */}
      <Card className={styles.formCard}>
        <h2 className={styles.sectionTitle}>Edit Profile</h2>
        
        <div className={styles.formRow}>
          <Input
            label="First Name"
            value={firstName}
            onChange={(e) => setFirstName(e.target.value)}
            required
          />
          <Input
            label="Last Name"
            value={lastName}
            onChange={(e) => setLastName(e.target.value)}
            required
          />
        </div>
        
        <Input
          label="Email"
          value={user.email}
          disabled
        />
        <p className={styles.hint}>Email cannot be changed</p>
        
        <Button 
          onClick={handleSaveProfile}
          loading={isSaving}
        >
          Save Changes
        </Button>
      </Card>
      
      {/* Points History */}
      <Card className={styles.historyCard}>
        <h2 className={styles.sectionTitle}>Points History</h2>
        
        {pointsHistory.length === 0 ? (
          <p className={styles.emptyHistory}>
            Points history will appear here as you earn and spend points.
          </p>
        ) : (
          <div className={styles.historyList}>
            {pointsHistory.map((entry) => (
              <div key={entry.id} className={styles.historyItem}>
                <span className={styles.historyDate}>
                  {formatDate(entry.createdAt)}
                </span>
                <span className={styles.historyReason}>
                  {entry.reason}
                </span>
                <span 
                  className={`
                    ${styles.historyPoints}
                    ${entry.pointsChange > 0 ? styles.positive : styles.negative}
                  `}
                >
                  {entry.pointsChange > 0 ? '+' : ''}
                  {formatPoints(entry.pointsChange)}
                </span>
              </div>
            ))}
          </div>
        )}
      </Card>
    </div>
  );
}
```

**File:** `pages/Profile/ProfilePage.module.css`

```css
.container {
  max-width: 800px;
  margin: 0 auto;
  padding: var(--spacing-lg);
  display: flex;
  flex-direction: column;
  gap: var(--spacing-lg);
}

/* Header Card */
.headerCard {
  text-align: center;
  padding: var(--spacing-xl);
}

.avatar {
  width: 80px;
  height: 80px;
  margin: 0 auto var(--spacing-md);
  background: var(--color-gray-100);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatarIcon {
  font-size: 2.5rem;
}

.userName {
  margin: 0;
  font-size: var(--font-size-2xl);
}

.userEmail {
  color: var(--color-gray-600);
  margin: var(--spacing-xs) 0;
}

.userSince {
  color: var(--color-gray-500);
  font-size: var(--font-size-sm);
  margin: 0;
}

/* Stats */
.stats {
  display: flex;
  justify-content: center;
  gap: var(--spacing-lg);
  margin-top: var(--spacing-lg);
}

.statCard {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: var(--spacing-md);
  background: var(--color-gray-50);
  border-radius: var(--border-radius);
  min-width: 150px;
}

.statIcon {
  font-size: 1.5rem;
  margin-bottom: var(--spacing-xs);
}

.statValue {
  font-size: var(--font-size-xl);
  font-weight: 600;
}

.statLabel {
  font-size: var(--font-size-sm);
  color: var(--color-gray-500);
}

/* Form */
.formCard {
  padding: var(--spacing-lg);
}

.sectionTitle {
  margin: 0 0 var(--spacing-md);
}

.formRow {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-md);
}

.hint {
  font-size: var(--font-size-sm);
  color: var(--color-gray-500);
  margin: var(--spacing-xs) 0 var(--spacing-md);
}

/* History */
.historyCard {
  padding: var(--spacing-lg);
}

.emptyHistory {
  color: var(--color-gray-500);
  text-align: center;
  padding: var(--spacing-lg);
}

.historyList {
  display: flex;
  flex-direction: column;
}

.historyItem {
  display: grid;
  grid-template-columns: 100px 1fr auto;
  gap: var(--spacing-md);
  padding: var(--spacing-sm) 0;
  border-bottom: 1px solid var(--color-gray-100);
}

.historyItem:last-child {
  border-bottom: none;
}

.historyDate {
  color: var(--color-gray-500);
  font-size: var(--font-size-sm);
}

.historyReason {
  /* Reason text */
}

.historyPoints {
  font-weight: 500;
}

.positive {
  color: var(--color-success);
}

.negative {
  color: var(--color-error);
}
```

---

## Verification

- [ ] Profile page displays user info correctly
- [ ] Points balance shows formatted points
- [ ] Order count displays correctly
- [ ] Name fields can be edited
- [ ] Save button updates profile
- [ ] Success toast appears after save
- [ ] Email field is disabled

---

## Learning Objectives

After completing this story, you should understand:
- [ ] Form state initialization from props
- [ ] useEffect for loading additional data
- [ ] Disabled form fields
- [ ] Conditional styling for positive/negative values
- [ ] Stats cards and profile layouts
