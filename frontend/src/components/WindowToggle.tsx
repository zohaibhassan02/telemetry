import type { TimeWindow } from '@/types';

const OPTIONS: TimeWindow[] = ['24h', '7d', '30d'];

interface WindowToggleProps {
  value: TimeWindow;
  onChange: (window: TimeWindow) => void;
}

/** Segmented control for the 24h / 7d / 30d time-series windows. */
export function WindowToggle({ value, onChange }: WindowToggleProps) {
  return (
    <div className="inline-flex rounded-lg border border-gray-200 bg-gray-50 p-0.5">
      {OPTIONS.map((option) => {
        const active = option === value;
        return (
          <button
            key={option}
            type="button"
            onClick={() => onChange(option)}
            aria-pressed={active}
            className={[
              'rounded-md px-3 py-1 text-sm font-medium transition',
              active
                ? 'bg-white text-gray-900 shadow-sm'
                : 'text-gray-500 hover:text-gray-700',
            ].join(' ')}
          >
            {option}
          </button>
        );
      })}
    </div>
  );
}
