# STORY-014: Create Orders Page

**Module:** React (320)  
**Date Range:** 2/12 - 2/23  
**Story Points:** 3

---

## What You're Building

The order history page where users view their past orders, check order status, and see order details.

---

## Deliverables

| File | Purpose |
|------|---------|
| `pages/Orders/OrdersPage.tsx` | Order history list page |
| `pages/Orders/OrdersPage.module.css` | Orders page styles |
| `pages/Orders/index.ts` | Barrel export |
| `components/common/Table/Table.tsx` | Reusable table component |

---

## What It Should Look Like

```
┌─────────────────────────────────────────────────────────────────────┐
│  [Header]                                                           │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│  Order History                                                      │
│  ═══════════════════════════════════════════════════════════════   │
│                                                                     │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │ Order #    │  Date        │  Items  │  Total    │  Status   │   │
│  ├────────────┼──────────────┼─────────┼───────────┼───────────┤   │
│  │ ORD-1234   │ Jan 5, 2026  │  3      │ 2,500 pts │ 🟢 Delivered│   │
│  │            │              │         │           │  [Details]│   │
│  ├────────────┼──────────────┼─────────┼───────────┼───────────┤   │
│  │ ORD-1235   │ Jan 8, 2026  │  1      │ 1,200 pts │ 🟡 Shipped │   │
│  │            │              │         │           │  [Details]│   │
│  ├────────────┼──────────────┼─────────┼───────────┼───────────┤   │
│  │ ORD-1236   │ Jan 10, 2026 │  2      │ 800 pts   │ 🔵 Pending │   │
│  │            │              │         │           │  [Details]│   │
│  └────────────┴──────────────┴─────────┴───────────┴───────────┘   │
│                                                                     │
├─────────────────────────────────────────────────────────────────────┤
│  [Footer]                                                           │
└─────────────────────────────────────────────────────────────────────┘
```

### Order Details Modal
```
┌────────────────────────────────────────────────────────────┐
│  Order #ORD-1234                                    [X]    │
├────────────────────────────────────────────────────────────┤
│                                                            │
│  Status: 🟢 Delivered                                      │
│                                                            │
│  Timeline:                                                 │
│  ● Ordered    ─────○ Approved   ─────○ Shipped   ─────● Delivered │
│  Jan 5, 2026       Jan 5, 2026       Jan 7, 2026      Jan 10, 2026│
│                                                            │
│  Items:                                                    │
│  ┌────────────────────────────────────────────────────┐   │
│  │ Amazon $25 Gift Card        x2         1,000 pts   │   │
│  │ Company Hoodie              x1           800 pts   │   │
│  │ Coffee Mug                  x1           150 pts   │   │
│  └────────────────────────────────────────────────────┘   │
│                                                            │
│  Total: 1,950 pts                                          │
│                                                            │
├────────────────────────────────────────────────────────────┤
│                                           [Close]          │
└────────────────────────────────────────────────────────────┘
```

---

## Acceptance Criteria

```gherkin
Given I navigate to the orders page
When the page loads
Then I should see all my orders sorted by date (newest first)
And each order should show ID, date, item count, total, and status

Given I click "Details" on an order
When the modal opens
Then I should see all items in that order
And I should see the order status timeline

Given I have no orders
When I view the orders page
Then I should see an empty state
And a link to browse rewards

Given an order status is PENDING
When I view the order
Then the status badge should be blue
And the timeline should show only "Ordered" as complete
```

---

## Your Task

### Step 1: Create Table Component

**File:** `components/common/Table/Table.tsx`

```tsx
import { ReactNode } from 'react';
import styles from './Table.module.css';

interface Column<T> {
  key: string;
  header: string;
  render: (item: T) => ReactNode;
  width?: string;
}

interface TableProps<T> {
  columns: Column<T>[];
  data: T[];
  keyExtractor: (item: T) => string | number;
  emptyMessage?: string;
}

export function Table<T>({ 
  columns, 
  data, 
  keyExtractor,
  emptyMessage = 'No data available'
}: TableProps<T>) {
  if (data.length === 0) {
    return (
      <div className={styles.empty}>
        <p>{emptyMessage}</p>
      </div>
    );
  }
  
  return (
    <div className={styles.tableContainer}>
      <table className={styles.table}>
        <thead>
          <tr>
            {columns.map((col) => (
              <th 
                key={col.key} 
                style={col.width ? { width: col.width } : undefined}
              >
                {col.header}
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {data.map((item) => (
            <tr key={keyExtractor(item)}>
              {columns.map((col) => (
                <td key={col.key}>{col.render(item)}</td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
```

### Step 2: Create Orders Page

**File:** `pages/Orders/OrdersPage.tsx`

