/// <reference types="vite/client" />

/**
 * Type definitions for Vite environment variables.
 * This enables TypeScript to understand import.meta.env
 */
interface ImportMetaEnv {
  readonly VITE_API_URL: string;
  readonly DEV: boolean;
  readonly PROD: boolean;
  readonly MODE: string;
}

interface ImportMeta {
  readonly env: ImportMetaEnv;
}
