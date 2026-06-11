package com.quantifeel.reading;

import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SensorReadingRepository extends JpaRepository<SensorReading, Long> {

    /**
     * Readings for a sensor within a time window, newest first. Backed by the
     * {@code (sensor_id, timestamp DESC)} index.
     */
    List<SensorReading> findBySensorIdAndTimestampBetweenOrderByTimestampDesc(
            Long sensorId, Instant from, Instant to);

    List<SensorReading> findBySensorIdOrderByTimestampDesc(Long sensorId);

    /**
     * Readings in a window whose shock exceeds the anomaly threshold, newest
     * first — the source for the flagged-anomalies table. Threshold filtering
     * happens in the query (not in memory) so a wide window doesn't pull every
     * row across the wire; uses the same {@code (sensor_id, timestamp DESC)} index.
     */
    List<SensorReading> findBySensorIdAndTimestampBetweenAndShockGForceGreaterThanOrderByTimestampDesc(
            Long sensorId, Instant from, Instant to, double shockThreshold);

    /**
     * The single most recent reading for every sensor that has any, in one query
     * — powers the dashboard cards without an N+1. A sensor is matched on its own
     * max timestamp; exact-millisecond ties (vanishingly unlikely for distinct
     * physical samples) would yield more than one row for that sensor.
     */
    @Query("""
            SELECT r FROM SensorReading r
            WHERE r.timestamp = (
                SELECT MAX(r2.timestamp) FROM SensorReading r2 WHERE r2.sensor = r.sensor
            )
            """)
    List<SensorReading> findLatestPerSensor();
}
