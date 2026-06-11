import { sensorsApi } from '@/api/sensors';
import { readingsApi } from '@/api/readings';
import { Alert } from '@/components/Alert';
import { SensorCard } from '@/components/SensorCard';
import { useAsync } from '@/hooks/useAsync';
import type { LatestReading } from '@/types';

/**
 * Sensor fleet overview: a responsive grid of cards showing each sensor's
 * identity, line, current status, and latest shock reading. Sensors and the
 * batched latest-readings are fetched in parallel, then joined by sensor id.
 */
export function DashboardPage() {
  const { data, loading, error, reload } = useAsync(async () => {
    const [sensors, latest] = await Promise.all([sensorsApi.list(), readingsApi.latest()]);
    return { sensors, latest };
  });

  const latestBySensor = new Map<number, LatestReading>(
    (data?.latest ?? []).map((reading) => [reading.sensorId, reading]),
  );
  const sensors = data?.sensors ?? [];

  return (
    <div className="space-y-5">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-xl font-semibold text-gray-900">Sensors</h1>
          <p className="text-sm text-gray-500">Current status across all production lines</p>
        </div>
        <button
          type="button"
          onClick={reload}
          className="rounded-md border border-gray-300 px-3 py-1.5 text-sm font-medium text-gray-700 transition hover:bg-gray-50"
        >
          Refresh
        </button>
      </div>

      {error && <Alert message={error} />}

      {loading ? (
        <p className="py-12 text-center text-sm text-gray-500">Loading sensors…</p>
      ) : sensors.length > 0 ? (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {sensors.map((sensor) => (
            <SensorCard key={sensor.id} sensor={sensor} latest={latestBySensor.get(sensor.id)} />
          ))}
        </div>
      ) : (
        !error && (
          <div className="rounded-xl border border-dashed border-gray-300 bg-white py-12 text-center">
            <p className="text-sm text-gray-500">No sensors yet.</p>
            <p className="mt-1 text-xs text-gray-400">
              An admin can add sensors once production lines are configured.
            </p>
          </div>
        )
      )}
    </div>
  );
}
