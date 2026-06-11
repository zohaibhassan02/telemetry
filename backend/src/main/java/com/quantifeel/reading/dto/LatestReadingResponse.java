package com.quantifeel.reading.dto;

import com.quantifeel.reading.SensorReading;
import java.time.Instant;

/**
 * The most recent reading for a sensor, trimmed to what the dashboard cards
 * show: which sensor, when, and the headline shock figure. Returned in a batch
 * (one per sensor) so the dashboard avoids an N+1 of per-card requests.
 */
public record LatestReadingResponse(
        Long sensorId,
        Instant timestamp,
        double shockGForce) {

    public static LatestReadingResponse from(SensorReading reading) {
        return new LatestReadingResponse(
                reading.getSensor().getId(),
                reading.getTimestamp(),
                reading.getShockGForce());
    }
}
