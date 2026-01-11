import react from '@vitejs/plugin-react';
import path from 'path';
import { defineConfig } from 'vite';

/**
 * ═══════════════════════════════════════════════════════════════════════════════
 * INSTRUCTOR NOTES - Vite Configuration
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * Vite is a modern build tool that provides:
 * 1. Fast development server with Hot Module Replacement (HMR)
 * 2. Optimized production builds with Rollup
 * 3. Native ES modules support
 * 
 * Key Configuration:
 * - Path aliases: Allow importing with @/components instead of relative paths
 * - Proxy: Routes /api requests to backend during development
 * ═══════════════════════════════════════════════════════════════════════════════
 */
export default defineConfig({
  plugins: [react()],
  
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src'),
      '@components': path.resolve(__dirname, './src/components'),
      '@pages': path.resolve(__dirname, './src/pages'),
      '@services': path.resolve(__dirname, './src/services'),
      '@hooks': path.resolve(__dirname, './src/hooks'),
      '@context': path.resolve(__dirname, './src/context'),
      '@utils': path.resolve(__dirname, './src/utils'),
      '@types': path.resolve(__dirname, './src/types'),
    },
  },
  
  server: {
    port: 3000,
    // Proxy API requests to backend during development
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
  
  build: {
    outDir: 'dist',
    sourcemap: true,
  },
});
