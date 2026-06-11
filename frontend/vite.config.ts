/// <reference types="vitest/config" />
import { fileURLToPath, URL } from 'node:url';
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [react()],
  resolve: {
    // Mirror the `@/*` -> `src/*` path alias declared in tsconfig.app.json so
    // the bundler resolves the same imports the type-checker does.
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  server: {
    port: 5173,
    proxy: {
      // Forward all /api calls to the Spring Boot backend during dev so the
      // browser sees a same-origin request (no CORS) and the JWT cookie/header
      // round-trips cleanly. The backend already prefixes every route with /api.
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
  test: {
    globals: true,
    environment: 'jsdom',
    setupFiles: './src/test/setup.ts',
    css: true,
  },
});
