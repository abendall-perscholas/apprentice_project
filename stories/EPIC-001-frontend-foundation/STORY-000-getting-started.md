# STORY-000: Getting Started - Understanding the Frontend Architecture

**Module:** Orientation  
**Date Range:** First Day of Sprint 1  
**Story Points:** 0 (Reference Material)

---

## Why This Story Exists

Before you start building, you need to understand **how all the pieces connect** and **how to actually see your work in the browser**. This story answers the most common question: "I created a file... now what?"

---

## The Big Picture

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              YOUR BROWSER                                    │
│                         http://localhost:5173                                │
└─────────────────────────────────────────────────────────────────────────────┘
                                    ▲
                                    │ Vite serves your app
                                    │
┌─────────────────────────────────────────────────────────────────────────────┐
│  index.html                                                                  │
│  ─────────────────────────────────────────────────────────────────────────  │
│  The ONLY HTML file. Contains <div id="root"></div>                         │
│  Loads main.tsx via: <script type="module" src="/src/main.tsx">             │
└─────────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│  main.tsx                                                                    │
│  ─────────────────────────────────────────────────────────────────────────  │
│  Entry point for React. Finds <div id="root"> and mounts the App component │
│  Sets up: React.StrictMode + BrowserRouter                                  │
└─────────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│  App.tsx                                                                     │
│  ─────────────────────────────────────────────────────────────────────────  │
│  The "traffic controller" - decides which page to show based on the URL    │
│  Wraps everything in: Context Providers → Layout → Routes                   │
│                                                                              │
│  URL: /           → Shows HomePage                                          │
│  URL: /login      → Shows LoginPage                                         │
│  URL: /rewards    → Shows RewardsPage (if logged in)                        │
│  URL: /cart       → Shows CartPage (if logged in)                           │
│  ... and so on                                                               │
└─────────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│  Layout Component (Header + Main Content + Footer)                          │
│  ─────────────────────────────────────────────────────────────────────────  │
│  ┌─────────────────────────────────────────────────────────────────────────┐│
│  │ Header (Logo, Navigation, User Menu)                                    ││
│  ├─────────────────────────────────────────────────────────────────────────┤│
│  │                                                                          ││
│  │                     THE CURRENT PAGE                                     ││
│  │                (HomePage, RewardsPage, etc.)                             ││
│  │                                                                          ││
│  ├─────────────────────────────────────────────────────────────────────────┤│
│  │ Footer (Copyright, Links)                                                ││
│  └─────────────────────────────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│  Pages use Components                                                        │
│  ─────────────────────────────────────────────────────────────────────────  │
│  RewardsPage uses: RewardCard, Button, Loading, Modal                       │
│  CartPage uses: Button, Input, Card                                         │
│  AdminDashboard uses: Table, Card, Button                                   │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## How to View Your Work

### Step 1: Open a Terminal

