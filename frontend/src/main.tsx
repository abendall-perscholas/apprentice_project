import React from 'react';
import ReactDOM from 'react-dom/client';
import { BrowserRouter } from 'react-router-dom';
import App from './App';
import './styles/index.css';

/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * INSTRUCTOR NOTES - See Module 320: React
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * This is the application entry point where React mounts to the DOM.
 * 
 * Key Concepts:
 * 1. ReactDOM.createRoot() - React 18's concurrent rendering API
 * 2. StrictMode - Development tool that highlights potential problems
 * 3. BrowserRouter - Enables client-side routing with React Router
 * 
 * The rendering flow:
 * main.tsx → App.tsx → Context Providers → Layout → Pages → Components
 * ═══════════════════════════════════════════════════════════════════════════════
 */
ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <BrowserRouter>
      <App />
    </BrowserRouter>
  </React.StrictMode>,
);
