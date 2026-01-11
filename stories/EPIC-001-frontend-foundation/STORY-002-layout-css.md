# STORY-002: Create Layout Component with CSS Grid

**Module:** HTML & CSS (307)  
**Date Range:** 1/14 - 1/20  
**Story Points:** 5

---

## What You're Building

The main layout wrapper that provides consistent structure across all pages: a header at the top, main content area in the middle, and footer at the bottom. This layout will be responsive.

---

## Deliverables

| File | Purpose |
|------|---------|
| `components/layout/Layout/Layout.tsx` | Layout wrapper component |
| `components/layout/Layout/Layout.module.css` | Layout styles with CSS Grid |
| `components/layout/Layout/index.ts` | Barrel export |
| `styles/variables.css` | CSS custom properties |
| `styles/global.css` | Global styles and resets |

---

## What It Should Look Like

### Desktop (1200px+)
```
┌──────────────────────────────────────────────────────────┐
│                        HEADER                             │
│  [Logo]    Home  Rewards  Orders    [Cart 🛒]  [User ▼]  │
├──────────────────────────────────────────────────────────┤
│                                                          │
│                                                          │
│                     MAIN CONTENT                         │
│                   (pages render here)                    │
│                                                          │
│                                                          │
├──────────────────────────────────────────────────────────┤
│                        FOOTER                             │
│              © 2026 Employee Engagement Platform          │
└──────────────────────────────────────────────────────────┘
```

### Mobile (< 768px)
```
┌─────────────────────────────┐
│  [☰]   Logo      [🛒]      │ ← Hamburger menu
├─────────────────────────────┤
│                             │
│       MAIN CONTENT          │
│     (single column)         │
│                             │
├─────────────────────────────┤
│          FOOTER             │
└─────────────────────────────┘
```

---

## Acceptance Criteria

```gherkin
Given the Layout component wraps a page
When I view it on desktop (1200px+)
Then the header should be fixed at the top
And the main content should be centered with max-width 1200px
And the footer should be at the bottom

Given I view the page on mobile (< 768px)
When the page loads
Then the content should be full-width with padding
And the layout should stack vertically

Given any page content
When it's shorter than the viewport
Then the footer should still be at the bottom (sticky footer)
```

---

## Your Task

### Step 1: Create CSS Variables

**File:** `styles/variables.css`

```css
:root {
  /* TODO: Define color palette */
  --color-primary: /* Your choice - suggestion: #4F46E5 (indigo) */;
  --color-secondary: /* Your choice */;
  --color-success: #22C55E;
  --color-warning: #EAB308;
  --color-error: #EF4444;
  
  /* TODO: Define spacing scale (8px base) */
  --spacing-xs: 4px;
  --spacing-sm: 8px;
  --spacing-md: /* ? */;
  --spacing-lg: /* ? */;
  --spacing-xl: /* ? */;
  
  /* TODO: Define typography */
  --font-family: 'Inter', system-ui, sans-serif;
  --font-size-sm: 0.875rem;
  --font-size-base: 1rem;
  --font-size-lg: 1.125rem;
  --font-size-xl: 1.25rem;
  --font-size-2xl: 1.5rem;
  
  /* TODO: Define layout */
  --header-height: 64px;
  --max-width: 1200px;
  --border-radius: 8px;
}
```

### Step 2: Create Global Styles

**File:** `styles/global.css`

```css
/* TODO: Import variables */
@import './variables.css';

/* TODO: CSS Reset */
*, *::before, *::after {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

/* TODO: Base styles */
html {
  font-family: var(--font-family);
  font-size: var(--font-size-base);
}

body {
  /* TODO: Set min-height for sticky footer */
  /* TODO: Set background color */
  /* TODO: Set text color */
}

/* TODO: Add any other global styles */
```

### Step 3: Create Layout Component

**File:** `components/layout/Layout/Layout.tsx`

```tsx
import { ReactNode } from 'react';
import styles from './Layout.module.css';

interface LayoutProps {
  children: ReactNode;
}

export function Layout({ children }: LayoutProps) {
  return (
    <div className={styles.layout}>
      {/* TODO: Add Header component (placeholder div for now) */}
      <header className={styles.header}>
        Header placeholder
      </header>
      
      {/* TODO: Add main content area */}
      <main className={styles.main}>
        {/* What goes here? */}
      </main>
      
      {/* TODO: Add Footer component (placeholder div for now) */}
      <footer className={styles.footer}>
        Footer placeholder
      </footer>
    </div>
  );
}
```

### Step 4: Create Layout CSS

**File:** `components/layout/Layout/Layout.module.css`

```css
.layout {
  /* TODO: Use CSS Grid to create header/main/footer structure */
  /* Hint: grid-template-rows: auto 1fr auto */
  /* TODO: Set min-height: 100vh for sticky footer */
}

.header {
  /* TODO: Fixed position at top */
  /* TODO: Set height to var(--header-height) */
  /* TODO: Add background color */
  /* TODO: Add box-shadow for depth */
}

.main {
  /* TODO: Add padding-top equal to header height */
  /* TODO: Center content with max-width */
  /* TODO: Add horizontal padding */
}

.footer {
  /* TODO: Add background color */
  /* TODO: Add padding */
  /* TODO: Center text */
}

/* TODO: Add media query for mobile */
@media (max-width: 768px) {
  .main {
    /* What should change on mobile? */
  }
}
```

---

## Verification

After completing this story:

1. Wrap your App content in the Layout component
2. Run `npm run dev`
3. Verify:
   - [ ] Header is visible at top
   - [ ] Main content area is centered on desktop
   - [ ] Footer sticks to bottom even with little content
   - [ ] Resize browser - layout adapts to mobile

---

## Learning Objectives

After completing this story, you should understand:
- [ ] CSS Grid for page-level layout
- [ ] CSS Custom Properties (variables)
- [ ] The sticky footer pattern
- [ ] Mobile-first responsive design
- [ ] CSS Modules in React
