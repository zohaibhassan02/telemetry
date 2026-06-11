package com.quantifeel.reading;

import static org.assertj.core.api.Assertions.assertThat;

import com.quantifeel.RepositoryTest;
import com.quantifeel.sensor.ProductionLine;
import com.quantifeel.sensor.Sensor;
import com.quantifeel.sensor.SensorStatus;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

@RepositoryTest
class SensorReadingRepositoryTest {

    @Autowired
    private SensorReadingRepository readings;

    @Autowired
    private TestEntityManager em;

    private Sensor persistSensor() {
        ProductionLine line = em.persist(new ProductionLine("Line A", "Halifax"));
        return em.persist(new Sensor("Shock-01", line, SensorStatus.ACTIVE));
    }

    @Test
    void persistsReadingWithAllMetrics() {
        Sensor sensor = persistSensor();
        Instant now = Instant.parse("2026-06-10T12:00:00Z");

        SensorReading saved = readings.save(
                new SensorReading(sensor, now, 1.5, 3.2, 21.0, 14.7));
        em.flush();
        em.clear();

        SensorReading reloaded = readings.findById(saved.getId()).orElseThrow();
        assertThat(reloaded.getShockGForce()).isEqualTo(1.5);
        assertThat(reloaded.getTiltDegrees()).isEqualTo(3.2);
        assertThat(reloaded.getTemperatureC()).isEqualTo(21.0);
        assertThat(reloaded.getPressurePsi()).isEqualTo(14.7);
        assertThat(reloaded.getTimestamp()).isEqualTo(now);
    }

    @Test
    void queriesByTimeWindowNewestFirst() {
        Sensor sensor = persistSensor();
        Instant base = Instant.parse("2026-06-10T00:00:00Z");
        // t0 (out, before window), t1, t2, t3 (in window), t4 (out, after window)
        readings.save(new SensorReading(sensor, base, 1, 1, 1, 1));
        readings.save(new SensorReading(sensor, base.plus(1, ChronoUnit.HOURS), 2, 2, 2, 2));
        readings.save(new SensorReading(sensor, base.plus(2, ChronoUnit.HOURS), 3, 3, 3, 3));
        readings.save(new SensorReading(sensor, base.plus(3, ChronoUnit.HOURS), 4, 4, 4, 4));
        readings.save(new SensorReading(sensor, base.plus(10, ChronoUnit.HOURS), 5, 5, 5, 5));
        em.flush();

        var window = readings.findBySensorIdAndTimestampBetweenOrderByTimestampDesc(
                sensor.getId(),
                base.plus(1, ChronoUnit.HOURS),
                base.plus(3, ChronoUnit.HOURS));

        // Inclusive bounds -> t1, t2, t3, returned newest first.
        assertThat(window)
                .extracting(SensorReading::getShockGForce)
                .containsExactly(4.0, 3.0, 2.0);
    }

    @Test
    void scopesReadingsToTheGivenSensor() {
        Sensor sensorA = persistSensor();
        Sensor sensorB = persistSensor();
        Instant now = Instant.parse("2026-06-10T12:00:00Z");
        readings.save(new SensorReading(sensorA, now, 1, 1, 1, 1));
        readings.save(new SensorReading(sensorB, now, 2, 2, 2, 2));
        em.flush();

        assertThat(readings.findBySensorIdOrderByTimestampDesc(sensorA.getId())).hasSize(1);
    }

    @Test
    void flagsOnlyReadingsAboveShockThresholdNewestFirst() {
        Sensor sensor = persistSensor();
        Instant base = Instant.parse("2026-06-10T00:00:00Z");
        // shock 2 and 4 are below the 5.0 threshold; 6 and 8 are above it.
        readings.save(new SensorReading(sensor, base, 2, 1, 1, 1));
        readings.save(new SensorReading(sensor, base.plus(1, ChronoUnit.HOURS), 6, 1, 1, 1));
        readings.save(new SensorReading(sensor, base.plus(2, ChronoUnit.HOURS), 4, 1, 1, 1));
        readings.save(new SensorReading(sensor, base.plus(3, ChronoUnit.HOURS), 8, 1, 1, 1));
        em.flush();

        var flagged = readings.findBySensorIdAndTimestampBetweenAndShockGForceGreaterThanOrderByTimestampDesc(
                sensor.getId(), base, base.plus(10, ChronoUnit.HOURS), 5.0);

        // Only the two above-threshold readings, newest first.
        assertThat(flagged)
                .extracting(SensorReading::getShockGForce)
                .containsExactly(8.0, 6.0);
    }

    @Test
    void findsTheLatestReadingForEachSensor() {
        Sensor sensorA = persistSensor();
        Sensor sensorB = persistSensor();
        Instant base = Instant.parse("2026-06-10T00:00:00Z");
        readings.save(new SensorReading(sensorA, base, 1, 1, 1, 1));
        readings.save(new SensorReading(sensorA, base.plus(2, ChronoUnit.HOURS), 9, 1, 1, 1)); // latest for A
        readings.save(new SensorReading(sensorB, base.plus(1, ChronoUnit.HOURS), 7, 1, 1, 1)); // only B
        em.flush();

        var latest = readings.findLatestPerSensor();

        // One row per sensor, each that sensor's most recent reading.
        assertThat(latest)
                .extracting(SensorReading::getShockGForce)
                .containsExactlyInAnyOrder(9.0, 7.0);
    }
}
