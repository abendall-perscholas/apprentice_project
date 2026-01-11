/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * LAYOUT COMPONENT - Main Application Layout
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Lesson 320H.4: Thinking in React
 * 
 * Related Lessons:
 * - 320H.4: Component hierarchy and composition
 * - 320H.2: Props (children pattern)
 * - 307.4: CSS Flexbox for layout structure
 * - 307.7: Accessibility (WCAG 2.1 AA)
 * 
 * Layout wraps all pages to provide consistent structure:
 * - Skip link (accessibility - keyboard navigation)
 * - Header (sticky)
 * - Main content area (grows to fill space)
 * - Footer (pushed to bottom)
 * - Toast notifications
 * 
 * Accessibility Features:
 * - Skip link allows keyboard users to bypass navigation
 * - Main element has id for skip link target
 * - Semantic HTML structure (header, main, footer)
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { ToastContainer } from '@/components/common';
import type { ReactNode } from 'react';
import Footer from '../Footer';
import Header from '../Header';
import styles from './Layout.module.css';

interface LayoutProps {
  children: ReactNode;
}

/**
 * Layout - Main application shell.
 * Provides consistent header/footer across all pages.
 * 
 * INSTRUCTOR NOTE (Lesson 307.7 - Accessibility):
 * The skip link is a crucial accessibility feature that allows keyboard
 * users to bypass repetitive navigation and jump directly to main content.
 * This is a WCAG 2.1 AA requirement for keyboard accessibility.
 */
function Layout({ children }: LayoutProps) {
  return (
    <div className={styles.layout}>
      {/* Skip link for keyboard users - visually hidden until focused */}
      <a href="#main-content" className={styles.skipLink}>
        Skip to main content
      </a>
      <Header />
      <main id="main-content" className={styles.main} tabIndex={-1}>
        {children}
      </main>
      <Footer />
      <ToastContainer />
    </div>
  );
}

export default Layout;
