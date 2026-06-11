package com.quantifeel.seed;

import com.quantifeel.anomaly.AnomalyService;
import com.quantifeel.reading.SensorReading;
import com.quantifeel.reading.SensorReadingRepository;
import com.quantifeel.seed.dto.SeedResult;
import com.quantifeel.sensor.Sensor;
import com.quantifeel.sensor.SensorRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Generates 30 days of synthetic telemetry for every sensor, for local demos
 * (build-plan step 7). Dev profile only — {@link Profile @Profile("dev")} keeps
 * this bean (and the controller that exposes it) out of any other environment.
 *
 * <p>Each sensor's series is driven by a {@link Random} seeded from a fixed base
 * plus the sensor id, so the data is deterministic: the same sensor always gets
 * the same pattern, and a demo replays identically. Existing readings are wiped
 * first so repeated calls don't stack duplicates.
 *
 * <p>Values are normal baselines (low shock, mild tilt, a diurnal temperature
 * swing, steady pressure) with occasional shock spikes pushed above
 * {@link AnomalyService#SHOCK_THRESHOLD_G} so the anomaly view has something to
 * show — the seed and the anomaly rule share that one threshold constant.
 */
@Service
@Profile("dev")
public class SeedService {

    /** Fixed base seed; combined with the sensor id so each sensor is reproducibly distinct. */
    private static final long BASE_SEED = 42L;
    private static final Duration HISTORY = Duration.ofDays(30);
    private static final Duration INTERVAL = Duration.ofMinutes(15);
    /** Probability any single sample is a shock spike above the anomaly threshold. */
    private static final double SPIKE_PROBABILITY = 0.01;
    /** Persist in chunks so a 30-day batch per sensor doesn't balloon the persistence context. */
    private static final int BATCH_SIZE = 1_000;

    private final SensorReadingRepository readings;
    private final SensorRepository sensors;
    private final Clock clock;

    public SeedService(SensorReadingRepository readings, SensorRepository sensors, Clock clock) {
        this.readings = readings;
        this.sensors = sensors;
        this.clock = clock;
    }

    /** Wipes all readings, then regenerates a deterministic 30-day history for every sensor. */
    @Transactional
    public SeedResult generate() {
        readings.deleteAllInBatch();

        Instant now = clock.instant();
        Instant start = now.minus(HISTORY);
        List<Sensor> all = sensors.findAll();

        int created = 0;
        List<SensorReading> batch = new ArrayList<>(BATCH_SIZE);
        for (Sensor sensor : all) {
            // Seed per sensor so its series is reproducible regardless of iteration order.
            Random rnd = new Random(BASE_SEED * 31 + sensor.getId());
            for (Instant ts = start; ts.isBefore(now); ts = ts.plus(INTERVAL)) {
                batch.add(sample(sensor, ts, rnd));
                if (batch.size() >= BATCH_SIZE) {
                    readings.saveAll(batch);
                    created += batch.size();
                    batch = new ArrayList<>(BATCH_SIZE);
                }
            }
        }
        if (!batch.isEmpty()) {
            readings.saveAll(batch);
            created += batch.size();
        }
        return new SeedResult(all.size(), created, start, now);
    }

    /** One sample: a normal baseline, or — with {@link #SPIKE_PROBABILITY} — an anomalous shock spike. */
    private SensorReading sample(Sensor sensor, Instant ts, Random rnd) {
        double shock;
        if (rnd.nextDouble() < SPIKE_PROBABILITY) {
            // Land clearly above the anomaly threshold (~5.5g–12.5g) so it gets flagged.
            shock = AnomalyService.SHOCK_THRESHOLD_G + 0.5 + rnd.nextDouble() * 7.0;
        } else {
            shock = Math.max(0.0, 1.0 + rnd.nextGaussian() * 0.4);
        }
        double tilt = Math.max(0.0, 2.0 + rnd.nextGaussian() * 1.0);

        // Gentle day/night temperature swing around 22°C, plus noise.
        double secondsOfDay = ts.getEpochSecond() % 86_400L;
        double diurnal = 3.0 * Math.sin(2 * Math.PI * secondsOfDay / 86_400.0);
        double temperature = 22.0 + diurnal + rnd.nextGaussian() * 0.5;

        double pressure = 30.0 + rnd.nextGaussian() * 1.5;

        return new SensorReading(
                sensor, ts, round(shock), round(tilt), round(temperature), round(pressure));
    }

    /** Two decimals — physical sensors don't report 15 significant digits. */
    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
