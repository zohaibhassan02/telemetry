// Mirrors backend sensor DTOs (com.quantifeel.sensor.dto).

export type SensorStatus = 'ACTIVE' | 'INACTIVE' | 'FAULT';

/** Matches SensorResponse — carries the owning line's id and name for the dashboard. */
export interface Sensor {
  id: number;
  name: string;
  lineId: number;
  lineName: string;
  status: SensorStatus;
}

/** Matches SensorRequest (create/update payload). */
export interface SensorRequest {
  name: string;
  lineId: number;
  status: SensorStatus;
}

/** Matches ProductionLineResponse. */
export interface ProductionLine {
  id: number;
  name: string;
  facility: string;
}

/** Matches ProductionLineRequest. */
export interface ProductionLineRequest {
  name: string;
  facility: string;
}
