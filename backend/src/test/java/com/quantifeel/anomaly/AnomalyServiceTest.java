package com.quantifeel.anomaly;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.quantifeel.anomaly.dto.AnomalyResponse;
import com.quantifeel.common.ResourceNotFoundException;
import com.quantifeel.reading.ReadingWindow;
import com.quantifeel.reading.SensorReading;
import com.quantifeel.reading.SensorReadingRepository;
import com.quantifeel.sensor.SensorRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class AnomalyServiceTest {

    private static final Instant NOW = Instant.parse("2026-06-10T12:00:00Z");

    private final SensorReadingRepository readings = org.mockito.Mockito.mock(SensorReadingRepository.class);
    private final SensorRepository sensors = org.mockito.Mockito.mock(SensorRepository.class);
    private final AnomalyService service =
            new AnomalyService(readings, sensors, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void queriesAboveThresholdOverWindowAndStampsEachResult() {
        when(sensors.existsById(1L)).thenReturn(true);
        SensorReading flagged = new SensorReading(null, NOW.minusSeconds(600), 7.5, 0, 0, 0);
        when(readings.findBySensorIdAndTimestampBetweenAndShockGForceGreaterThanOrderByTimestampDesc(
                        eq(1L), any(), any(), eq(AnomalyService.SHOCK_THRESHOLD_G)))
                .thenReturn(List.of(flagged));

        List<AnomalyResponse> result = service.forWindow(1L, ReadingWindow.WEEK);

        ArgumentCaptor<Instant> from = ArgumentCaptor.forClass(Instant.class);
        verify(readings).findBySensorIdAndTimestampBetweenAndShockGForceGreaterThanOrderByTimestampDesc(
                eq(1L), from.capture(), eq(NOW), eq(AnomalyService.SHOCK_THRESHOLD_G));
        assertThat(from.getValue()).isEqualTo(NOW.minus(ReadingWindow.WEEK.duration()));
        assertThat(result).singleElement()
                .satisfies(a -> {
                    assertThat(a.shockGForce()).isEqualTo(7.5);
                    assertThat(a.threshold()).isEqualTo(AnomalyService.SHOCK_THRESHOLD_G);
                });
    }

    @Test
    void rejectsUnknownSensor() {
        when(sensors.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.forWindow(99L, ReadingWindow.DAY))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(readings, never())
                .findBySensorIdAndTimestampBetweenAndShockGForceGreaterThanOrderByTimestampDesc(
                        any(), any(), any(), org.mockito.ArgumentMatchers.anyDouble());
    }
}
