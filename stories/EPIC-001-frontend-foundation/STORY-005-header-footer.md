# STORY-005: Create Header and Footer Components

**Module:** DOM Manipulation (316)  
**Date Range:** 1/27 - 1/30  
**Story Points:** 5

---

## What You're Building

The site header with navigation, logo, and user controls, plus a simple footer. The header is critical - it appears on every page and provides the main navigation.

---

## Deliverables

| File | Purpose |
|------|---------|
| `components/layout/Header/Header.tsx` | Header component |
| `components/layout/Header/Header.module.css` | Header styles |
| `components/layout/Header/index.ts` | Barrel export |
| `components/layout/Footer/Footer.tsx` | Footer component |
| `components/layout/Footer/Footer.module.css` | Footer styles |
| `components/layout/Footer/index.ts` | Barrel export |

---

## What It Should Look Like

### Header - Not Logged In
```
┌──────────────────────────────────────────────────────────────────────┐
│  🏆 EngageRewards           Home   Rewards        [Login] [Register] │
└──────────────────────────────────────────────────────────────────────┘
```

### Header - Employee Logged In
```
┌──────────────────────────────────────────────────────────────────────┐
│  🏆 EngageRewards    Home  Rewards  Orders    🛒 3    👤 John ▼      │
│                                                       ├── Profile    │
│                                                       └── Logout     │
└──────────────────────────────────────────────────────────────────────┘
```

### Header - Admin Logged In
```
┌──────────────────────────────────────────────────────────────────────┐
│  🏆 EngageRewards    Home  Rewards  Orders  [Admin]  🛒 3  👤 Admin ▼│
└──────────────────────────────────────────────────────────────────────┘
```

### Header - Mobile (< 768px)
```
┌────────────────────────────────┐
│  ☰    🏆 EngageRewards    🛒 3 │
└────────────────────────────────┘
         │
         └── Mobile menu slides out
```

### Footer
```
┌──────────────────────────────────────────────────────────────────────┐
│  © 2026 Employee Engagement Platform    Privacy  Terms  Contact      │
└──────────────────────────────────────────────────────────────────────┘
```

---

## Acceptance Criteria

```gherkin
Given I am not logged in
When I view the header
Then I should see the logo and app name
And I should see Home and Rewards navigation links
And I should see Login and Register buttons
And I should NOT see the cart icon or user menu

Given I am logged in as an employee
When I view the header
Then I should see Home, Rewards, and Orders links
And I should see the cart icon with item count
And I should see my name with a dropdown menu
And the dropdown should have Profile and Logout options

Given I am logged in as an admin
When I view the header
Then I should see an "Admin" link to the admin dashboard

Given I view the page on mobile
When the screen is less than 768px wide
Then the navigation should collapse to a hamburger menu
And clicking the hamburger should show/hide the menu
```

---

## Your Task

### Step 1: Create Header Component

**File:** `components/layout/Header/Header.tsx`

```tsx
import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
// TODO: Import useAuth from AuthContext (you'll create this later)
// TODO: Import useCart from CartContext (you'll create this later)
import styles from './Header.module.css';

export function Header() {
  // TODO: Get user and logout function from AuthContext
  // const { user, logout } = useAuth();
  
  // TODO: Get cart item count from CartContext
  // const { itemCount } = useCart();
  
  // For now, use placeholder values:
  const user = null; // Will come from context
  const itemCount = 0; // Will come from context
  
  // State for mobile menu
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  
  // State for user dropdown
  const [dropdownOpen, setDropdownOpen] = useState(false);
  
  const navigate = useNavigate();
  
  const handleLogout = () => {
    // TODO: Call logout from context
    // logout();
    navigate('/login');
  };
  
  return (
    <header className={styles.header}>
      <div className={styles.container}>
        {/* TODO: Add mobile menu button (hamburger) */}
        <button 
          className={styles.mobileMenuButton}
          onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
          aria-label="Toggle menu"
        >
          {/* TODO: Add hamburger icon (☰) */}
        </button>
        
        {/* TODO: Add logo that links to home */}
        <Link to="/" className={styles.logo}>
          🏆 EngageRewards
        </Link>
        
        {/* TODO: Add navigation links */}
        <nav className={`${styles.nav} ${mobileMenuOpen ? styles.navOpen : ''}`}>
          <Link to="/" className={styles.navLink}>Home</Link>
          <Link to="/rewards" className={styles.navLink}>Rewards</Link>
          
          {/* TODO: Show Orders link only if logged in */}
          {user && (
            <Link to="/orders" className={styles.navLink}>Orders</Link>
          )}
          
          {/* TODO: Show Admin link only if user is admin */}
          {user?.role === 'ADMIN' && (
            <Link to="/admin" className={styles.navLink}>Admin</Link>
          )}
        </nav>
        
        {/* TODO: Add right side - auth buttons or user menu */}
        <div className={styles.actions}>
          {user ? (
            <>
              {/* Cart icon with count */}
              <Link to="/cart" className={styles.cartButton}>
                🛒
                {itemCount > 0 && (
                  <span className={styles.cartBadge}>{itemCount}</span>
                )}
              </Link>
              
              {/* User dropdown */}
              <div className={styles.userMenu}>
                <button 
                  onClick={() => setDropdownOpen(!dropdownOpen)}
                  className={styles.userButton}
                >
                  👤 {user.firstName} ▼
                </button>
                
                {dropdownOpen && (
                  <div className={styles.dropdown}>
                    <Link to="/profile" className={styles.dropdownItem}>
                      Profile
                    </Link>
                    <button 
                      onClick={handleLogout}
                      className={styles.dropdownItem}
                    >
                      Logout
                    </button>
                  </div>
                )}
              </div>
            </>
          ) : (
            <>
              <Link to="/login" className={styles.loginButton}>Login</Link>
              <Link to="/register" className={styles.registerButton}>Register</Link>
            </>
          )}
        </div>
      </div>
    </header>
  );
}
```

