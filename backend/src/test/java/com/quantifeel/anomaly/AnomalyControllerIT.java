package com.quantifeel.anomaly;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.quantifeel.AbstractIntegrationTest;
import com.quantifeel.reading.SensorReading;
import com.quantifeel.sensor.ProductionLine;
import com.quantifeel.sensor.Sensor;
import com.quantifeel.sensor.SensorStatus;
import com.quantifeel.user.Role;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

/**
 * End-to-end coverage for {@code GET /api/sensors/{id}/anomalies}: only readings
 * above {@link AnomalyService#SHOCK_THRESHOLD_G} within the requested window come
 * back, newest first, each stamped with the threshold.
 */
class AnomalyControllerIT extends AbstractIntegrationTest {

    private Sensor seedSensor() {
        ProductionLine line = seedLine();
        return sensors.save(new Sensor("Shock-1", line, SensorStatus.ACTIVE));
    }

    private SensorReading reading(Sensor sensor, Instant timestamp, double shock) {
        return readings.save(new SensorReading(sensor, timestamp, shock, 0, 20, 30));
    }

    @Test
    void anomaliesWithoutTokenReturns401() throws Exception {
        Sensor sensor = seedSensor();

        mockMvc.perform(get("/api/sensors/" + sensor.getId() + "/anomalies"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void returnsOnlyAboveThresholdReadingsNewestFirst() throws Exception {
        Sensor sensor = seedSensor();
        Instant now = Instant.now();
        reading(sensor, now.minusSeconds(1800), 2.0);   // below threshold — excluded
        reading(sensor, now.minusSeconds(3600), 6.5);   // older anomaly
        reading(sensor, now.minusSeconds(600), 8.25);   // newest anomaly

        mockMvc.perform(get("/api/sensors/" + sensor.getId() + "/anomalies")
                        .header(HttpHeaders.AUTHORIZATION, tokenFor("op@quantifeel.io", Role.OPERATOR)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(2)))
                .andExpect(jsonPath("$[0].shockGForce").value(8.25))
                .andExpect(jsonPath("$[0].threshold").value(AnomalyService.SHOCK_THRESHOLD_G))
                .andExpect(jsonPath("$[1].shockGForce").value(6.5));
    }

    @Test
    void excludesAnomaliesOutsideTheWindow() throws Exception {
        Sensor sensor = seedSensor();
        Instant now = Instant.now();
        reading(sensor, now.minusSeconds(2 * 24 * 3600), 9.0); // 2 days ago — outside 24h
        reading(sensor, now.minusSeconds(3600), 7.0);          // within 24h

        mockMvc.perform(get("/api/sensors/" + sensor.getId() + "/anomalies")
                        .param("window", "24h")
                        .header(HttpHeaders.AUTHORIZATION, tokenFor("op@quantifeel.io", Role.OPERATOR)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(1)))
                .andExpect(jsonPath("$[0].shockGForce").value(7.0));
    }

    @Test
    void unknownSensorReturns404() throws Exception {
        mockMvc.perform(get("/api/sensors/9999/anomalies")
                        .header(HttpHeaders.AUTHORIZATION, tokenFor("op@quantifeel.io", Role.OPERATOR)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
