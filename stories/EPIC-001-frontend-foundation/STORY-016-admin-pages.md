# STORY-016: Create Admin Pages

**Module:** React (320)  
**Date Range:** 2/12 - 2/23  
**Story Points:** 8

---

## What You're Building

The admin section of the platform with dashboard, and management pages for rewards, orders, and users. This is a substantial story covering multiple admin pages.

---

## Deliverables

| File | Purpose |
|------|---------|
| `pages/Admin/Dashboard/AdminDashboard.tsx` | Admin overview with stats |
| `pages/Admin/ManageRewards/ManageRewards.tsx` | CRUD for rewards |
| `pages/Admin/ManageOrders/ManageOrders.tsx` | Order status management |
| `pages/Admin/ManageUsers/ManageUsers.tsx` | User management |

---

## What They Should Look Like

### Admin Dashboard
```
┌─────────────────────────────────────────────────────────────────────┐
│  [Header]                                                           │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│  Admin Dashboard                                                    │
│  ═══════════════════════════════════════════════════════════════   │
│                                                                     │
│  Quick Stats:                                                       │
│  ┌──────────────┐ ┌──────────────┐ ┌──────────────┐ ┌────────────┐ │
│  │ 👥 156       │ │ 🎁 42        │ │ 📦 28        │ │ ⏳ 5       │ │
│  │ Total Users  │ │ Active       │ │ Orders This  │ │ Pending    │ │
│  │              │ │ Rewards      │ │ Month        │ │ Approval   │ │
│  └──────────────┘ └──────────────┘ └──────────────┘ └────────────┘ │
│                                                                     │
│  Quick Actions:                                                     │
│  [Manage Rewards]  [Manage Orders]  [Manage Users]                 │
│                                                                     │
│  Recent Pending Orders:                                             │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │ ORD-1240 │ John Smith  │ 3 items │ 1,500 pts │ [Approve]    │   │
│  │ ORD-1241 │ Jane Doe    │ 1 item  │ 800 pts   │ [Approve]    │   │
│  └─────────────────────────────────────────────────────────────┘   │
│                                                                     │
├─────────────────────────────────────────────────────────────────────┤
│  [Footer]                                                           │
└─────────────────────────────────────────────────────────────────────┘
```

### Manage Rewards
```
┌─────────────────────────────────────────────────────────────────────┐
│  Manage Rewards                              [+ Add New Reward]     │
│  ═══════════════════════════════════════════════════════════════   │
│                                                                     │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │ Name         │ Category │ Points │ Stock │ Status │ Actions │   │
│  ├──────────────┼──────────┼────────┼───────┼────────┼─────────┤   │
│  │ Amazon $25   │ Gift Card│ 500    │ 50    │ Active │ [Edit]  │   │
│  │ Headphones   │ Electron.│ 1,200  │ 10    │ Active │ [Edit]  │   │
│  │ Coffee Mug   │ Merch    │ 150    │ 0     │ Inactive│ [Edit] │   │
│  └──────────────┴──────────┴────────┴───────┴────────┴─────────┘   │
└─────────────────────────────────────────────────────────────────────┘
```

### Manage Orders
```
┌─────────────────────────────────────────────────────────────────────┐
│  Manage Orders                                                      │
│  ═══════════════════════════════════════════════════════════════   │
│                                                                     │
│  Filter: [All] [Pending] [Approved] [Shipped] [Delivered]          │
│                                                                     │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │ Order # │ User        │ Items │ Points │ Status │ Actions   │   │
│  ├─────────┼─────────────┼───────┼────────┼────────┼───────────┤   │
│  │ 1240    │ John Smith  │ 3     │ 1,500  │ Pending│ [▼ Update]│   │
│  │ 1239    │ Jane Doe    │ 1     │ 800    │ Shipped│ [▼ Update]│   │
│  └─────────┴─────────────┴───────┴────────┴────────┴───────────┘   │
└─────────────────────────────────────────────────────────────────────┘
```

### Manage Users
```
┌─────────────────────────────────────────────────────────────────────┐
│  Manage Users                                   🔍 [Search users]   │
│  ═══════════════════════════════════════════════════════════════   │
│                                                                     │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │ Name        │ Email         │ Points │ Role   │ Actions     │   │
│  ├─────────────┼───────────────┼────────┼────────┼─────────────┤   │
│  │ John Smith  │ john@co.com   │ 5,000  │Employee│ [Award Pts] │   │
│  │ Jane Doe    │ jane@co.com   │ 2,500  │Employee│ [Award Pts] │   │
│  │ Admin User  │ admin@co.com  │ 0      │ Admin  │ [Award Pts] │   │
│  └─────────────┴───────────────┴────────┴────────┴─────────────┘   │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Acceptance Criteria

```gherkin
Given I am logged in as an admin
When I navigate to /admin
Then I should see the admin dashboard with stats

