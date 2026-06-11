import { useCallback, useMemo, useState, type ReactNode } from 'react';
import type { AuthResponse } from '@/types';
import { identityFromToken, isTokenExpired } from '@/lib/jwt';
import { clearToken, getToken, setToken } from '@/lib/token-storage';
import { AuthContext, type AuthUser } from './auth-context';

/** Reads any persisted token on first load and derives the session from it. */
function initialUser(): AuthUser | null {
  const token = getToken();
  if (!token || isTokenExpired(token)) {
    if (token) clearToken();
    return null;
  }
  return identityFromToken(token);
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<AuthUser | null>(initialUser);

  const setSession = useCallback((auth: AuthResponse) => {
    setToken(auth.token);
    setUser({ email: auth.email, role: auth.role });
  }, []);

  const logout = useCallback(() => {
    clearToken();
    setUser(null);
  }, []);

  const value = useMemo(
    () => ({ user, isAuthenticated: user !== null, setSession, logout }),
    [user, setSession, logout],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
