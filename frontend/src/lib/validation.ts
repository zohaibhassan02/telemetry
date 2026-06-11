// Client-side validation that mirrors the backend Bean Validation constraints
// (RegisterRequest: @Email, password @Size(min=8,max=100)). This is a UX
// fast-path only — the server remains the source of truth and its fieldErrors
// are surfaced too.

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export function validateEmail(email: string): string | undefined {
  if (!email.trim()) return 'Email is required';
  if (!EMAIL_RE.test(email)) return 'Enter a valid email address';
  return undefined;
}

/** Login only needs a non-empty password; the server checks the rest. */
export function validateLoginPassword(password: string): string | undefined {
  if (!password) return 'Password is required';
  return undefined;
}

/** Registration enforces the backend's 8–100 character rule up front. */
export function validateRegisterPassword(password: string): string | undefined {
  if (!password) return 'Password is required';
  if (password.length < 8) return 'Password must be at least 8 characters';
  if (password.length > 100) return 'Password must be at most 100 characters';
  return undefined;
}
