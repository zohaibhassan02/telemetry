package com.quantifeel.anomaly;

import com.quantifeel.anomaly.dto.AnomalyResponse;
import com.quantifeel.common.ResourceNotFoundException;
import com.quantifeel.reading.ReadingWindow;
import com.quantifeel.reading.SensorReadingRepository;
import com.quantifeel.sensor.SensorRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Flags readings whose shock force exceeds {@link #SHOCK_THRESHOLD_G}. This is
 * the read-side of build-plan step 6 — a simple threshold rule, deliberately
 * kept here (not a config table) until product needs per-line tuning. The
 * frontend mirrors this constant in {@code lib/thresholds.ts}; keep them in sync.
 */
@Service
@Transactional(readOnly = true)
public class AnomalyService {

    /** Shock above this (in g) is anomalous. Mirrored in the frontend threshold lib. */
    public static final double SHOCK_THRESHOLD_G = 5.0;

    private final SensorReadingRepository readings;
    private final SensorRepository sensors;
    private final Clock clock;

    public AnomalyService(SensorReadingRepository readings, SensorRepository sensors, Clock clock) {
        this.readings = readings;
        this.sensors = sensors;
        this.clock = clock;
    }

    /** Flagged readings for a sensor over the given window, newest first. 404s if the sensor is unknown. */
    public List<AnomalyResponse> forWindow(Long sensorId, ReadingWindow window) {
        if (!sensors.existsById(sensorId)) {
            throw ResourceNotFoundException.of("Sensor", sensorId);
        }
        Instant now = clock.instant();
        Instant from = now.minus(window.duration());
        return readings
                .findBySensorIdAndTimestampBetweenAndShockGForceGreaterThanOrderByTimestampDesc(
                        sensorId, from, now, SHOCK_THRESHOLD_G)
                .stream()
                .map(reading -> AnomalyResponse.from(reading, SHOCK_THRESHOLD_G))
                .toList();
    }
}
