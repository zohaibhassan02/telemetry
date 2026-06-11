import { http } from '@/lib/http';
import type { AuthResponse, LoginRequest, RegisterRequest } from '@/types';

/** Typed client for POST /api/auth/*. */
export const authApi = {
  /** Registers a new OPERATOR account and returns an issued token (201). */
  async register(request: RegisterRequest): Promise<AuthResponse> {
    const { data } = await http.post<AuthResponse>('/auth/register', request);
    return data;
  },

  /** Exchanges credentials for a token (200), or 401 on bad credentials. */
  async login(request: LoginRequest): Promise<AuthResponse> {
    const { data } = await http.post<AuthResponse>('/auth/login', request);
    return data;
  },
};
