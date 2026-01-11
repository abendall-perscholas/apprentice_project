# STORY-001: Create index.html with Semantic Structure

**Module:** HTML & CSS (307)  
**Date Range:** 1/14 - 1/20  
**Story Points:** 3

---

## What You're Building

The entry point HTML file for the Employee Engagement Platform. This is the single HTML file that React will mount into.

---

## Deliverable

**File:** `frontend/index.html`

When complete, your `index.html` should:
- ✅ Have proper DOCTYPE and HTML5 structure
- ✅ Include meta tags for responsive design
- ✅ Have a descriptive title
- ✅ Include a `<div id="root">` for React to mount
- ✅ Include the Vite script tag

---

## Acceptance Criteria

```gherkin
Given I open index.html in a browser
When the page loads
Then I should see the page title "Employee Engagement Platform" in the browser tab
And the page should have proper meta viewport for mobile devices
And the page should have a root div with id="root"
And the page should load the React application via Vite
```

---

## Your Task

Create `frontend/index.html` with this structure:

```html
<!DOCTYPE html>
<html lang="en">
  <head>
    <!-- TODO: Add charset meta tag -->
    
    <!-- TODO: Add viewport meta tag for responsive design -->
    <!-- Hint: width=device-width, initial-scale=1.0 -->
    
    <!-- TODO: Add favicon link -->
    
    <!-- TODO: Add page title -->
    
  </head>
  <body>
    <!-- TODO: Create the root div where React will mount -->
    <!-- Hint: id="root" -->
    
    <!-- TODO: Add the Vite module script -->
    <!-- Hint: type="module" src="/src/main.tsx" -->
    
  </body>
</html>
```

---

## Semantic HTML Requirements

Use these semantic elements throughout the app (you'll add them in later stories):

| Element | Where to Use |
|---------|--------------|
| `<header>` | Site header with navigation |
| `<nav>` | Navigation menus |
| `<main>` | Primary page content |
| `<section>` | Logical page sections |
| `<article>` | Self-contained content (reward cards) |
| `<aside>` | Sidebar content (cart) |
| `<footer>` | Site footer |

---

## Verification

Run these commands to verify your work:

```bash
cd frontend
npm run dev
```

Then open http://localhost:5173 - you should see a blank page (that's correct, React hasn't been added yet) with "Employee Engagement Platform" in the browser tab.

---

## Learning Objectives

After completing this story, you should understand:
- [ ] The purpose of DOCTYPE
- [ ] Why meta viewport is needed for responsive design
- [ ] How Vite loads modules
- [ ] What semantic HTML elements are and why they matter
