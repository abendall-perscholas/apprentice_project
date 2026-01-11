/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * ORDERS PAGE - View Order History
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Lesson 320H.7: React Hooks: useEffect
 * 
 * Related Lessons:
 * - 320H.7: useEffect for data fetching with cleanup
 * - 320H.3: useState for loading/error/data states
 * - 308A.3: Async/await API calls
 * 
 * This page demonstrates:
 * 1. Fetching and displaying order history
 * 2. Order status badges
 * 3. Order detail expansion
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { Button, Card, PageLoading } from '@/components/common';
import { useToast } from '@/context';
import { orderService } from '@/services';
import type { Order, OrderStatus } from '@/types';
import { formatDateTime, formatPoints } from '@/utils';
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import styles from './OrdersPage.module.css';

/**
 * Get status badge class based on order status.
 */
function getStatusClass(status: OrderStatus): string {
  switch (status) {
    case 'PENDING':
      return styles.statusPending;
    case 'APPROVED':
      return styles.statusApproved;
    case 'CANCELLED':
      return styles.statusCancelled;
    case 'COMPLETED':
      return styles.statusCompleted;
    default:
      return '';
  }
}

function OrdersPage() {
  const { showToast } = useToast();
  
  const [orders, setOrders] = useState<Order[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [expandedOrder, setExpandedOrder] = useState<number | null>(null);
  
  /**
   * Fetch orders on mount.
   * 
   * INSTRUCTOR NOTE - Cleanup Pattern (Module 320: React Lifecycle)
   * The isMounted flag prevents setting state after unmount.
   */
  useEffect(() => {
    let isMounted = true;
    
    const fetchOrders = async () => {
      try {
        setLoading(true);
        setError(null);
        const data = await orderService.getMyOrders();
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
    
    fetchOrders();
    
    return () => {
      isMounted = false;
    };
  }, [showToast]);
  
  /**
   * Toggle order details expansion.
   */
  const toggleExpand = (orderId: number) => {
    setExpandedOrder(expandedOrder === orderId ? null : orderId);
  };
  
  if (loading) {
    return <PageLoading text="Loading orders..." />;
  }
  
  if (error) {
    return (
      <div className={styles.container}>
        <div className={styles.error}>
          <h2>Unable to Load Orders</h2>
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
      <header className={styles.header}>
        <h1 className={styles.title}>My Orders</h1>
        <Link to="/rewards">
          <Button variant="primary">Browse Rewards</Button>
        </Link>
      </header>
      
      {orders.length === 0 ? (
        <div className={styles.empty}>
          <span className={styles.emptyIcon}>📦</span>
          <h2>No orders yet</h2>
          <p>Start redeeming rewards to see your order history</p>
          <Link to="/rewards">
            <Button variant="primary">Browse Rewards</Button>
          </Link>
        </div>
      ) : (
        <div className={styles.orderList}>
          {orders.map((order) => (
            <Card key={order.id} className={styles.orderCard}>
              {/* Order Header */}
              <div 
                className={styles.orderHeader}
                onClick={() => toggleExpand(order.id)}
                role="button"
                tabIndex={0}
                onKeyDown={(e) => e.key === 'Enter' && toggleExpand(order.id)}
              >
                <div className={styles.orderInfo}>
                  <span className={styles.orderId}>Order #{order.id}</span>
                  <span className={styles.orderDate}>
                    {formatDateTime(order.createdAt)}
                  </span>
                </div>
                
                <div className={styles.orderMeta}>
                  <span className={`${styles.status} ${getStatusClass(order.status)}`}>
                    {order.status}
                  </span>
                  <span className={styles.orderTotal}>
                    {formatPoints(order.totalPoints)} pts
                  </span>
                  <span className={styles.expandIcon}>
                    {expandedOrder === order.id ? '▲' : '▼'}
                  </span>
                </div>
              </div>
              
              {/* Order Details (Expanded) */}
              {expandedOrder === order.id && (
                <div className={styles.orderDetails}>
                  <h4 className={styles.detailsTitle}>Order Items</h4>
                  <ul className={styles.itemList}>
                    {order.items.map((item, index) => (
                      <li key={index} className={styles.orderItem}>
                        <span className={styles.itemName}>
                          {item.quantity}x {item.rewardName}
                        </span>
                        <span className={styles.itemPoints}>
                          {formatPoints(item.pointsSpent)} pts
                        </span>
                      </li>
                    ))}
                  </ul>
                  
                  {order.notes && (
                    <div className={styles.notes}>
                      <strong>Notes:</strong> {order.notes}
                    </div>
                  )}
                </div>
              )}
            </Card>
          ))}
        </div>
      )}
    </div>
  );
}

export default OrdersPage;
