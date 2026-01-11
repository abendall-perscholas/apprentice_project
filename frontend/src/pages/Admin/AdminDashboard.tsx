/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * ADMIN DASHBOARD - Admin Overview Page
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Lesson 320H.4: Thinking in React
 * 
 * Related Lessons:
 * - 320H.4: Component hierarchy and composition
 * - 320H.8: React Router (Link navigation)
 * - 317.1: TypeScript (interface for QuickAction)
 * 
 * This page provides admin with quick stats and navigation to management pages.
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { Button, Card } from '@/components/common';
import { Link } from 'react-router-dom';
import styles from './AdminDashboard.module.css';

interface QuickAction {
  title: string;
  description: string;
  icon: string;
  to: string;
  color: string;
}

const quickActions: QuickAction[] = [
  {
    title: 'Manage Rewards',
    description: 'Add, edit, or remove rewards from the catalog',
    icon: '🎁',
    to: '/admin/rewards',
    color: 'var(--color-primary)',
  },
  {
    title: 'Manage Users',
    description: 'View users and award points',
    icon: '👥',
    to: '/admin/users',
    color: 'var(--color-secondary)',
  },
  {
    title: 'Pending Orders',
    description: 'Review and approve pending orders',
    icon: '📋',
    to: '/admin/orders',
    color: 'var(--color-accent)',
  },
];

function AdminDashboard() {
  return (
    <div className={styles.container}>
      <header className={styles.header}>
        <h1 className={styles.title}>Admin Dashboard</h1>
        <p className={styles.subtitle}>
          Manage rewards, users, and orders
        </p>
      </header>
      
      {/* Quick Actions */}
      <section className={styles.section}>
        <h2 className={styles.sectionTitle}>Quick Actions</h2>
        <div className={styles.actionsGrid}>
          {quickActions.map((action) => (
            <Card key={action.title} className={styles.actionCard}>
              <Card.Body>
                <div 
                  className={styles.actionIcon}
                  style={{ backgroundColor: action.color }}
                >
                  {action.icon}
                </div>
                <h3 className={styles.actionTitle}>{action.title}</h3>
                <p className={styles.actionDescription}>{action.description}</p>
                <Link to={action.to}>
                  <Button variant="outline" size="sm">
                    Go to {action.title.split(' ')[1]}
                  </Button>
                </Link>
              </Card.Body>
            </Card>
          ))}
        </div>
      </section>
      
      {/* Info Card */}
      <Card className={styles.infoCard}>
        <Card.Body>
          <h3>💡 Admin Tips</h3>
          <ul>
            <li>Award points to recognize employee achievements</li>
            <li>Keep the rewards catalog fresh with new items</li>
            <li>Process pending orders promptly for best employee experience</li>
            <li>Monitor point balances to ensure fair distribution</li>
          </ul>
        </Card.Body>
      </Card>
    </div>
  );
}

export default AdminDashboard;
