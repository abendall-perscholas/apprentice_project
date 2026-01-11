/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * NOT FOUND PAGE - 404 Error
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { Button } from '@/components/common';
import { Link } from 'react-router-dom';
import styles from './NotFoundPage.module.css';

function NotFoundPage() {
  return (
    <div className={styles.container}>
      <span className={styles.emoji}>🔍</span>
      <h1 className={styles.code}>404</h1>
      <h2 className={styles.title}>Page Not Found</h2>
      <p className={styles.message}>
        The page you're looking for doesn't exist or has been moved.
      </p>
      <Link to="/">
        <Button variant="primary" size="lg">
          Go Home
        </Button>
      </Link>
    </div>
  );
}

export default NotFoundPage;