```tsx
import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { Order, OrderStatus } from '@/types';
import { orderService } from '@/services';
import { Button, Modal, Loading, Table } from '@/components/common';
import { formatDate, formatPoints, formatStatus } from '@/utils';
import styles from './OrdersPage.module.css';

// Status badge colors
const STATUS_COLORS: Record<OrderStatus, string> = {
  PENDING: '#3B82F6',     // Blue
  APPROVED: '#8B5CF6',    // Purple
  SHIPPED: '#F59E0B',     // Yellow
  DELIVERED: '#22C55E',   // Green
  CANCELLED: '#EF4444',   // Red
};

// Status timeline steps
const STATUS_STEPS: OrderStatus[] = ['PENDING', 'APPROVED', 'SHIPPED', 'DELIVERED'];

export function OrdersPage() {
  const [orders, setOrders] = useState<Order[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [selectedOrder, setSelectedOrder] = useState<Order | null>(null);
  
  // Fetch orders on mount
  useEffect(() => {
    async function fetchOrders() {
      try {
        const data = await orderService.getMyOrders();
        // Sort by date descending
        data.sort((a, b) => 
          new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
        );
        setOrders(data);
      } catch (err) {
        setError(err instanceof Error ? err.message : 'Failed to load orders');
      } finally {
        setIsLoading(false);
      }
    }
    
    fetchOrders();
  }, []);
  
  // Get status step index for timeline
  const getStatusIndex = (status: OrderStatus): number => {
    if (status === 'CANCELLED') return -1;
    return STATUS_STEPS.indexOf(status);
  };
  
  // Table columns definition
  const columns = [
    {
      key: 'id',
      header: 'Order #',
      render: (order: Order) => <span className={styles.orderId}>ORD-{order.id}</span>,
      width: '120px',
    },
    {
      key: 'date',
      header: 'Date',
      render: (order: Order) => formatDate(order.createdAt),
      width: '140px',
    },
    {
      key: 'items',
      header: 'Items',
      render: (order: Order) => order.items.length,
      width: '80px',
    },
    {
      key: 'total',
      header: 'Total',
      render: (order: Order) => formatPoints(order.totalPoints),
      width: '120px',
    },
    {
      key: 'status',
      header: 'Status',
      render: (order: Order) => (
        <span 
          className={styles.statusBadge}
          style={{ backgroundColor: STATUS_COLORS[order.status] }}
        >
          {formatStatus(order.status)}
        </span>
      ),
      width: '120px',
    },
    {
      key: 'actions',
      header: '',
      render: (order: Order) => (
        <Button 
          variant="ghost" 
          size="sm"
          onClick={() => setSelectedOrder(order)}
        >
          Details
        </Button>
      ),
      width: '100px',
    },
  ];
  
  if (isLoading) {
    return <Loading fullScreen message="Loading orders..." />;
  }
  
  if (error) {
    return (
      <div className={styles.error}>
        <h2>Error loading orders</h2>
        <p>{error}</p>
      </div>
    );
  }
  
  return (
    <div className={styles.container}>
      <h1 className={styles.title}>Order History</h1>
      
      {orders.length === 0 ? (
        <div className={styles.empty}>
          <span className={styles.emptyIcon}>📦</span>
          <h2>No orders yet</h2>
          <p>Start browsing our rewards catalog to place your first order!</p>
          <Link to="/rewards">
            <Button>Browse Rewards</Button>
          </Link>
        </div>
      ) : (
        <Table
          columns={columns}
          data={orders}
          keyExtractor={(order) => order.id}
        />
      )}
      
      {/* Order Details Modal */}
      {selectedOrder && (
        <Modal
          isOpen={!!selectedOrder}
          onClose={() => setSelectedOrder(null)}
          title={`Order #ORD-${selectedOrder.id}`}
          size="lg"
          footer={
            <Button onClick={() => setSelectedOrder(null)}>
              Close
            </Button>
          }
        >
          {/* TODO: Status badge */}
          <div className={styles.modalStatus}>
            <span 
              className={styles.statusBadge}
              style={{ backgroundColor: STATUS_COLORS[selectedOrder.status] }}
            >
              {formatStatus(selectedOrder.status)}
            </span>
          </div>
          
          {/* TODO: Status timeline */}
          {selectedOrder.status !== 'CANCELLED' && (
            <div className={styles.timeline}>
              {STATUS_STEPS.map((step, index) => {
                const currentIndex = getStatusIndex(selectedOrder.status);
                const isComplete = index <= currentIndex;
                const isCurrent = index === currentIndex;
                
                return (
                  <div 
                    key={step}
                    className={`
                      ${styles.timelineStep}
                      ${isComplete ? styles.complete : ''}
                      ${isCurrent ? styles.current : ''}
                    `}
                  >
                    <div className={styles.timelineDot} />
                    <span className={styles.timelineLabel}>
                      {formatStatus(step)}
                    </span>
                  </div>
                );
              })}
            </div>
          )}
          
          {/* TODO: Order items */}
          <h3 className={styles.itemsTitle}>Items</h3>
          <div className={styles.orderItems}>
            {selectedOrder.items.map((item) => (
              <div key={item.id} className={styles.orderItem}>
                <span className={styles.itemName}>
                  {item.reward?.name || `Reward #${item.rewardId}`}
                </span>
                <span className={styles.itemQuantity}>x{item.quantity}</span>
                <span className={styles.itemPoints}>
                  {formatPoints(item.pointsEach * item.quantity)}
                </span>
              </div>
            ))}
          </div>
          
          {/* TODO: Total */}
          <div className={styles.orderTotal}>
            <span>Total:</span>
            <span>{formatPoints(selectedOrder.totalPoints)}</span>
          </div>
        </Modal>
      )}
    </div>
  );
}
```

---

## Verification

- [ ] Orders page displays all user orders
- [ ] Orders are sorted newest first
- [ ] Status badges show correct colors
- [ ] Clicking Details opens modal with order info
- [ ] Timeline shows correct progress for each status
- [ ] Empty state shows when no orders exist
- [ ] Order items display in modal

---

## Learning Objectives

After completing this story, you should understand:
- [ ] Generic table components with render props
- [ ] Array sorting with comparator functions
- [ ] Status timeline/stepper UI patterns
- [ ] Modal with dynamic content
- [ ] Color-coded status badges
