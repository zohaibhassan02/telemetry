import { useState, type FormEvent } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { authApi } from '@/api/auth';
import { useAuth } from '@/auth/useAuth';
import { Alert } from '@/components/Alert';
import { AuthCard } from '@/components/AuthCard';
import { Button } from '@/components/Button';
import { TextField } from '@/components/TextField';
import { normalizeError } from '@/lib/http';
import { validateEmail, validateLoginPassword } from '@/lib/validation';

interface FieldErrors {
  email?: string;
  password?: string;
}

interface LocationState {
  from?: { pathname: string };
}

export function LoginPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const { setSession } = useAuth();

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({});
  const [formError, setFormError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  // Where to land after login: the guarded route the user came from, or /dashboard.
  const fromState = location.state as LocationState | null;
  const fromQuery = new URLSearchParams(location.search).get('from');
  const redirectTo = fromState?.from?.pathname ?? fromQuery ?? '/dashboard';

  function validate(): boolean {
    const errors: FieldErrors = {
      email: validateEmail(email),
      password: validateLoginPassword(password),
    };
    setFieldErrors(errors);
    return !errors.email && !errors.password;
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setFormError(null);
    if (!validate()) return;

    setSubmitting(true);
    try {
      const auth = await authApi.login({ email: email.trim(), password });
      setSession(auth);
      navigate(redirectTo, { replace: true });
    } catch (err) {
      const normalized = normalizeError(err);
      // Bad credentials come back as 401 with a generic message; show it as-is.
      if (normalized.status === 401) {
        setFormError('Invalid email or password.');
      } else {
        setFormError(normalized.message);
      }
      // Surface any server-side field errors too.
      if (Object.keys(normalized.fieldErrors).length > 0) {
        setFieldErrors((prev) => ({ ...prev, ...normalized.fieldErrors }));
      }
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <AuthCard
      title="Sign in"
      subtitle="Access your sensor dashboard"
      footer={
        <>
          No account?{' '}
          <Link to="/register" className="font-medium text-blue-600 hover:underline">
            Create one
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
          autoComplete="current-password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          error={fieldErrors.password}
          disabled={submitting}
        />
        <Button type="submit" loading={submitting}>
          Sign in
        </Button>
      </form>
    </AuthCard>
  );
}
