package com.quantifeel.sensor;

/**
 * Operational state of a sensor. Stored explicitly as a column and set via
 * CRUD — it is NOT derived from incoming readings.
 */
public enum SensorStatus {
    ACTIVE,
    INACTIVE,
    FAULT
}