Given I am on Manage Rewards
When I click "Add New Reward"
Then a modal should open to create a reward
And on submit, the reward should be added to the list

Given I am on Manage Orders
When I change an order status
Then the order status should update
And a toast should confirm the change

Given I am on Manage Users
When I award points to a user
Then their balance should increase
And the action should be logged
```

---

## Your Task

### Step 1: Admin Dashboard

**File:** `pages/Admin/Dashboard/AdminDashboard.tsx`

```tsx
import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { orderService, userService, rewardService } from '@/services';
import { Order, User, Reward } from '@/types';
import { Button, Card, Loading } from '@/components/common';
import { formatPoints } from '@/utils';
import styles from './AdminDashboard.module.css';

interface DashboardStats {
  totalUsers: number;
  activeRewards: number;
  ordersThisMonth: number;
  pendingOrders: number;
}

export function AdminDashboard() {
  const [stats, setStats] = useState<DashboardStats | null>(null);
  const [pendingOrders, setPendingOrders] = useState<Order[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  
  useEffect(() => {
    async function loadDashboard() {
      try {
        // Fetch data for stats
        const [users, rewards, orders] = await Promise.all([
          userService.getUsers(),
          rewardService.getRewards(),
          orderService.getAllOrders(),
        ]);
        
        // Calculate stats
        const pending = orders.filter((o) => o.status === 'PENDING');
        const thisMonth = orders.filter((o) => {
          const orderDate = new Date(o.createdAt);
          const now = new Date();
          return orderDate.getMonth() === now.getMonth() &&
                 orderDate.getFullYear() === now.getFullYear();
        });
        
        setStats({
          totalUsers: users.length,
          activeRewards: rewards.filter((r) => r.isActive).length,
          ordersThisMonth: thisMonth.length,
          pendingOrders: pending.length,
        });
        
        setPendingOrders(pending.slice(0, 5)); // Show first 5
      } catch (error) {
        console.error('Failed to load dashboard:', error);
      } finally {
        setIsLoading(false);
      }
    }
    
    loadDashboard();
  }, []);
  
  if (isLoading) {
    return <Loading fullScreen message="Loading dashboard..." />;
  }
  
  return (
    <div className={styles.container}>
      <h1 className={styles.title}>Admin Dashboard</h1>
      
      {/* Stats Cards */}
      <div className={styles.statsGrid}>
        <Card className={styles.statCard}>
          <span className={styles.statIcon}>👥</span>
          <span className={styles.statValue}>{stats?.totalUsers || 0}</span>
          <span className={styles.statLabel}>Total Users</span>
        </Card>
        
        <Card className={styles.statCard}>
          <span className={styles.statIcon}>🎁</span>
          <span className={styles.statValue}>{stats?.activeRewards || 0}</span>
          <span className={styles.statLabel}>Active Rewards</span>
        </Card>
        
        <Card className={styles.statCard}>
          <span className={styles.statIcon}>📦</span>
          <span className={styles.statValue}>{stats?.ordersThisMonth || 0}</span>
          <span className={styles.statLabel}>Orders This Month</span>
        </Card>
        
        <Card className={styles.statCard}>
          <span className={styles.statIcon}>⏳</span>
          <span className={styles.statValue}>{stats?.pendingOrders || 0}</span>
          <span className={styles.statLabel}>Pending Approval</span>
        </Card>
      </div>
      
      {/* Quick Actions */}
      <div className={styles.quickActions}>
        <h2>Quick Actions</h2>
        <div className={styles.actionButtons}>
          <Link to="/admin/rewards">
            <Button>Manage Rewards</Button>
          </Link>
          <Link to="/admin/orders">
            <Button>Manage Orders</Button>
          </Link>
          <Link to="/admin/users">
            <Button>Manage Users</Button>
          </Link>
        </div>
      </div>
      
      {/* Recent Pending Orders */}
      {pendingOrders.length > 0 && (
        <Card className={styles.pendingCard}>
          <h2>Recent Pending Orders</h2>
          <div className={styles.pendingList}>
            {pendingOrders.map((order) => (
              <div key={order.id} className={styles.pendingItem}>
                <span>ORD-{order.id}</span>
                <span>{order.items.length} items</span>
                <span>{formatPoints(order.totalPoints)}</span>
                <Link to="/admin/orders">
                  <Button size="sm">Review</Button>
                </Link>
              </div>
            ))}
          </div>
        </Card>
      )}
    </div>
  );
}
```

### Step 2: Manage Rewards Page

**File:** `pages/Admin/ManageRewards/ManageRewards.tsx`

```tsx
import { useState, useEffect } from 'react';
import { Reward } from '@/types';
import { rewardService } from '@/services';
import { useToast } from '@/context';
import { Button, Card, Table, Modal, Input } from '@/components/common';
import { formatPoints } from '@/utils';
import styles from './ManageRewards.module.css';

export function ManageRewards() {
  const { showToast } = useToast();
  
  const [rewards, setRewards] = useState<Reward[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [editingReward, setEditingReward] = useState<Reward | null>(null);
  
  // Form state
  const [formData, setFormData] = useState({
    name: '',
    description: '',
    pointCost: 0,
    quantity: 0,
    category: '',
    imageUrl: '',
    isActive: true,
  });
  
  useEffect(() => {
    loadRewards();
  }, []);
  
  const loadRewards = async () => {
    try {
      const data = await rewardService.getRewards();
      setRewards(data);
    } catch (error) {
      showToast('Failed to load rewards', 'error');
    } finally {
      setIsLoading(false);
    }
  };
  
  const handleOpenCreate = () => {
    setEditingReward(null);
    setFormData({
      name: '',
      description: '',
      pointCost: 0,
      quantity: 0,
      category: '',
      imageUrl: '',
      isActive: true,
    });
    setShowModal(true);
  };
  
  const handleOpenEdit = (reward: Reward) => {
    setEditingReward(reward);
    setFormData({
      name: reward.name,
      description: reward.description,
      pointCost: reward.pointCost,
      quantity: reward.quantity,
      category: reward.category,
      imageUrl: reward.imageUrl,
      isActive: reward.isActive,
    });
    setShowModal(true);
  };
  
  const handleSubmit = async () => {
    try {
      if (editingReward) {
        await rewardService.updateReward(editingReward.id, formData);
        showToast('Reward updated', 'success');
      } else {
        await rewardService.createReward(formData);
        showToast('Reward created', 'success');
      }
      setShowModal(false);
      loadRewards();
    } catch (error) {
      showToast('Failed to save reward', 'error');
    }
  };
  
  const columns = [
    { key: 'name', header: 'Name', render: (r: Reward) => r.name },
    { key: 'category', header: 'Category', render: (r: Reward) => r.category },
    { key: 'points', header: 'Points', render: (r: Reward) => formatPoints(r.pointCost) },
    { key: 'stock', header: 'Stock', render: (r: Reward) => r.quantity },
    { 
      key: 'status', 
      header: 'Status', 
      render: (r: Reward) => (
        <span className={r.isActive ? styles.active : styles.inactive}>
          {r.isActive ? 'Active' : 'Inactive'}
        </span>
      )
    },
    {
      key: 'actions',
      header: 'Actions',
      render: (r: Reward) => (
        <Button size="sm" onClick={() => handleOpenEdit(r)}>Edit</Button>
      ),
    },
  ];
  
  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h1>Manage Rewards</h1>
        <Button onClick={handleOpenCreate}>+ Add New Reward</Button>
      </div>
      
      <Table
        columns={columns}
        data={rewards}
        keyExtractor={(r) => r.id}
        emptyMessage="No rewards found"
      />
      
      {/* Create/Edit Modal */}
      <Modal
        isOpen={showModal}
        onClose={() => setShowModal(false)}
        title={editingReward ? 'Edit Reward' : 'Add New Reward'}
        footer={
          <>
            <Button variant="secondary" onClick={() => setShowModal(false)}>
              Cancel
            </Button>
            <Button onClick={handleSubmit}>
              {editingReward ? 'Update' : 'Create'}
            </Button>
          </>
        }
      >
        {/* TODO: Form fields for reward */}
        <div className={styles.form}>
          <Input
            label="Name"
            value={formData.name}
            onChange={(e) => setFormData({ ...formData, name: e.target.value })}
            required
          />
          <Input
            label="Description"
            value={formData.description}
            onChange={(e) => setFormData({ ...formData, description: e.target.value })}
          />
          <Input
            label="Point Cost"
            type="number"
            value={formData.pointCost.toString()}
            onChange={(e) => setFormData({ ...formData, pointCost: parseInt(e.target.value) || 0 })}
            required
          />
          <Input
            label="Quantity"
            type="number"
            value={formData.quantity.toString()}
            onChange={(e) => setFormData({ ...formData, quantity: parseInt(e.target.value) || 0 })}
            required
          />
          <Input
            label="Category"
            value={formData.category}
            onChange={(e) => setFormData({ ...formData, category: e.target.value })}
          />
          <Input
            label="Image URL"
            value={formData.imageUrl}
            onChange={(e) => setFormData({ ...formData, imageUrl: e.target.value })}
          />
        </div>
      </Modal>
    </div>
  );
}
```

### Step 3: Manage Orders Page

**File:** `pages/Admin/ManageOrders/ManageOrders.tsx`

```tsx
import { useState, useEffect } from 'react';
import { Order, OrderStatus } from '@/types';
import { orderService } from '@/services';
import { useToast } from '@/context';
import { Button, Table } from '@/components/common';
import { formatPoints, formatDate, formatStatus } from '@/utils';
import styles from './ManageOrders.module.css';

const STATUS_OPTIONS: OrderStatus[] = ['PENDING', 'APPROVED', 'SHIPPED', 'DELIVERED', 'CANCELLED'];

export function ManageOrders() {
  const { showToast } = useToast();
  
  const [orders, setOrders] = useState<Order[]>([]);
  const [filter, setFilter] = useState<OrderStatus | 'ALL'>('ALL');
  const [isLoading, setIsLoading] = useState(true);
  
  useEffect(() => {
    loadOrders();
  }, []);
  
  const loadOrders = async () => {
    try {
      const data = await orderService.getAllOrders();
      setOrders(data);
    } catch (error) {
      showToast('Failed to load orders', 'error');
    } finally {
      setIsLoading(false);
    }
  };
  
  const handleStatusChange = async (orderId: number, newStatus: OrderStatus) => {
    try {
      await orderService.updateOrderStatus(orderId, newStatus);
      showToast(`Order status updated to ${formatStatus(newStatus)}`, 'success');
      loadOrders();
    } catch (error) {
      showToast('Failed to update order status', 'error');
    }
  };
  
  const filteredOrders = filter === 'ALL' 
    ? orders 
    : orders.filter((o) => o.status === filter);
  
  const columns = [
    { key: 'id', header: 'Order #', render: (o: Order) => `ORD-${o.id}` },
    { key: 'date', header: 'Date', render: (o: Order) => formatDate(o.createdAt) },
    { key: 'items', header: 'Items', render: (o: Order) => o.items.length },
    { key: 'total', header: 'Total', render: (o: Order) => formatPoints(o.totalPoints) },
    { 
      key: 'status', 
      header: 'Status', 
      render: (o: Order) => (
        <span className={styles[`status${o.status}`]}>
          {formatStatus(o.status)}
        </span>
      )
    },
    {
      key: 'actions',
      header: 'Actions',
      render: (o: Order) => (
        <select
          value={o.status}
          onChange={(e) => handleStatusChange(o.id, e.target.value as OrderStatus)}
          className={styles.statusSelect}
        >
          {STATUS_OPTIONS.map((status) => (
            <option key={status} value={status}>
              {formatStatus(status)}
            </option>
          ))}
        </select>
      ),
    },
  ];
  
  return (
    <div className={styles.container}>
      <h1>Manage Orders</h1>
      
      {/* Filter buttons */}
      <div className={styles.filters}>
        <Button 
          variant={filter === 'ALL' ? 'primary' : 'secondary'}
          onClick={() => setFilter('ALL')}
          size="sm"
        >
          All
        </Button>
        {STATUS_OPTIONS.map((status) => (
          <Button
            key={status}
            variant={filter === status ? 'primary' : 'secondary'}
            onClick={() => setFilter(status)}
            size="sm"
          >
            {formatStatus(status)}
          </Button>
        ))}
      </div>
      
      <Table
        columns={columns}
        data={filteredOrders}
        keyExtractor={(o) => o.id}
        emptyMessage="No orders found"
      />
    </div>
  );
}
```

### Step 4: Manage Users Page

**File:** `pages/Admin/ManageUsers/ManageUsers.tsx`

```tsx
import { useState, useEffect } from 'react';
import { User } from '@/types';
import { userService } from '@/services';
import { useToast } from '@/context';
import { Button, Input, Table, Modal } from '@/components/common';
import { formatPoints } from '@/utils';
import styles from './ManageUsers.module.css';

export function ManageUsers() {
  const { showToast } = useToast();
  
  const [users, setUsers] = useState<User[]>([]);
  const [search, setSearch] = useState('');
  const [isLoading, setIsLoading] = useState(true);
  
  // Award points modal state
  const [showAwardModal, setShowAwardModal] = useState(false);
  const [selectedUser, setSelectedUser] = useState<User | null>(null);
  const [awardAmount, setAwardAmount] = useState(0);
  const [awardReason, setAwardReason] = useState('');
  
  useEffect(() => {
    loadUsers();
  }, []);
  
  const loadUsers = async () => {
    try {
      const data = await userService.getUsers();
      setUsers(data);
    } catch (error) {
      showToast('Failed to load users', 'error');
    } finally {
      setIsLoading(false);
    }
  };
  
  const handleOpenAward = (user: User) => {
    setSelectedUser(user);
    setAwardAmount(0);
    setAwardReason('');
    setShowAwardModal(true);
  };
  
  const handleAwardPoints = async () => {
    if (!selectedUser || awardAmount === 0) return;
    
    try {
      await userService.awardPoints({
        userId: selectedUser.id,
        points: awardAmount,
        reason: awardReason || 'Admin award',
      });
      showToast(`Awarded ${formatPoints(awardAmount)} to ${selectedUser.firstName}`, 'success');
      setShowAwardModal(false);
      loadUsers();
    } catch (error) {
      showToast('Failed to award points', 'error');
    }
  };
  
  const filteredUsers = users.filter((u) =>
    `${u.firstName} ${u.lastName} ${u.email}`
      .toLowerCase()
      .includes(search.toLowerCase())
  );
  
  const columns = [
    { 
      key: 'name', 
      header: 'Name', 
      render: (u: User) => `${u.firstName} ${u.lastName}` 
    },
    { key: 'email', header: 'Email', render: (u: User) => u.email },
    { key: 'points', header: 'Points', render: (u: User) => formatPoints(u.pointsBalance) },
    { key: 'role', header: 'Role', render: (u: User) => u.role },
    {
      key: 'actions',
      header: 'Actions',
      render: (u: User) => (
        <Button size="sm" onClick={() => handleOpenAward(u)}>
          Award Points
        </Button>
      ),
    },
  ];
  
  return (
    <div className={styles.container}>
      <div className={styles.header}>
        <h1>Manage Users</h1>
        <Input
          placeholder="Search users..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          className={styles.search}
        />
      </div>
      
      <Table
        columns={columns}
        data={filteredUsers}
        keyExtractor={(u) => u.id}
        emptyMessage="No users found"
      />
      
      {/* Award Points Modal */}
      <Modal
        isOpen={showAwardModal}
        onClose={() => setShowAwardModal(false)}
        title={`Award Points to ${selectedUser?.firstName || ''}`}
        footer={
          <>
            <Button variant="secondary" onClick={() => setShowAwardModal(false)}>
              Cancel
            </Button>
            <Button onClick={handleAwardPoints}>
              Award Points
            </Button>
          </>
        }
      >
        <div className={styles.awardForm}>
          <p>
            Current balance: {formatPoints(selectedUser?.pointsBalance || 0)}
          </p>
          <Input
            label="Points to Award"
            type="number"
            value={awardAmount.toString()}
            onChange={(e) => setAwardAmount(parseInt(e.target.value) || 0)}
          />
          <p className={styles.hint}>
            Use negative values to deduct points
          </p>
          <Input
            label="Reason"
            value={awardReason}
            onChange={(e) => setAwardReason(e.target.value)}
            placeholder="e.g., Project completion bonus"
          />
        </div>
      </Modal>
    </div>
  );
}
```

---

## Verification

- [ ] Admin dashboard shows stats (users, rewards, orders)
- [ ] Quick action buttons navigate to management pages
- [ ] Manage Rewards shows all rewards in table
- [ ] Can create new reward via modal
- [ ] Can edit existing reward via modal
- [ ] Manage Orders shows all orders
- [ ] Can filter orders by status
- [ ] Can change order status via dropdown
- [ ] Manage Users shows all users
- [ ] Can search users
- [ ] Can award points via modal

---

## Learning Objectives

After completing this story, you should understand:
- [ ] Admin dashboard patterns
- [ ] CRUD operations with React
- [ ] Table components with custom renders
- [ ] Modal forms for create/edit
- [ ] Dropdown status changes
- [ ] Promise.all for parallel data fetching
