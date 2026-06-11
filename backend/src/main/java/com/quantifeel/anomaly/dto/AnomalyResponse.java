package com.quantifeel.anomaly.dto;

import com.quantifeel.reading.SensorReading;
import java.time.Instant;

/**
 * A reading flagged as anomalous because its shock exceeded the configured
 * threshold. Carries the threshold alongside the measured value so the UI can
 * show "by how much" without hardcoding the limit a second time.
 */
public record AnomalyResponse(
        Long readingId,
        Instant timestamp,
        double shockGForce,
        double threshold) {

    public static AnomalyResponse from(SensorReading reading, double threshold) {
        return new AnomalyResponse(
                reading.getId(),
                reading.getTimestamp(),
                reading.getShockGForce(),
                threshold);
    }
}
