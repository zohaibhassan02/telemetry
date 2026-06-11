package com.quantifeel.reading;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.quantifeel.common.ResourceNotFoundException;
import com.quantifeel.reading.dto.ReadingResponse;
import com.quantifeel.sensor.SensorRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class ReadingServiceTest {

    private static final Instant NOW = Instant.parse("2026-06-10T12:00:00Z");

    private final SensorReadingRepository readings = org.mockito.Mockito.mock(SensorReadingRepository.class);
    private final SensorRepository sensors = org.mockito.Mockito.mock(SensorRepository.class);
    private final ReadingService service =
            new ReadingService(readings, sensors, Clock.fixed(NOW, ZoneOffset.UTC));

    private SensorReading readingAt(Instant ts, double shock) {
        return new SensorReading(null, ts, shock, 0, 0, 0);
    }

    @Test
    void queriesTheWindowEndingNowAndReturnsPointsOldestFirst() {
        when(sensors.existsById(1L)).thenReturn(true);
        Instant t1 = NOW.minusSeconds(3600);
        Instant t2 = NOW.minusSeconds(1800);
        // Repository contract is newest-first; the service should flip it for charting.
        when(readings.findBySensorIdAndTimestampBetweenOrderByTimestampDesc(eq(1L), any(), any()))
                .thenReturn(List.of(readingAt(t2, 2.0), readingAt(t1, 1.0)));

        List<ReadingResponse> result = service.forWindow(1L, ReadingWindow.DAY);

        ArgumentCaptor<Instant> from = ArgumentCaptor.forClass(Instant.class);
        ArgumentCaptor<Instant> to = ArgumentCaptor.forClass(Instant.class);
        verify(readings).findBySensorIdAndTimestampBetweenOrderByTimestampDesc(eq(1L), from.capture(), to.capture());
        assertThat(to.getValue()).isEqualTo(NOW);
        assertThat(from.getValue()).isEqualTo(NOW.minus(ReadingWindow.DAY.duration()));
        assertThat(result).extracting(ReadingResponse::timestamp).containsExactly(t1, t2);
    }

    @Test
    void rejectsUnknownSensorWithoutQueryingReadings() {
        when(sensors.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.forWindow(99L, ReadingWindow.DAY))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(readings, never())
                .findBySensorIdAndTimestampBetweenOrderByTimestampDesc(any(), any(), any());
    }
}
