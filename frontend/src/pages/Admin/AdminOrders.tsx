/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * ADMIN ORDERS PAGE - Manage Pending Orders
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Lesson 320H.7: React Hooks: useEffect
 * 
 * Related Lessons:
 * - 320H.7: useEffect for data fetching with cleanup
 * - 320H.3: useState for order state and loading
 * - 320H.5: Interactive components (approve/cancel buttons)
 * - 308A.3: Async/await API calls
 * 
 * This page demonstrates:
 * 1. Admin-only data fetching
 * 2. Order status management
 * 3. Optimistic UI updates
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { Button, Card, PageLoading } from '@/components/common';
import { useToast } from '@/context';
import { orderService } from '@/services';
import type { Order, OrderStatus } from '@/types';
import { formatDateTime, formatPoints } from '@/utils';
import { useEffect, useState } from 'react';
import styles from './AdminOrders.module.css';

function getStatusClass(status: OrderStatus): string {
  switch (status) {
    case 'PENDING': return styles.statusPending;
    case 'APPROVED': return styles.statusApproved;
    case 'CANCELLED': return styles.statusCancelled;
    case 'COMPLETED': return styles.statusCompleted;
    default: return '';
  }
}

function AdminOrders() {
  const { showToast } = useToast();
  
  const [orders, setOrders] = useState<Order[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [processingId, setProcessingId] = useState<number | null>(null);
  const [filter, setFilter] = useState<OrderStatus | 'ALL'>('ALL');
  
  /**
   * Fetch orders on mount.
   * 
   * INSTRUCTOR NOTE - Cleanup Pattern (Module 320: React Lifecycle)
   * The isMounted flag prevents setting state after unmount.
   */
  useEffect(() => {
    let isMounted = true;
    
    const loadOrders = async () => {
      try {
        setLoading(true);
        const data = await orderService.getAllOrders();
        if (isMounted) {
          setOrders(data);
        }
      } catch (err) {
        if (isMounted) {
          const message = err instanceof Error ? err.message : 'Failed to load orders';
          setError(message);
          showToast(message, 'error');
        }
      } finally {
        if (isMounted) {
          setLoading(false);
        }
      }
    };
    
    loadOrders();
    
    return () => {
      isMounted = false;
    };
  }, [showToast]);
  
  /**
   * Refresh orders list (called after approve/cancel).
   */
  const fetchOrders = async () => {
    try {
      setLoading(true);
      const data = await orderService.getAllOrders();
      setOrders(data);
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Failed to load orders';
      setError(message);
      showToast(message, 'error');
    } finally {
      setLoading(false);
    }
  };
  
  const handleApprove = async (orderId: number) => {
    setProcessingId(orderId);
    try {
      await orderService.approveOrder(orderId);
      showToast('Order approved', 'success');
      fetchOrders();
    } catch (err) {
      showToast('Failed to approve order', 'error');
    } finally {
      setProcessingId(null);
    }
  };
  
  const handleCancel = async (orderId: number) => {
    setProcessingId(orderId);
    try {
      await orderService.cancelOrder(orderId);
      showToast('Order cancelled', 'success');
      fetchOrders();
    } catch (err) {
      showToast('Failed to cancel order', 'error');
    } finally {
      setProcessingId(null);
    }
  };
  
  const filteredOrders = filter === 'ALL' 
    ? orders 
    : orders.filter((o) => o.status === filter);
  
  if (loading) {
    return <PageLoading text="Loading orders..." />;
  }
  
  if (error) {
    return (
      <div className={styles.container}>
        <div className={styles.error}>
          <h2>Unable to Load Orders</h2>
          <p>{error}</p>
        </div>
      </div>
    );
  }
  
  return (
    <div className={styles.container}>
      <header className={styles.header}>
        <div>
          <h1 className={styles.title}>Manage Orders</h1>
          <p className={styles.subtitle}>
            {orders.filter((o) => o.status === 'PENDING').length} pending orders
          </p>
        </div>
      </header>
      
      {/* Filters */}
      <div className={styles.filters}>
        {(['ALL', 'PENDING', 'APPROVED', 'CANCELLED', 'COMPLETED'] as const).map((status) => (
          <button
            key={status}
            className={`${styles.filterButton} ${filter === status ? styles.active : ''}`}
            onClick={() => setFilter(status)}
          >
            {status}
          </button>
        ))}
      </div>
      
      {/* Orders List */}
      {filteredOrders.length === 0 ? (
        <div className={styles.empty}>
          <p>No {filter === 'ALL' ? '' : filter.toLowerCase()} orders found.</p>
        </div>
      ) : (
        <div className={styles.orderList}>
          {filteredOrders.map((order) => (
            <Card key={order.id} className={styles.orderCard}>
              <div className={styles.orderHeader}>
                <div className={styles.orderInfo}>
                  <span className={styles.orderId}>Order #{order.id}</span>
                  <span className={styles.orderDate}>
                    {formatDateTime(order.createdAt)}
                  </span>
                  <span className={styles.userName}>
                    by {order.userName || `User #${order.userId}`}
                  </span>
                </div>
                <div className={styles.orderMeta}>
                  <span className={`${styles.status} ${getStatusClass(order.status)}`}>
                    {order.status}
                  </span>
                  <span className={styles.orderTotal}>
                    {formatPoints(order.totalPoints)} pts
                  </span>
                </div>
              </div>
              
              <div className={styles.orderItems}>
                {order.items.map((item, i) => (
                  <span key={i} className={styles.orderItem}>
                    {item.quantity}x {item.rewardName}
                  </span>
                ))}
              </div>
              
              {order.status === 'PENDING' && (
                <div className={styles.orderActions}>
                  <Button
                    variant="primary"
                    size="sm"
                    onClick={() => handleApprove(order.id)}
                    isLoading={processingId === order.id}
                    disabled={processingId !== null}
                  >
                    Approve
                  </Button>
                  <Button
                    variant="danger"
                    size="sm"
                    onClick={() => handleCancel(order.id)}
                    isLoading={processingId === order.id}
                    disabled={processingId !== null}
                  >
                    Cancel
                  </Button>
                </div>
              )}
            </Card>
          ))}
        </div>
      )}
    </div>
  );
}

export default AdminOrders;
