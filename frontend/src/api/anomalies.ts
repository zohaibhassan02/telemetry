import { http } from '@/lib/http';
import type { Anomaly, TimeWindow } from '@/types';

/** Typed client for /api/sensors/:id/anomalies — readings above the shock threshold. */
export const anomaliesApi = {
  async forSensor(sensorId: number, window: TimeWindow): Promise<Anomaly[]> {
    const { data } = await http.get<Anomaly[]>(`/sensors/${sensorId}/anomalies`, {
      params: { window },
    });
    return data;
  },
};
