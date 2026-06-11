/**
 * Anomaly limits, shared across charts and cards (see CLAUDE.md — threshold
 * constants live in lib/). SHOCK_THRESHOLD_G mirrors the backend
 * AnomalyService.SHOCK_THRESHOLD_G; the OpenAPI spec is the source of truth if
 * the two ever drift.
 */
export const SHOCK_THRESHOLD_G = 5.0;