In VS Code: `Terminal` → `New Terminal` (or press `` Ctrl+` ``)

### Step 2: Navigate to the Frontend Folder

```bash
cd frontend
```

### Step 3: Install Dependencies (First Time Only)

```bash
npm install
```

This reads `package.json` and downloads all required libraries (React, React Router, TypeScript, etc.) into the `node_modules` folder.

### Step 4: Start the Development Server

```bash
npm run dev
```

You should see output like:
```
  VITE v5.x.x  ready in xxx ms

  ➜  Local:   http://localhost:5173/
  ➜  Network: use --host to expose
  ➜  press h + enter to show help
```

### Step 5: Open in Browser

- **Option A:** Hold `Ctrl` and click the `http://localhost:5173/` link in the terminal
- **Option B:** Open your browser and go to `http://localhost:5173/`

### Step 6: Keep It Running!

**Leave the terminal running** while you work. Vite has "hot reload" - every time you save a file, the browser automatically updates!

To stop the server later: Press `Ctrl+C` in the terminal.

---

## What You'll See at Different Stages

| After Completing | What You'll See in Browser |
|------------------|---------------------------|
| STORY-001 (index.html) | Blank page, but correct title in browser tab |
| STORY-002 (Layout CSS) | Still mostly blank, but styles are loaded |
| STORY-005 (Header/Footer) | Header and footer visible on all pages |
| STORY-010 (Routing) | Can navigate between URLs, see different pages |
| STORY-011+ (Pages) | Fully functional pages with content |

**Don't panic if the page is blank early on!** That's expected. You're building the foundation first.

---

## The File Connection Chain

Here's exactly how files connect to each other:

```
index.html
    └── <script src="/src/main.tsx">
            │
            ▼
        main.tsx
            └── import App from './App'
            └── ReactDOM.createRoot(document.getElementById('root')).render(<App />)
                    │
                    ▼
                App.tsx
                    └── import { HomePage } from '@/pages/Home'
                    └── import { Header } from '@/components/layout/Header'
                    └── import { Button } from '@/components/common/Button'
                    └── <Routes>
                            <Route path="/" element={<HomePage />} />
                            <Route path="/login" element={<LoginPage />} />
                            ...
                        </Routes>
                            │
                            ▼
                        HomePage.tsx
                            └── import { Button } from '@/components/common'
                            └── import { RewardCard } from '@/components/rewards'
                            └── Uses these components to build the page
```

---

## Key Concepts to Understand

### 1. Single Page Application (SPA)

There's only ONE HTML file (`index.html`). When you click a link to `/rewards`, the browser doesn't load a new HTML file. Instead:
- JavaScript intercepts the click
- React Router updates the URL
- App.tsx renders a different component
- The page content changes WITHOUT a full page reload

### 2. Component Hierarchy

```
App
├── ErrorBoundary (catches crashes)
│   └── ToastProvider (notifications)
│       └── AuthProvider (login state)
│           └── CartProvider (shopping cart)
│               └── Layout
│                   ├── Header (always visible)
│                   ├── [Current Page] (changes based on URL)
│                   └── Footer (always visible)
```

### 3. The "@/" Import Alias

You'll see imports like:
```typescript
import { Button } from '@/components/common';
```

The `@/` is a shortcut that means "start from the `src/` folder". This is configured in `tsconfig.json`.

Without the alias, you'd have to write:
```typescript
import { Button } from '../../../components/common';  // Ugly!
```

---

## Troubleshooting

### "The page is blank!"

**Check these things:**
1. Is the terminal still running `npm run dev`?
2. Open browser DevTools (F12) → Console tab → Look for red error messages
3. Did you save your files? (Check for the dot on the file tab in VS Code)

### "Module not found" error

You're importing a file that doesn't exist yet. Either:
- Create the file
- Comment out the import until you build that component

### "npm run dev" shows errors

Read the error message! Common issues:
- Missing `node_modules` → Run `npm install`
- Syntax error in your code → The error shows the file and line number

### Browser shows old content

Try:
1. Hard refresh: `Ctrl+Shift+R` (Windows) or `Cmd+Shift+R` (Mac)
2. Clear cache: DevTools → Network tab → Check "Disable cache"

---

## File Structure Reference

```
frontend/
├── index.html          ← The one and only HTML file
├── package.json        ← Lists dependencies and scripts
├── vite.config.ts      ← Vite bundler configuration
├── tsconfig.json       ← TypeScript configuration
└── src/
    ├── main.tsx        ← React entry point (mounts App)
    ├── App.tsx         ← Root component with routing
    ├── vite-env.d.ts   ← TypeScript types for Vite
    │
    ├── components/     ← Reusable building blocks
    │   ├── common/     ← Generic components (Button, Input, Modal)
    │   ├── layout/     ← Layout components (Header, Footer)
    │   └── rewards/    ← Feature-specific (RewardCard)
    │
    ├── pages/          ← Full page components
    │   ├── Home/       ← HomePage
    │   ├── Auth/       ← LoginPage, RegisterPage
    │   ├── Rewards/    ← RewardsPage
    │   ├── Cart/       ← CartPage
    │   └── Admin/      ← Admin pages
    │
    ├── context/        ← React Context providers
    │   ├── AuthContext.tsx
    │   ├── CartContext.tsx
    │   └── ToastContext.tsx
    │
    ├── services/       ← API communication
    │   ├── api.ts      ← Base HTTP client
    │   └── authService.ts
    │
    ├── types/          ← TypeScript interfaces
    │   └── models.ts   ← User, Reward, Order types
    │
    ├── utils/          ← Helper functions
    │   ├── formatters.ts
    │   └── validators.ts
    │
    └── styles/         ← Global CSS
        └── index.css
```

---

## Quick Commands Reference

| Command | What It Does |
|---------|--------------|
| `npm install` | Install dependencies (first time or after pulling changes) |
| `npm run dev` | Start development server with hot reload |
| `npm run build` | Create production build in `dist/` folder |
| `npm run preview` | Preview production build locally |
| `npm run lint` | Check code for style issues |

---

## Ready to Start!

Now that you understand how everything connects, proceed to [STORY-001: Create index.html](STORY-001-index-html.md) to build the foundation!

---

## Learning Objectives

After reading this story, you should understand:
- [ ] The connection between index.html → main.tsx → App.tsx → Pages → Components
- [ ] How to start the development server and view your work
- [ ] Why the page might be blank early on (and that it's okay!)
- [ ] What a Single Page Application (SPA) is
- [ ] The purpose of each folder in the `src/` directory
