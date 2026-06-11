// Mirrors backend reading/anomaly DTOs (com.quantifeel.reading.dto, com.quantifeel.anomaly.dto).

/** Look-back windows offered by the detail page toggle; sent as the `window` query param. */
export type TimeWindow = '24h' | '7d' | '30d';

/** Matches ReadingResponse. `timestamp` is an ISO-8601 instant. */
export interface Reading {
  id: number;
  timestamp: string;
  shockGForce: number;
  tiltDegrees: number;
  temperatureC: number;
  pressurePsi: number;
}

/** Matches LatestReadingResponse — the headline figure for each dashboard card. */
export interface LatestReading {
  sensorId: number;
  timestamp: string;
  shockGForce: number;
}

/** Matches AnomalyResponse — a reading flagged for exceeding the shock threshold. */
export interface Anomaly {
  readingId: number;
  timestamp: string;
  shockGForce: number;
  threshold: number;
}
