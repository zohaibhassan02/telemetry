import type { Reading } from '@/types';
import { SHOCK_THRESHOLD_G } from './thresholds';

/** The numeric fields of a Reading that we plot — keyof keeps this honest against the type. */
type MetricKey = Extract<keyof Reading, 'shockGForce' | 'tiltDegrees' | 'temperatureC' | 'pressurePsi'>;

export interface MetricConfig {
  key: MetricKey;
  label: string;
  unit: string;
  color: string;
  /** Drawn as a dashed reference line when present (only shock has a limit today). */
  threshold?: number;
}

/** Drives the four time-series charts on the sensor detail page, in display order. */
export const METRICS: MetricConfig[] = [
  { key: 'shockGForce', label: 'Shock', unit: 'g', color: '#6366f1', threshold: SHOCK_THRESHOLD_G },
  { key: 'tiltDegrees', label: 'Tilt', unit: '°', color: '#0ea5e9' },
  { key: 'temperatureC', label: 'Temperature', unit: '°C', color: '#f59e0b' },
  { key: 'pressurePsi', label: 'Pressure', unit: 'psi', color: '#10b981' },
];
