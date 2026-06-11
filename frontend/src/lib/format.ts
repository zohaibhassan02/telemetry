import type { TimeWindow } from '@/types';

/** Compact axis tick: time-of-day for the 24h window, month/day for longer ones. */
export function formatTick(iso: string, window: TimeWindow): string {
  const date = new Date(iso);
  if (window === '24h') {
    return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  }
  return date.toLocaleDateString([], { month: 'short', day: 'numeric' });
}

/** Full, human-readable timestamp for tooltips and tables. */
export function formatTimestamp(iso: string): string {
  return new Date(iso).toLocaleString([], {
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}
