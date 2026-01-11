# Module 307 - HTML and CSS
## Applied Learning: Employee Engagement Platform

> **Teaching Philosophy:** This module teaches students to build beautiful, responsive, and accessible web interfaces. Every concept is demonstrated using UI components they'll implement in the platform.

---

## Module Overview

| Lesson | Topic | Platform Application | Days |
|--------|-------|---------------------|------|
| 307.1 | HTML Fundamentals | Semantic structure | 0.5 |
| 307.2 | CSS Fundamentals | Styling basics | 0.5 |
| 307.3 | CSS Properties | Component styling | 0.5 |
| 307.4 | Flexbox Layout | Page layouts | 0.5 |
| 307.5 | Responsive Design & Media Queries | Mobile-first design | 0.5 |
| 307.6 | Bootstrap | Rapid prototyping | 0.5 |
| 307.7 | Web Accessibility (a11y) | Inclusive design | 0.5 |

---

## Lesson 307.5 - Responsive Design & Media Queries

### Learning Objectives
- Understand mobile-first design principles
- Implement responsive layouts using CSS media queries
- Create fluid grids and flexible images
- Test designs across device sizes

### Lecture Content

#### Why Responsive Design Matters

```
Desktop (30%)     Tablet (15%)      Mobile (55%)
─────────────     ───────────       ────────────
                                    ← Most users!
```

Users access websites from devices with screens ranging from 320px to 2560px+. Your design must adapt.

#### Mobile-First Approach

```css
/* Mobile-first: Start with mobile styles (default) */
.reward-card {
  width: 100%;
  padding: 1rem;
}

/* Then add styles for larger screens */
@media (min-width: 768px) {
  .reward-card {
    width: 50%;
  }
}

@media (min-width: 1024px) {
  .reward-card {
    width: 33.333%;
  }
}
```

#### Common Breakpoints

| Device | Width | Media Query |
|--------|-------|-------------|
| Mobile (small) | < 576px | Default (no query) |
| Mobile (large) | ≥ 576px | `@media (min-width: 576px)` |
| Tablet | ≥ 768px | `@media (min-width: 768px)` |
| Desktop | ≥ 1024px | `@media (min-width: 1024px)` |
| Large Desktop | ≥ 1280px | `@media (min-width: 1280px)` |

#### Responsive Grid Example

```css
/* Employee Engagement Platform - Rewards Grid */

.rewards-container {
  display: grid;
  gap: 1rem;
  padding: 1rem;
  
  /* Mobile: 1 column */
  grid-template-columns: 1fr;
}

/* Tablet: 2 columns */
@media (min-width: 768px) {
  .rewards-container {
    grid-template-columns: repeat(2, 1fr);
    gap: 1.5rem;
    padding: 1.5rem;
  }
}

/* Desktop: 3 columns */
@media (min-width: 1024px) {
  .rewards-container {
    grid-template-columns: repeat(3, 1fr);
    gap: 2rem;
    padding: 2rem;
  }
}

/* Large Desktop: 4 columns */
@media (min-width: 1280px) {
  .rewards-container {
    grid-template-columns: repeat(4, 1fr);
  }
}
```

#### Flexible Images

```css
/* Images should never overflow their container */
img {
  max-width: 100%;
  height: auto;
}

/* Responsive hero image */
.hero-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
}

@media (min-width: 768px) {
  .hero-image {
    height: 300px;
  }
}

@media (min-width: 1024px) {
  .hero-image {
    height: 400px;
  }
}
```

#### Responsive Typography

```css
/* Use relative units (rem, em) instead of px */
:root {
  font-size: 16px;
}

h1 {
  font-size: 1.75rem;  /* 28px on mobile */
}

@media (min-width: 768px) {
  h1 {
    font-size: 2.25rem;  /* 36px on tablet */
  }
}

@media (min-width: 1024px) {
  h1 {
    font-size: 3rem;  /* 48px on desktop */
  }
}

/* Modern approach: clamp() */
h1 {
  font-size: clamp(1.75rem, 4vw, 3rem);
}
```

#### Responsive Navigation

```css
/* Mobile: Hamburger menu */
.nav-menu {
  display: none;
  flex-direction: column;
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  background: white;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.nav-menu.open {
  display: flex;
}

.hamburger-button {
  display: block;
}

/* Desktop: Horizontal menu */
@media (min-width: 768px) {
  .nav-menu {
    display: flex;
    flex-direction: row;
    position: static;
    background: none;
    box-shadow: none;
  }
  
  .hamburger-button {
    display: none;
  }
}
```

#### Testing Responsive Designs

