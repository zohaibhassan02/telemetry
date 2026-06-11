import { http } from '@/lib/http';
import type { LatestReading, Reading, TimeWindow } from '@/types';

/**
 * Typed client for telemetry reads. Available to any authenticated user; the
 * shared http instance attaches the JWT (see CLAUDE.md — components never call
 * axios directly).
 */
export const readingsApi = {
  /** Time-series for a sensor over the given window, oldest-first for charting. */
  async forSensor(sensorId: number, window: TimeWindow): Promise<Reading[]> {
    const { data } = await http.get<Reading[]>(`/sensors/${sensorId}/readings`, {
      params: { window },
    });
    return data;
  },

  /** Latest reading per sensor, batched for the dashboard cards. */
  async latest(): Promise<LatestReading[]> {
    const { data } = await http.get<LatestReading[]>('/readings/latest');
    return data;
  },
};
