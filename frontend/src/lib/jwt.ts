import type { Role } from '@/types';

interface JwtPayload {
  sub?: string;
  role?: string;
  exp?: number;
}

/** Base64url-decodes a JWT payload. Display-only — the backend verifies signatures. */
function decodePayload(token: string): JwtPayload | null {
  const parts = token.split('.');
  if (parts.length !== 3) return null;
  try {
    const base64 = parts[1]!.replace(/-/g, '+').replace(/_/g, '/');
    const json = decodeURIComponent(
      atob(base64)
        .split('')
        .map((c) => '%' + c.charCodeAt(0).toString(16).padStart(2, '0'))
        .join(''),
    );
    return JSON.parse(json) as JwtPayload;
  } catch {
    return null;
  }
}

/** True if the token is structurally valid and not past its `exp`. */
export function isTokenExpired(token: string): boolean {
  const payload = decodePayload(token);
  if (!payload?.exp) return true;
  return Date.now() >= payload.exp * 1000;
}

/** Extracts the display identity from a token, or null if it can't be read. */
export function identityFromToken(
  token: string,
): { email: string; role: Role } | null {
  const payload = decodePayload(token);
  if (!payload?.sub || !payload.role) return null;
  if (payload.role !== 'OPERATOR' && payload.role !== 'ADMIN') return null;
  return { email: payload.sub, role: payload.role };
}
