import { useCallback, useEffect, useState } from 'react';
import { normalizeError } from '@/lib/http';

interface AsyncState<T> {
  data: T | null;
  loading: boolean;
  error: string | null;
  /** Re-runs the async function. */
  reload: () => void;
}

/**
 * Runs an async loader on mount (and on demand via `reload`), tracking
 * loading/error state. `deps` controls when the loader is recreated — pass the
 * values it closes over, like a useEffect dependency array.
 */
export function useAsync<T>(loader: () => Promise<T>, deps: unknown[] = []): AsyncState<T> {
  const [data, setData] = useState<T | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // eslint-disable-next-line react-hooks/exhaustive-deps
  const run = useCallback(loader, deps);

  const execute = useCallback(() => {
    let cancelled = false;
    setLoading(true);
    setError(null);
    run()
      .then((result) => {
        if (!cancelled) setData(result);
      })
      .catch((err) => {
        if (!cancelled) setError(normalizeError(err).message);
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => {
      cancelled = true;
    };
  }, [run]);

  useEffect(execute, [execute]);

  return { data, loading, error, reload: execute };
}
