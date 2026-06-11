import { Link, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '@/auth/useAuth';

/** Authenticated app chrome: top bar with branding, user identity, and logout. */
export function AppLayout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    navigate('/login', { replace: true });
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <header className="border-b border-gray-200 bg-white">
        <div className="mx-auto flex max-w-6xl items-center justify-between px-4 py-3">
          <Link to="/dashboard" className="text-lg font-bold tracking-tight text-blue-700">
            Quantifeel
          </Link>
          <div className="flex items-center gap-4 text-sm">
            {user && (
              <span className="text-gray-600">
                {user.email}
                <span className="ml-2 rounded bg-gray-100 px-1.5 py-0.5 text-xs text-gray-500">
                  {user.role}
                </span>
              </span>
            )}
            <button
              onClick={handleLogout}
              className="rounded-md border border-gray-300 px-3 py-1.5 font-medium text-gray-700 hover:bg-gray-50"
            >
              Sign out
            </button>
          </div>
        </div>
      </header>
      <main className="mx-auto max-w-6xl px-4 py-6">
        <Outlet />
      </main>
    </div>
  );
}
