package com.quantifeel.reading;

import com.quantifeel.common.ResourceNotFoundException;
import com.quantifeel.reading.dto.LatestReadingResponse;
import com.quantifeel.reading.dto.ReadingResponse;
import com.quantifeel.sensor.SensorRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Read-only queries over telemetry. Resolves the look-back window against an
 * injected {@link Clock} (so window math is deterministic in tests) and maps
 * entities to DTOs in this layer, per the entity-never-crosses-HTTP convention.
 */
@Service
@Transactional(readOnly = true)
public class ReadingService {

    private final SensorReadingRepository readings;
    private final SensorRepository sensors;
    private final Clock clock;

    public ReadingService(SensorReadingRepository readings, SensorRepository sensors, Clock clock) {
        this.readings = readings;
        this.sensors = sensors;
        this.clock = clock;
    }

    /**
     * Readings for a sensor over the given window, oldest-first so charts plot
     * left-to-right in time. 404s if the sensor doesn't exist.
     */
    public List<ReadingResponse> forWindow(Long sensorId, ReadingWindow window) {
        requireSensor(sensorId);
        Instant now = clock.instant();
        Instant from = now.minus(window.duration());
        return readings
                .findBySensorIdAndTimestampBetweenOrderByTimestampDesc(sensorId, from, now)
                .stream()
                .sorted(Comparator.comparing(SensorReading::getTimestamp))
                .map(ReadingResponse::from)
                .toList();
    }

    /** Latest reading per sensor, for the dashboard cards. */
    public List<LatestReadingResponse> latestPerSensor() {
        return readings.findLatestPerSensor().stream().map(LatestReadingResponse::from).toList();
    }

    private void requireSensor(Long sensorId) {
        if (!sensors.existsById(sensorId)) {
            throw ResourceNotFoundException.of("Sensor", sensorId);
        }
    }
}
