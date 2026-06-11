import { describe, expect, it } from 'vitest';
import {
  validateEmail,
  validateLoginPassword,
  validateRegisterPassword,
} from './validation';

describe('validateEmail', () => {
  it('accepts a well-formed address', () => {
    expect(validateEmail('op@quantifeel.io')).toBeUndefined();
  });

  it('rejects empty and malformed input', () => {
    expect(validateEmail('')).toBe('Email is required');
    expect(validateEmail('not-an-email')).toBe('Enter a valid email address');
    expect(validateEmail('missing@domain')).toBe('Enter a valid email address');
  });
});

describe('validateRegisterPassword', () => {
  it('enforces the backend 8–100 char rule', () => {
    expect(validateRegisterPassword('')).toBe('Password is required');
    expect(validateRegisterPassword('short')).toBe('Password must be at least 8 characters');
    expect(validateRegisterPassword('a'.repeat(101))).toBe(
      'Password must be at most 100 characters',
    );
    expect(validateRegisterPassword('longenough')).toBeUndefined();
  });
});

describe('validateLoginPassword', () => {
  it('only requires non-empty', () => {
    expect(validateLoginPassword('')).toBe('Password is required');
    expect(validateLoginPassword('x')).toBeUndefined();
  });
});
