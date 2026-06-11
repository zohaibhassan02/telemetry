import { Link } from 'react-router-dom';
import { StatusBadge } from './StatusBadge';
import { formatTimestamp } from '@/lib/format';
import { SHOCK_THRESHOLD_G } from '@/lib/thresholds';
import type { LatestReading, Sensor } from '@/types';

interface SensorCardProps {
  sensor: Sensor;
  latest?: LatestReading;
}

/** Dashboard tile: identity, line, status, and the latest shock reading. Links to detail. */
export function SensorCard({ sensor, latest }: SensorCardProps) {
  const breached = latest !== undefined && latest.shockGForce > SHOCK_THRESHOLD_G;

  return (
    <Link
      to={`/sensors/${sensor.id}`}
      className="group flex flex-col justify-between rounded-xl border border-gray-200 bg-white p-5 transition hover:border-gray-300 hover:shadow-sm"
    >
      <div className="flex items-start justify-between gap-3">
        <div className="min-w-0">
          <h2 className="truncate font-semibold text-gray-900 group-hover:text-blue-700">
            {sensor.name}
          </h2>
          <p className="truncate text-sm text-gray-500">{sensor.lineName}</p>
        </div>
        <StatusBadge status={sensor.status} />
      </div>

      <div className="mt-6 flex items-end justify-between">
        <div>
          <p className="text-xs font-medium uppercase tracking-wide text-gray-400">Last shock</p>
          {latest ? (
            <p
              className={`text-2xl font-semibold tabular-nums ${
                breached ? 'text-red-600' : 'text-gray-900'
              }`}
            >
              {latest.shockGForce.toFixed(2)}
              <span className="ml-1 text-sm font-normal text-gray-400">g</span>
            </p>
          ) : (
            <p className="text-2xl font-semibold text-gray-300">—</p>
          )}
        </div>
        {latest && <p className="text-xs text-gray-400">{formatTimestamp(latest.timestamp)}</p>}
      </div>
    </Link>
  );
}