1. **Browser DevTools**: Chrome/Firefox → F12 → Device toolbar
2. **Real Devices**: Test on actual phones and tablets
3. **Responsive Testing Tools**: BrowserStack, Responsively App

---

## Lesson 307.7 - Web Accessibility (a11y)

### Learning Objectives
- Understand WCAG guidelines and why accessibility matters
- Implement semantic HTML for screen readers
- Add ARIA attributes where needed
- Ensure keyboard navigation works
- Test accessibility with automated and manual tools

### Lecture Content

#### Why Accessibility Matters

```
1 in 4 adults in the US has some form of disability.
─────────────────────────────────────────────────────

Visual      - Blind, low vision, color blind
Motor       - Can't use mouse, limited dexterity  
Auditory    - Deaf, hard of hearing
Cognitive   - Learning disabilities, attention disorders
Temporary   - Broken arm, bright sunlight on screen
Situational - Holding a baby, noisy environment
```

**Legal Requirements:**
- ADA (Americans with Disabilities Act)
- Section 508 (US government websites)
- WCAG 2.1 Level AA (industry standard)

#### Semantic HTML

```html
<!-- ❌ BAD: Divs with no meaning -->
<div class="header">
  <div class="nav">
    <div class="nav-item">Home</div>
  </div>
</div>
<div class="main">
  <div class="article">
    <div class="title">Rewards Catalog</div>
  </div>
</div>

<!-- ✅ GOOD: Semantic elements -->
<header>
  <nav aria-label="Main navigation">
    <a href="/">Home</a>
  </nav>
</header>
<main>
  <article>
    <h1>Rewards Catalog</h1>
  </article>
</main>
```

#### ARIA Labels

```html
<!-- Icon-only buttons MUST have labels -->
<button aria-label="Add to cart">
  <svg><!-- cart icon --></svg>
</button>

<!-- Form inputs need labels -->
<label for="email">Email Address</label>
<input type="email" id="email" name="email" required>

<!-- Or use aria-label if visual label not possible -->
<input type="search" aria-label="Search rewards" placeholder="Search...">

<!-- Live regions for dynamic content -->
<div aria-live="polite" aria-atomic="true">
  <!-- Content here will be announced by screen readers when it changes -->
  <span id="points-balance">1,250 points</span>
</div>

<!-- Describe complex elements -->
<div role="progressbar" 
     aria-valuenow="75" 
     aria-valuemin="0" 
     aria-valuemax="100"
     aria-label="Order fulfillment progress">
</div>
```

#### Keyboard Navigation

```css
/* NEVER remove focus indicators entirely */
/* ❌ BAD */
*:focus {
  outline: none;
}

/* ✅ GOOD: Custom focus styles */
*:focus-visible {
  outline: 2px solid #0066cc;
  outline-offset: 2px;
}

/* Skip link for keyboard users */
.skip-link {
  position: absolute;
  top: -40px;
  left: 0;
  background: #0066cc;
  color: white;
  padding: 8px 16px;
  z-index: 100;
}

.skip-link:focus {
  top: 0;
}
```

```html
<!-- Skip link - first element in body -->
<body>
  <a href="#main-content" class="skip-link">Skip to main content</a>
  <header>...</header>
  <main id="main-content" tabindex="-1">
    ...
  </main>
</body>
```

#### Focus Trapping in Modals

```javascript
// When modal opens, trap focus inside
function trapFocus(modal) {
  const focusableElements = modal.querySelectorAll(
    'button, [href], input, select, textarea, [tabindex]:not([tabindex="-1"])'
  );
  const firstElement = focusableElements[0];
  const lastElement = focusableElements[focusableElements.length - 1];
  
  modal.addEventListener('keydown', (e) => {
    if (e.key === 'Tab') {
      if (e.shiftKey && document.activeElement === firstElement) {
        e.preventDefault();
        lastElement.focus();
      } else if (!e.shiftKey && document.activeElement === lastElement) {
        e.preventDefault();
        firstElement.focus();
      }
    }
    
    if (e.key === 'Escape') {
      closeModal();
    }
  });
  
  firstElement.focus();
}
```

#### Color Contrast

```css
/* WCAG AA requires 4.5:1 contrast for normal text */
/* WCAG AA requires 3:1 contrast for large text (18px+) */

/* ❌ BAD: Low contrast */
.bad-text {
  color: #999999;
  background: #ffffff;
  /* Contrast ratio: 2.85:1 - FAILS */
}

/* ✅ GOOD: Sufficient contrast */
.good-text {
  color: #595959;
  background: #ffffff;
  /* Contrast ratio: 7:1 - PASSES */
}

/* Don't rely on color alone */
/* ❌ BAD: Only color indicates error */
.error {
  color: red;
}

/* ✅ GOOD: Color + icon + text */
.error {
  color: #cc0000;
}
.error::before {
  content: "⚠ Error: ";
}
```

