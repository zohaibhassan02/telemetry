import { createContext } from 'react';
import type { AuthResponse, Role } from '@/types';

export interface AuthUser {
  email: string;
  role: Role;
}

export interface AuthContextValue {
  user: AuthUser | null;
  isAuthenticated: boolean;
  /** Persists the session from a successful login/register response. */
  setSession: (auth: AuthResponse) => void;
  /** Clears the session and the persisted token. */
  logout: () => void;
}

// Kept in its own (component-free) module so the provider file stays
// fast-refresh friendly and the hook can import the context without cycles.
export const AuthContext = createContext<AuthContextValue | undefined>(undefined);
