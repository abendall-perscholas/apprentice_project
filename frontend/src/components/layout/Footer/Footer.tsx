/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * FOOTER COMPONENT - Site Footer
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Module 307.1: Semantic HTML
 * 
 * The footer provides copyright info and secondary links.
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { Link } from 'react-router-dom';
import styles from './Footer.module.css';

function Footer() {
  const currentYear = new Date().getFullYear();
  
  return (
    <footer className={styles.footer}>
      <div className={styles.container}>
        <div className={styles.brand}>
          <span className={styles.logo}>🎯 EngageRewards</span>
          <p className={styles.tagline}>
            Recognize and reward your team
          </p>
        </div>
        
        <nav className={styles.links}>
          <Link to="/" className={styles.link}>Home</Link>
          <Link to="/rewards" className={styles.link}>Rewards</Link>
          <Link to="/orders" className={styles.link}>Orders</Link>
        </nav>
        
        <div className={styles.copyright}>
          © {currentYear} EngageRewards. All rights reserved.
        </div>
      </div>
    </footer>
  );
}

export default Footer;