#### Accessible Forms

```html
<form>
  <!-- Group related fields -->
  <fieldset>
    <legend>Shipping Address</legend>
    
    <!-- Each input has a label -->
    <div class="form-group">
      <label for="street">Street Address <span aria-hidden="true">*</span></label>
      <input type="text" id="street" name="street" required
             aria-describedby="street-hint">
      <span id="street-hint" class="hint">Include apartment number if applicable</span>
    </div>
    
    <!-- Error messages linked to inputs -->
    <div class="form-group">
      <label for="zip">ZIP Code <span aria-hidden="true">*</span></label>
      <input type="text" id="zip" name="zip" required
             aria-invalid="true"
             aria-describedby="zip-error">
      <span id="zip-error" class="error" role="alert">
        Please enter a valid 5-digit ZIP code
      </span>
    </div>
  </fieldset>
  
  <button type="submit">Place Order</button>
</form>
```

#### Platform Accessibility Patterns

```tsx
// src/components/common/Button/Button.tsx
export function Button({
  children,
  loading,
  disabled,
  ariaLabel,
  ...props
}: ButtonProps) {
  return (
    <button
      {...props}
      disabled={disabled || loading}
      aria-disabled={disabled || loading}
      aria-busy={loading}
      aria-label={ariaLabel}
    >
      {loading ? (
        <>
          <span className="spinner" aria-hidden="true" />
          <span className="sr-only">Loading...</span>
        </>
      ) : (
        children
      )}
    </button>
  );
}

// Screen reader only text
// .sr-only {
//   position: absolute;
//   width: 1px;
//   height: 1px;
//   padding: 0;
//   margin: -1px;
//   overflow: hidden;
//   clip: rect(0, 0, 0, 0);
//   border: 0;
// }
```

```tsx
// src/components/common/Modal/Modal.tsx
export function Modal({ isOpen, onClose, title, children }: ModalProps) {
  const modalRef = useRef<HTMLDivElement>(null);
  
  // Handle escape key
  useEffect(() => {
    const handleEscape = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    
    if (isOpen) {
      document.addEventListener('keydown', handleEscape);
      // Prevent body scroll
      document.body.style.overflow = 'hidden';
    }
    
    return () => {
      document.removeEventListener('keydown', handleEscape);
      document.body.style.overflow = '';
    };
  }, [isOpen, onClose]);
  
  if (!isOpen) return null;
  
  return (
    <div 
      className="modal-overlay"
      role="dialog"
      aria-modal="true"
      aria-labelledby="modal-title"
    >
      <div className="modal-content" ref={modalRef}>
        <h2 id="modal-title">{title}</h2>
        {children}
        <button 
          onClick={onClose}
          aria-label="Close modal"
          className="modal-close"
        >
          ×
        </button>
      </div>
    </div>
  );
}
```

#### Testing Accessibility

**Automated Tools:**
- **axe DevTools** (browser extension)
- **WAVE** (web accessibility evaluation tool)
- **Lighthouse** (Chrome DevTools → Audits)
- **eslint-plugin-jsx-a11y** (React projects)

**Manual Testing:**
1. **Keyboard only**: Unplug mouse, navigate with Tab, Enter, Escape
2. **Screen reader**: Use NVDA (Windows), VoiceOver (Mac), or ChromeVox
3. **Zoom**: Test at 200% zoom
4. **Color**: Use grayscale mode to check contrast

**Accessibility Checklist:**

| Check | How to Test |
|-------|------------|
| All images have alt text | Inspect `<img>` elements |
| Form inputs have labels | Check `<label for="">` or `aria-label` |
| Color contrast ≥ 4.5:1 | Use contrast checker tool |
| Focus visible on all interactive elements | Tab through the page |
| Skip link present | First Tab stop should skip nav |
| Modals trap focus | Open modal, Tab should cycle |
| Error messages linked to inputs | Check `aria-describedby` |
| Page has single `<h1>` | Inspect heading structure |
| Language declared | Check `<html lang="en">` |

---

## Module 307 Resources

- [MDN Web Docs - Responsive Design](https://developer.mozilla.org/en-US/docs/Learn/CSS/CSS_layout/Responsive_Design)
- [WCAG 2.1 Guidelines](https://www.w3.org/TR/WCAG21/)
- [WebAIM Contrast Checker](https://webaim.org/resources/contrastchecker/)
- [a11y Project Checklist](https://www.a11yproject.com/checklist/)
- [Inclusive Components](https://inclusive-components.design/)
