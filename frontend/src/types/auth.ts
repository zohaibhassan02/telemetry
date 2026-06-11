// Mirrors backend auth DTOs (com.quantifeel.auth.dto). Keep in sync by hand;
// the OpenAPI spec at /swagger-ui is the source of truth if drift appears.

export type Role = 'OPERATOR' | 'ADMIN';

/** Matches RegisterRequest: email + password (8-100 chars). Role is server-assigned. */
export interface RegisterRequest {
  email: string;
  password: string;
}

/** Matches LoginRequest. */
export interface LoginRequest {
  email: string;
  password: string;
}

/** Matches AuthResponse. `tokenType` is always "Bearer". */
export interface AuthResponse {
  token: string;
  tokenType: string;
  expiresInMs: number;
  email: string;
  role: Role;
}
