// Single source of truth for the persisted JWT. AuthContext owns the in-memory
// session; this module owns the localStorage side so the axios interceptor can
// read the token without importing React.

const TOKEN_KEY = 'quantifeel.token';

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function setToken(token: string): void {
  localStorage.setItem(TOKEN_KEY, token);
}

export function clearToken(): void {
  localStorage.removeItem(TOKEN_KEY);
}
