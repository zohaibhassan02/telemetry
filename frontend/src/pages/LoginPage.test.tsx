import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { afterEach, describe, expect, it, vi } from 'vitest';
import { authApi } from '@/api/auth';
import { AuthProvider } from '@/auth/AuthProvider';
import { LoginPage } from './LoginPage';

vi.mock('@/api/auth', () => ({
  authApi: { login: vi.fn(), register: vi.fn() },
}));

function renderLogin() {
  return render(
    <MemoryRouter initialEntries={['/login']}>
      <AuthProvider>
        <LoginPage />
      </AuthProvider>
    </MemoryRouter>,
  );
}

afterEach(() => {
  vi.clearAllMocks();
  localStorage.clear();
});

describe('LoginPage', () => {
  it('shows client-side validation errors and does not call the API', async () => {
    const user = userEvent.setup();
    renderLogin();

    await user.click(screen.getByRole('button', { name: /sign in/i }));

    expect(await screen.findByText('Email is required')).toBeInTheDocument();
    expect(screen.getByText('Password is required')).toBeInTheDocument();
    expect(authApi.login).not.toHaveBeenCalled();
  });

  it('surfaces a friendly message on 401 bad credentials', async () => {
    const user = userEvent.setup();
    vi.mocked(authApi.login).mockRejectedValue({
      isAxiosError: true,
      response: { status: 401, data: { status: 401, message: 'Bad credentials' } },
    });
    renderLogin();

    await user.type(screen.getByLabelText(/email/i), 'op@quantifeel.io');
    await user.type(screen.getByLabelText(/password/i), 'secretpw');
    await user.click(screen.getByRole('button', { name: /sign in/i }));

    expect(await screen.findByRole('alert')).toHaveTextContent('Invalid email or password.');
  });

  it('submits valid credentials to the API', async () => {
    const user = userEvent.setup();
    vi.mocked(authApi.login).mockResolvedValue({
      token: 'jwt',
      tokenType: 'Bearer',
      expiresInMs: 86_400_000,
      email: 'op@quantifeel.io',
      role: 'OPERATOR',
    });
    renderLogin();

    await user.type(screen.getByLabelText(/email/i), 'op@quantifeel.io');
    await user.type(screen.getByLabelText(/password/i), 'secretpw');
    await user.click(screen.getByRole('button', { name: /sign in/i }));

    await waitFor(() =>
      expect(authApi.login).toHaveBeenCalledWith({
        email: 'op@quantifeel.io',
        password: 'secretpw',
      }),
    );
  });
});
