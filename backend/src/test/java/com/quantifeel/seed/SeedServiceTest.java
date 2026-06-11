package com.quantifeel.seed;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.quantifeel.anomaly.AnomalyService;
import com.quantifeel.reading.SensorReading;
import com.quantifeel.reading.SensorReadingRepository;
import com.quantifeel.seed.dto.SeedResult;
import com.quantifeel.sensor.ProductionLine;
import com.quantifeel.sensor.Sensor;
import com.quantifeel.sensor.SensorRepository;
import com.quantifeel.sensor.SensorStatus;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.test.util.ReflectionTestUtils;

class SeedServiceTest {

    private static final Instant NOW = Instant.parse("2026-06-10T12:00:00Z");
    // 30 days at 15-minute intervals.
    private static final int EXPECTED_PER_SENSOR = 30 * 24 * 4;

    private final SensorReadingRepository readings = mock(SensorReadingRepository.class);
    private final SensorRepository sensors = mock(SensorRepository.class);
    private final SeedService service =
            new SeedService(readings, sensors, Clock.fixed(NOW, ZoneOffset.UTC));

    private Sensor sensorWithId(long id) {
        Sensor sensor = new Sensor("Sensor-" + id, new ProductionLine("Line", "Plant"), SensorStatus.ACTIVE);
        ReflectionTestUtils.setField(sensor, "id", id);
        return sensor;
    }

    /** Runs generate() and returns every reading handed to saveAll, flattened. */
    private List<SensorReading> runAndCapture() {
        reset(readings);
        when(readings.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

        service.generate();

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<SensorReading>> captor = ArgumentCaptor.forClass(List.class);
        verify(readings, atLeastOnce()).saveAll(captor.capture());
        return captor.getAllValues().stream().flatMap(List::stream).toList();
    }

    @Test
    void wipesExistingReadingsBeforeGenerating() {
        when(sensors.findAll()).thenReturn(List.of(sensorWithId(1L)));
        when(readings.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

        service.generate();

        InOrder order = inOrder(readings);
        order.verify(readings).deleteAllInBatch();
        order.verify(readings, atLeastOnce()).saveAll(any());
    }

    @Test
    void generatesThirtyDaysPerSensorAndReportsCounts() {
        when(sensors.findAll()).thenReturn(List.of(sensorWithId(1L), sensorWithId(2L)));
        when(readings.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

        SeedResult result = service.generate();

        assertThat(result.sensorsSeeded()).isEqualTo(2);
        assertThat(result.readingsCreated()).isEqualTo(2 * EXPECTED_PER_SENSOR);
        assertThat(result.from()).isEqualTo(NOW.minusSeconds(30L * 24 * 3600));
        assertThat(result.to()).isEqualTo(NOW);
    }

    @Test
    void isDeterministicAcrossRuns() {
        when(sensors.findAll()).thenReturn(List.of(sensorWithId(1L), sensorWithId(2L)));

        List<SensorReading> first = runAndCapture();
        List<SensorReading> second = runAndCapture();

        assertThat(second).hasSameSizeAs(first);
        for (int i = 0; i < first.size(); i++) {
            SensorReading a = first.get(i);
            SensorReading b = second.get(i);
            assertThat(b.getTimestamp()).isEqualTo(a.getTimestamp());
            assertThat(b.getShockGForce()).isEqualTo(a.getShockGForce());
            assertThat(b.getTiltDegrees()).isEqualTo(a.getTiltDegrees());
            assertThat(b.getTemperatureC()).isEqualTo(a.getTemperatureC());
            assertThat(b.getPressurePsi()).isEqualTo(a.getPressurePsi());
        }
    }

    @Test
    void producesMostlyBaselineWithSomeAnomalousSpikes() {
        when(sensors.findAll()).thenReturn(List.of(sensorWithId(1L)));

        List<SensorReading> generated = runAndCapture();

        long spikes = generated.stream()
                .filter(r -> r.getShockGForce() > AnomalyService.SHOCK_THRESHOLD_G)
                .count();
        // Spikes are rare (~1%) but present, so the anomaly view has data to show.
        assertThat(spikes).isGreaterThan(0).isLessThan(generated.size() / 10);
    }
}
