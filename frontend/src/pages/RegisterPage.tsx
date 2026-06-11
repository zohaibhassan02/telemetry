import { useState, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { authApi } from '@/api/auth';
import { useAuth } from '@/auth/useAuth';
import { Alert } from '@/components/Alert';
import { AuthCard } from '@/components/AuthCard';
import { Button } from '@/components/Button';
import { TextField } from '@/components/TextField';
import { normalizeError } from '@/lib/http';
import { validateEmail, validateRegisterPassword } from '@/lib/validation';

interface FieldErrors {
  email?: string;
  password?: string;
  confirmPassword?: string;
}

export function RegisterPage() {
  const navigate = useNavigate();
  const { setSession } = useAuth();

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({});
  const [formError, setFormError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  function validate(): boolean {
    const errors: FieldErrors = {
      email: validateEmail(email),
      password: validateRegisterPassword(password),
      confirmPassword:
        confirmPassword !== password ? 'Passwords do not match' : undefined,
    };
    setFieldErrors(errors);
    return !errors.email && !errors.password && !errors.confirmPassword;
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setFormError(null);
    if (!validate()) return;

    setSubmitting(true);
    try {
      // Registration returns a token (201), so we sign the user straight in.
      const auth = await authApi.register({ email: email.trim(), password });
      setSession(auth);
      navigate('/dashboard', { replace: true });
    } catch (err) {
      const normalized = normalizeError(err);
      // A duplicate email comes back as 409; map it onto the email field.
      if (normalized.status === 409) {
        setFieldErrors((prev) => ({
          ...prev,
          email: normalized.message || 'An account with this email already exists.',
        }));
      } else if (Object.keys(normalized.fieldErrors).length > 0) {
        setFieldErrors((prev) => ({ ...prev, ...normalized.fieldErrors }));
      } else {
        setFormError(normalized.message);
      }
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <AuthCard
      title="Create account"
      subtitle="Operators can register for dashboard access"
      footer={
        <>
          Already have an account?{' '}
          <Link to="/login" className="font-medium text-blue-600 hover:underline">
            Sign in
          </Link>
        </>
      }
    >
      <form onSubmit={handleSubmit} noValidate className="space-y-4">
        {formError && <Alert message={formError} />}
        <TextField
          label="Email"
          name="email"
          type="email"
          autoComplete="email"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          error={fieldErrors.email}
          disabled={submitting}
        />
        <TextField
          label="Password"
          name="password"
          type="password"
          autoComplete="new-password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          error={fieldErrors.password}
          disabled={submitting}
        />
        <TextField
          label="Confirm password"
          name="confirmPassword"
          type="password"
          autoComplete="new-password"
          value={confirmPassword}
          onChange={(e) => setConfirmPassword(e.target.value)}
          error={fieldErrors.confirmPassword}
          disabled={submitting}
        />
        <Button type="submit" loading={submitting}>
          Create account
        </Button>
      </form>
    </AuthCard>
  );
}
