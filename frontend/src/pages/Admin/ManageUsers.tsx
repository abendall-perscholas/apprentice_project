/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * MANAGE USERS PAGE - Admin User Management
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Lesson 320H.7: React Hooks: useEffect
 * 
 * Related Lessons:
 * - 320H.7: useEffect for data fetching with cleanup
 * - 320H.3: useState for users list and modal state
 * - 320H.5: Interactive components (award points modal)
 * - 308A.3: Async/await for API calls
 * 
 * This page allows admins to:
 * 1. View all users
 * 2. Award points to users
 * 3. View user point balances
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { Button, Card, Modal, PageLoading } from '@/components/common';
import { useToast } from '@/context';
import { userService } from '@/services';
import type { User } from '@/types';
import { formatPoints, getInitials } from '@/utils';
import { useEffect, useState, type FormEvent } from 'react';
import styles from './ManageUsers.module.css';

function ManageUsersPage() {
  const { showToast } = useToast();
  
  const [users, setUsers] = useState<User[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  
  // Award points modal
  const [showAwardModal, setShowAwardModal] = useState(false);
  const [selectedUser, setSelectedUser] = useState<User | null>(null);
  const [pointsToAward, setPointsToAward] = useState(100);
  const [awardReason, setAwardReason] = useState('');
  const [isAwarding, setIsAwarding] = useState(false);
  
  /**
   * Fetch users on mount.
   * 
   * INSTRUCTOR NOTE - Cleanup Pattern (Module 320: React Lifecycle)
   * The isMounted flag prevents setting state after unmount.
   */
  useEffect(() => {
    let isMounted = true;
    
    const loadUsers = async () => {
      try {
        setLoading(true);
        const data = await userService.getAllUsers();
        if (isMounted) {
          setUsers(data);
        }
      } catch (err) {
        if (isMounted) {
          const message = err instanceof Error ? err.message : 'Failed to load users';
          setError(message);
          showToast(message, 'error');
        }
      } finally {
        if (isMounted) {
          setLoading(false);
        }
      }
    };
    
    loadUsers();
    
    return () => {
      isMounted = false;
    };
  }, [showToast]);
  
  /**
   * Refresh users list (called after awarding points).
   */
  const fetchUsers = async () => {
    try {
      setLoading(true);
      const data = await userService.getAllUsers();
      setUsers(data);
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Failed to load users';
      setError(message);
      showToast(message, 'error');
    } finally {
      setLoading(false);
    }
  };
  
  /**
   * Open award points modal.
   */
  const handleAwardClick = (user: User) => {
    setSelectedUser(user);
    setPointsToAward(100);
    setAwardReason('');
    setShowAwardModal(true);
  };
  
  /**
   * Handle awarding points.
   */
  const handleAwardSubmit = async (e: FormEvent) => {
    e.preventDefault();
    
    if (!selectedUser || pointsToAward <= 0) return;
    
    setIsAwarding(true);
    try {
      await userService.awardPoints({ 
        userId: selectedUser.id, 
        amount: pointsToAward,
        description: `Admin awarded ${pointsToAward} points`
      });
      showToast(
        `Awarded ${formatPoints(pointsToAward)} points to ${selectedUser.firstName}!`,
        'success'
      );
      setShowAwardModal(false);
      fetchUsers(); // Refresh to show updated balance
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Failed to award points';
      showToast(message, 'error');
    } finally {
      setIsAwarding(false);
    }
  };
  
  if (loading) {
    return <PageLoading text="Loading users..." />;
  }
  
  if (error) {
    return (
      <div className={styles.container}>
        <div className={styles.errorState}>
          <h2>Unable to Load Users</h2>
          <p>{error}</p>
        </div>
      </div>
    );
  }
  
  return (
    <div className={styles.container}>
      <header className={styles.header}>
        <div>
          <h1 className={styles.title}>Manage Users</h1>
          <p className={styles.subtitle}>{users.length} registered users</p>
        </div>
      </header>
      
      {/* Users Table */}
      <Card>
        <div className={styles.tableWrapper}>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>User</th>
                <th>Email</th>
                <th>Role</th>
                <th>Points Balance</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {users.map((user) => (
                <tr key={user.id}>
                  <td>
                    <div className={styles.userCell}>
                      <div className={styles.avatar}>
                        {getInitials(user.firstName, user.lastName)}
                      </div>
                      <span className={styles.userName}>
                        {user.firstName} {user.lastName}
                      </span>
                    </div>
                  </td>
                  <td>{user.email}</td>
                  <td>
                    <span className={`${styles.roleBadge} ${user.role === 'ADMIN' ? styles.admin : styles.employee}`}>
                      {user.role}
                    </span>
                  </td>
                  <td className={styles.pointsCell}>
                    💎 {formatPoints(user.pointsBalance)}
                  </td>
                  <td>
                    <Button 
                      variant="primary" 
                      size="sm" 
                      onClick={() => handleAwardClick(user)}
                    >
                      Award Points
                    </Button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </Card>
      
      {/* Award Points Modal */}
      <Modal
        isOpen={showAwardModal}
        onClose={() => setShowAwardModal(false)}
        title={`Award Points to ${selectedUser?.firstName}`}
      >
        <form onSubmit={handleAwardSubmit} className={styles.awardForm}>
          <div className={styles.field}>
            <label htmlFor="points">Points to Award</label>
            <input
              id="points"
              type="number"
              min="1"
              max="10000"
              value={pointsToAward}
              onChange={(e) => setPointsToAward(parseInt(e.target.value, 10) || 0)}
            />
          </div>
          
          <div className={styles.field}>
            <label htmlFor="reason">Reason (optional)</label>
            <textarea
              id="reason"
              rows={3}
              value={awardReason}
              onChange={(e) => setAwardReason(e.target.value)}
              placeholder="e.g., Great work on the Q4 project!"
            />
          </div>
          
          {/* Quick amounts */}
          <div className={styles.quickAmounts}>
            {[50, 100, 250, 500, 1000].map((amount) => (
              <button
                key={amount}
                type="button"
                className={`${styles.quickButton} ${pointsToAward === amount ? styles.active : ''}`}
                onClick={() => setPointsToAward(amount)}
              >
                {amount}
              </button>
            ))}
          </div>
          
          <div className={styles.modalActions}>
            <Button type="button" variant="outline" onClick={() => setShowAwardModal(false)}>
              Cancel
            </Button>
            <Button type="submit" variant="primary" isLoading={isAwarding}>
              Award {formatPoints(pointsToAward)} Points
            </Button>
          </div>
        </form>
      </Modal>
    </div>
  );
}

export default ManageUsersPage;
