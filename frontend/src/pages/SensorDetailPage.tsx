import { useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { anomaliesApi } from '@/api/anomalies';
import { readingsApi } from '@/api/readings';
import { sensorsApi } from '@/api/sensors';
import { Alert } from '@/components/Alert';
import { MetricChart } from '@/components/MetricChart';
import { StatusBadge } from '@/components/StatusBadge';
import { WindowToggle } from '@/components/WindowToggle';
import { useAsync } from '@/hooks/useAsync';
import { formatTimestamp } from '@/lib/format';
import { METRICS } from '@/lib/metrics';
import { SHOCK_THRESHOLD_G } from '@/lib/thresholds';
import type { Anomaly, TimeWindow } from '@/types';

/**
 * Sensor detail: identity header, a 24h/7d/30d window toggle, four time-series
 * charts (shock, tilt, temperature, pressure), and a flagged-anomalies table.
 * Sensor identity loads once; the series + anomalies refetch when the window changes.
 */
export function SensorDetailPage() {
  const { id } = useParams<{ id: string }>();
  const sensorId = Number(id);
  const validId = Number.isInteger(sensorId) && sensorId > 0;
  const [window, setWindow] = useState<TimeWindow>('24h');

  const sensorQuery = useAsync(() => sensorsApi.get(sensorId), [sensorId]);
  const seriesQuery = useAsync(
    () =>
      Promise.all([
        readingsApi.forSensor(sensorId, window),
        anomaliesApi.forSensor(sensorId, window),
      ]).then(([readings, anomalies]) => ({ readings, anomalies })),
    [sensorId, window],
  );

  if (!validId) {
    return <Alert message="Invalid sensor id." />;
  }

  const sensor = sensorQuery.data;
  const readings = seriesQuery.data?.readings ?? [];
  const anomalies = seriesQuery.data?.anomalies ?? [];

  return (
    <div className="space-y-5">
      <Link to="/dashboard" className="text-sm text-blue-600 hover:underline">
        ← Back to dashboard
      </Link>

      {sensorQuery.error && <Alert message={sensorQuery.error} />}

      {sensorQuery.loading ? (
        <p className="py-12 text-center text-sm text-gray-500">Loading sensor…</p>
      ) : sensor ? (
        <>
          <div className="flex flex-wrap items-start justify-between gap-4 rounded-xl border border-gray-200 bg-white p-6">
            <div>
              <h1 className="text-xl font-semibold text-gray-900">{sensor.name}</h1>
              <p className="text-sm text-gray-500">{sensor.lineName}</p>
              <div className="mt-2">
                <StatusBadge status={sensor.status} />
              </div>
            </div>
            <WindowToggle value={window} onChange={setWindow} />
          </div>

          {seriesQuery.error && <Alert message={seriesQuery.error} />}

          <section className="space-y-3">
            <div className="flex items-center gap-2">
              <h2 className="text-sm font-semibold text-gray-900">Telemetry</h2>
              {seriesQuery.loading && <span className="text-xs text-gray-400">updating…</span>}
            </div>
            <div className="grid gap-4 lg:grid-cols-2">
              {METRICS.map((metric) => (
                <MetricChart key={metric.key} metric={metric} data={readings} window={window} />
              ))}
            </div>
          </section>

          <AnomalyTable anomalies={anomalies} loading={seriesQuery.loading} />
        </>
      ) : null}
    </div>
  );
}

interface AnomalyTableProps {
  anomalies: Anomaly[];
  loading: boolean;
}

function AnomalyTable({ anomalies, loading }: AnomalyTableProps) {
  return (
    <section className="overflow-hidden rounded-xl border border-gray-200 bg-white">
      <div className="flex items-center justify-between border-b border-gray-100 px-5 py-3">
        <div>
          <h2 className="text-sm font-semibold text-gray-900">Flagged anomalies</h2>
          <p className="text-xs text-gray-500">
            Readings above the {SHOCK_THRESHOLD_G} g shock threshold
          </p>
        </div>
        {anomalies.length > 0 && (
          <span className="rounded-full bg-red-50 px-2.5 py-0.5 text-xs font-medium text-red-700">
            {anomalies.length} flagged
          </span>
        )}
      </div>

      {loading ? (
        <p className="px-5 py-8 text-center text-sm text-gray-400">Loading…</p>
      ) : anomalies.length === 0 ? (
        <p className="px-5 py-8 text-center text-sm text-gray-400">
          No anomalies in this window.
        </p>
      ) : (
        <table className="min-w-full divide-y divide-gray-100 text-sm">
          <thead className="bg-gray-50 text-left text-xs uppercase tracking-wide text-gray-500">
            <tr>
              <th className="px-5 py-2.5 font-medium">Timestamp</th>
              <th className="px-5 py-2.5 font-medium">Shock</th>
              <th className="px-5 py-2.5 font-medium">Over threshold</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-gray-100">
            {anomalies.map((anomaly) => (
              <tr key={anomaly.readingId} className="hover:bg-gray-50">
                <td className="px-5 py-2.5 text-gray-600">{formatTimestamp(anomaly.timestamp)}</td>
                <td className="px-5 py-2.5 font-medium tabular-nums text-red-600">
                  {anomaly.shockGForce.toFixed(2)} g
                </td>
                <td className="px-5 py-2.5 tabular-nums text-gray-500">
                  +{(anomaly.shockGForce - anomaly.threshold).toFixed(2)} g
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  );
}
