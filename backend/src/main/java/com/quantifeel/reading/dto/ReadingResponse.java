package com.quantifeel.reading.dto;

import com.quantifeel.reading.SensorReading;
import java.time.Instant;

/**
 * A single telemetry sample over the HTTP boundary. One row per chart point;
 * the four metrics drive the shock / tilt / temperature / pressure charts.
 */
public record ReadingResponse(
        Long id,
        Instant timestamp,
        double shockGForce,
        double tiltDegrees,
        double temperatureC,
        double pressurePsi) {

    public static ReadingResponse from(SensorReading reading) {
        return new ReadingResponse(
                reading.getId(),
                reading.getTimestamp(),
                reading.getShockGForce(),
                reading.getTiltDegrees(),
                reading.getTemperatureC(),
                reading.getPressurePsi());
    }
}
