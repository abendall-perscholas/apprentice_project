/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * HEADER COMPONENT - Main Navigation Bar
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * INSTRUCTOR NOTES - See Lesson 320H.5: Interactive React Components
 * 
 * Related Lessons:
 * - 320H.5: Interactive components (toggle menus)
 * - 320H.3: useState for menu open/closed state
 * - 320H.8: React Router (NavLink, Link)
 * - 320H.10: useContext (useAuth, useCart)
 * - 307.1: Semantic HTML (nav, header)
 * - 307.4: Flexbox for navigation layout
 * 
 * The header provides:
 * 1. Logo/Brand link
 * 2. Main navigation
 * 3. User menu (login/logout, profile)
 * 4. Cart icon with count badge
 * 
 * Responsive behavior:
 * - Desktop: Full navigation
 * - Mobile: Hamburger menu
 * ═══════════════════════════════════════════════════════════════════════════════
 */

import { useAuth, useCart } from '@/context';
import { formatPointsShort, getInitials } from '@/utils';
import { useState } from 'react';
import { Link, NavLink } from 'react-router-dom';
import styles from './Header.module.css';

/**
 * Header - Main application header with navigation.
 */
function Header() {
  const { user, isAuthenticated, logout } = useAuth();
  const { itemCount } = useCart();
  const [isMobileMenuOpen, setIsMobileMenuOpen] = useState(false);
  const [isUserMenuOpen, setIsUserMenuOpen] = useState(false);
  
  const toggleMobileMenu = () => setIsMobileMenuOpen(!isMobileMenuOpen);
  const toggleUserMenu = () => setIsUserMenuOpen(!isUserMenuOpen);
  const closeMobileMenu = () => setIsMobileMenuOpen(false);
  
  return (
    <header className={styles.header}>
      <div className={styles.container}>
        {/* Logo */}
        <Link to="/" className={styles.logo}>
          <span className={styles.logoIcon}>🎯</span>
          <span className={styles.logoText}>EngageRewards</span>
        </Link>
        
        {/* Desktop Navigation */}
        <nav className={styles.nav}>
          <NavLink 
            to="/" 
            className={({ isActive }) => 
              isActive ? `${styles.navLink} ${styles.active}` : styles.navLink
            }
          >
            Home
          </NavLink>
          
          {isAuthenticated && (
            <>
              <NavLink 
                to="/rewards"
                className={({ isActive }) => 
                  isActive ? `${styles.navLink} ${styles.active}` : styles.navLink
                }
              >
                Rewards
              </NavLink>
              <NavLink 
                to="/orders"
                className={({ isActive }) => 
                  isActive ? `${styles.navLink} ${styles.active}` : styles.navLink
                }
              >
                Orders
              </NavLink>
              
              {/* Admin link - only for admins */}
              {user?.role === 'ADMIN' && (
                <NavLink 
                  to="/admin"
                  className={({ isActive }) => 
                    isActive ? `${styles.navLink} ${styles.active}` : styles.navLink
                  }
                >
                  Admin
                </NavLink>
              )}
            </>
          )}
        </nav>
        
        {/* Right side - Auth & Cart */}
        <div className={styles.actions}>
          {isAuthenticated ? (
            <>
              {/* Points Balance */}
              <div className={styles.pointsBadge}>
                <span className={styles.pointsIcon}>💎</span>
                <span className={styles.pointsValue}>
                  {formatPointsShort(user?.pointsBalance ?? 0)}
                </span>
              </div>
              
              {/* Cart Icon */}
              <Link to="/cart" className={styles.cartButton}>
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                  <path d="M9 22a1 1 0 1 0 0-2 1 1 0 0 0 0 2z" />
                  <path d="M20 22a1 1 0 1 0 0-2 1 1 0 0 0 0 2z" />
                  <path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6" />
                </svg>
                {itemCount > 0 && (
                  <span className={styles.cartBadge}>{itemCount}</span>
                )}
              </Link>
              
              {/* User Menu */}
              <div className={styles.userMenu}>
                <button 
                  className={styles.userButton}
                  onClick={toggleUserMenu}
                  aria-expanded={isUserMenuOpen}
                >
                  <div className={styles.avatar}>
                    {getInitials(user?.firstName ?? 'U', user?.lastName ?? 'U')}
                  </div>
                  <span className={styles.userName}>{user?.firstName}</span>
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                    <path d="M6 9l6 6 6-6" />
                  </svg>
                </button>
                
                {isUserMenuOpen && (
                  <div className={styles.dropdown}>
                    <Link 
                      to="/profile" 
                      className={styles.dropdownItem}
                      onClick={() => setIsUserMenuOpen(false)}
                    >
                      Profile
                    </Link>
                    <Link 
                      to="/orders" 
                      className={styles.dropdownItem}
                      onClick={() => setIsUserMenuOpen(false)}
                    >
                      My Orders
                    </Link>
                    <hr className={styles.dropdownDivider} />
                    <button 
                      className={styles.dropdownItem}
                      onClick={() => {
                        setIsUserMenuOpen(false);
                        logout();
                      }}
                    >
                      Logout
                    </button>
                  </div>
                )}
              </div>
            </>
          ) : (
            <>
              <Link to="/login" className={styles.authLink}>
                Login
              </Link>
              <Link to="/register" className={styles.registerButton}>
                Sign Up
              </Link>
            </>
          )}
          
          {/* Mobile Menu Button */}
          <button 
            className={styles.mobileMenuButton}
            onClick={toggleMobileMenu}
            aria-label="Toggle menu"
            aria-expanded={isMobileMenuOpen}
          >
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
              {isMobileMenuOpen ? (
                <path d="M6 18L18 6M6 6l12 12" />
              ) : (
                <path d="M3 12h18M3 6h18M3 18h18" />
              )}
            </svg>
          </button>
        </div>
      </div>
      
      {/* Mobile Menu */}
      {isMobileMenuOpen && (
        <nav className={styles.mobileNav}>
          <NavLink to="/" className={styles.mobileNavLink} onClick={closeMobileMenu}>
            Home
          </NavLink>
          {isAuthenticated && (
            <>
              <NavLink to="/rewards" className={styles.mobileNavLink} onClick={closeMobileMenu}>
                Rewards
              </NavLink>
              <NavLink to="/orders" className={styles.mobileNavLink} onClick={closeMobileMenu}>
                Orders
              </NavLink>
              {user?.role === 'ADMIN' && (
                <NavLink to="/admin" className={styles.mobileNavLink} onClick={closeMobileMenu}>
                  Admin
                </NavLink>
              )}
            </>
          )}
        </nav>
      )}
    </header>
  );
}

export default Header;