### Step 2: Style the Header

**File:** `components/layout/Header/Header.module.css`

```css
.header {
  /* TODO: Position fixed at top */
  /* TODO: Set height to var(--header-height) */
  /* TODO: Add background color */
  /* TODO: Add shadow */
  /* TODO: Set z-index high enough to stay on top */
}

.container {
  /* TODO: Center content with max-width */
  /* TODO: Use flexbox to arrange children */
  /* TODO: align-items: center */
  /* TODO: justify-content: space-between */
}

.logo {
  /* TODO: Style as large, bold text */
  /* TODO: Remove link underline */
  /* TODO: Add hover effect */
}

.nav {
  /* TODO: Use flexbox for horizontal nav */
  /* TODO: Add gap between links */
}

.navLink {
  /* TODO: Style navigation links */
  /* TODO: Add hover/active states */
}

.cartButton {
  /* TODO: Style cart icon */
  /* TODO: Position relative for badge */
}

.cartBadge {
  /* TODO: Position absolute, top-right of cart */
  /* TODO: Small circle with background color */
}

.userMenu {
  /* TODO: Position relative for dropdown */
}

.dropdown {
  /* TODO: Position absolute below button */
  /* TODO: Add background, shadow, border-radius */
}

/* Mobile styles */
@media (max-width: 768px) {
  .mobileMenuButton {
    /* TODO: Show on mobile */
    display: block;
  }
  
  .nav {
    /* TODO: Hide by default on mobile */
    /* TODO: Show when .navOpen class is added */
  }
  
  .navOpen {
    /* TODO: Display the nav */
  }
}

@media (min-width: 769px) {
  .mobileMenuButton {
    /* Hide on desktop */
    display: none;
  }
}
```

### Step 3: Create Footer Component

**File:** `components/layout/Footer/Footer.tsx`

```tsx
import styles from './Footer.module.css';

export function Footer() {
  const currentYear = new Date().getFullYear();
  
  return (
    <footer className={styles.footer}>
      <div className={styles.container}>
        {/* TODO: Add copyright */}
        <p className={styles.copyright}>
          © {currentYear} Employee Engagement Platform
        </p>
        
        {/* TODO: Add footer links */}
        <nav className={styles.links}>
          <a href="/privacy">Privacy</a>
          <a href="/terms">Terms</a>
          <a href="/contact">Contact</a>
        </nav>
      </div>
    </footer>
  );
}
```

### Step 4: Update Layout to use Header and Footer

Update your `Layout.tsx` to import and use the real Header and Footer components.

---

## Verification

After completing this story:
- [ ] Header displays logo and navigation
- [ ] Navigation links work (Home, Rewards)
- [ ] Login/Register buttons show when not logged in
- [ ] Mobile menu toggles on small screens
- [ ] Footer shows at bottom of page

---

## Learning Objectives

After completing this story, you should understand:
- [ ] React component composition
- [ ] Conditional rendering (`{condition && <Component />}`)
- [ ] useState for toggle states
- [ ] CSS positioning (fixed, absolute, relative)
- [ ] Mobile-first responsive design
- [ ] Accessible navigation patterns
