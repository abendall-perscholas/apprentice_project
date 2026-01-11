/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * PROFILE PAGE - User Profile View
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Lesson 320H.2: React State and Props
 * 
 * Related Lessons:
 * - 320H.2: Props and data display
 * - 320H.10: useContext (useAuth hook)
 * - 307.4: CSS Grid layout
 * 
 * This page demonstrates:
 * 1. Consuming context data (user info)
 * 2. Conditional rendering
 * 3. Grid layout for profile info
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { Card } from '@/components/common';
import { useAuth } from '@/context';
import { formatDateTime, formatPoints } from '@/utils';
import styles from './ProfilePage.module.css';

function ProfilePage() {
  const { user } = useAuth();
  
  if (!user) {
    return null;
  }
  
  return (
    <div className={styles.container}>
      <h1 className={styles.title}>My Profile</h1>
      
      <div className={styles.grid}>
        {/* Profile Card */}
        <Card className={styles.profileCard}>
          <Card.Body>
            <div className={styles.avatar}>
              {user.firstName.charAt(0)}{user.lastName.charAt(0)}
            </div>
            <h2 className={styles.name}>
              {user.firstName} {user.lastName}
            </h2>
            <p className={styles.email}>{user.email}</p>
            <span className={`${styles.role} ${user.role === 'ADMIN' ? styles.admin : ''}`}>
              {user.role}
            </span>
          </Card.Body>
        </Card>
        
        {/* Points Card */}
        <Card className={styles.pointsCard}>
          <Card.Header>
            <h3>Points Balance</h3>
          </Card.Header>
          <Card.Body>
            <div className={styles.pointsDisplay}>
              <span className={styles.pointsIcon}>💎</span>
              <span className={styles.pointsValue}>
                {formatPoints(user.pointsBalance)}
              </span>
              <span className={styles.pointsLabel}>points available</span>
            </div>
          </Card.Body>
        </Card>
        
        {/* Account Info */}
        <Card>
          <Card.Header>
            <h3>Account Information</h3>
          </Card.Header>
          <Card.Body>
            <div className={styles.infoList}>
              <div className={styles.infoItem}>
                <span className={styles.infoLabel}>First Name</span>
                <span className={styles.infoValue}>{user.firstName}</span>
              </div>
              <div className={styles.infoItem}>
                <span className={styles.infoLabel}>Last Name</span>
                <span className={styles.infoValue}>{user.lastName}</span>
              </div>
              <div className={styles.infoItem}>
                <span className={styles.infoLabel}>Email</span>
                <span className={styles.infoValue}>{user.email}</span>
              </div>
              <div className={styles.infoItem}>
                <span className={styles.infoLabel}>Role</span>
                <span className={styles.infoValue}>{user.role}</span>
              </div>
              {user.createdAt && (
                <div className={styles.infoItem}>
                  <span className={styles.infoLabel}>Member Since</span>
                  <span className={styles.infoValue}>
                    {formatDateTime(user.createdAt)}
                  </span>
                </div>
              )}
            </div>
          </Card.Body>
        </Card>
      </div>
    </div>
  );
}

export default ProfilePage;
