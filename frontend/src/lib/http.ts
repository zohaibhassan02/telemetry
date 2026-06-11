import axios, { AxiosError } from 'axios';
import type { ApiError } from '@/types';
import { clearToken, getToken } from './token-storage';

/**
 * Shared Axios instance. Every typed client in `api/` builds on this — components
 * never import axios directly (see CLAUDE.md). Base URL is `/api`, which Vite
 * proxies to the Spring Boot backend in dev and which is same-origin in prod.
 */
export const http = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
});

// Attach the bearer token to every outgoing request, if we have one.
http.interceptors.request.use((config) => {
  const token = getToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Auth endpoints legitimately return 401 (bad credentials) — those errors must
// reach the login/register forms, not trigger a redirect. Everything else with
// a 401 means an expired/invalid session: drop the token and bounce to /login.
const AUTH_PATHS = ['/auth/login', '/auth/register'];

http.interceptors.response.use(
  (response) => response,
  (error: AxiosError) => {
    const status = error.response?.status;
    const url = error.config?.url ?? '';
    const isAuthCall = AUTH_PATHS.some((p) => url.includes(p));

    if (status === 401 && !isAuthCall) {
      clearToken();
      if (window.location.pathname !== '/login') {
        // Preserve where the user was so we can return them post-login.
        const from = encodeURIComponent(window.location.pathname + window.location.search);
        window.location.assign(`/login?from=${from}`);
      }
    }
    return Promise.reject(error);
  },
);

/**
 * Normalizes an unknown thrown value into a user-facing message plus any
 * per-field validation errors from the backend's ApiError envelope.
 */
export interface NormalizedError {
  message: string;
  fieldErrors: Record<string, string>;
  status?: number;
}

export function normalizeError(error: unknown): NormalizedError {
  if (axios.isAxiosError(error)) {
    const data = error.response?.data as ApiError | undefined;
    const fieldErrors: Record<string, string> = {};
    if (data?.fieldErrors) {
      for (const fe of data.fieldErrors) {
        fieldErrors[fe.field] = fe.message;
      }
    }
    if (data?.message) {
      return { message: data.message, fieldErrors, status: data.status };
    }
    if (!error.response) {
      return {
        message: 'Cannot reach the server. Is the backend running on :8080?',
        fieldErrors,
      };
    }
    return {
      message: error.message || 'Request failed.',
      fieldErrors,
      status: error.response?.status,
    };
  }
  return { message: 'An unexpected error occurred.', fieldErrors: {} };
}
