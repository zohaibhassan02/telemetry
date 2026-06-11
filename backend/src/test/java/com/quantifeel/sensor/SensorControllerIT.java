package com.quantifeel.sensor;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.quantifeel.AbstractIntegrationTest;
import com.quantifeel.user.Role;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

class SensorControllerIT extends AbstractIntegrationTest {

    private static final String SENSORS = "/api/sensors";

    private String json(Object body) throws Exception {
        return objectMapper.writeValueAsString(body);
    }

    @Test
    void listWithoutTokenReturns401() throws Exception {
        mockMvc.perform(get(SENSORS))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void listWithMalformedTokenReturns401() throws Exception {
        mockMvc.perform(get(SENSORS).header(HttpHeaders.AUTHORIZATION, "Bearer not-a-jwt"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listWithValidTokenReturns200() throws Exception {
        ProductionLine line = seedLine();
        sensors.save(new Sensor("Shock-1", line, SensorStatus.ACTIVE));

        mockMvc.perform(get(SENSORS).header(HttpHeaders.AUTHORIZATION,
                        tokenFor("op@quantifeel.io", Role.OPERATOR)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Shock-1"))
                .andExpect(jsonPath("$[0].lineName").value("Line A"))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));
    }

    @Test
    void createAsOperatorReturns403() throws Exception {
        ProductionLine line = seedLine();
        Map<String, Object> body = Map.of("name", "Shock-2", "lineId", line.getId(), "status", "ACTIVE");

        mockMvc.perform(post(SENSORS)
                        .header(HttpHeaders.AUTHORIZATION, tokenFor("op@quantifeel.io", Role.OPERATOR))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(body)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void createAsAdminReturns201() throws Exception {
        ProductionLine line = seedLine();
        Map<String, Object> body = Map.of("name", "Shock-3", "lineId", line.getId(), "status", "ACTIVE");

        mockMvc.perform(post(SENSORS)
                        .header(HttpHeaders.AUTHORIZATION, tokenFor("admin@quantifeel.io", Role.ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Shock-3"))
                .andExpect(jsonPath("$.lineId").value(line.getId()))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void createWithInvalidPayloadReturns400WithFieldErrors() throws Exception {
        // Missing name, lineId and status — all @NotNull/@NotBlank.
        mockMvc.perform(post(SENSORS)
                        .header(HttpHeaders.AUTHORIZATION, tokenFor("admin@quantifeel.io", Role.ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(new HashMap<String, Object>())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors", hasSize(3)))
                .andExpect(jsonPath("$.fieldErrors[*].field",
                        containsInAnyOrder("name", "lineId", "status")));
    }

    @Test
    void createReferencingMissingLineReturns404() throws Exception {
        Map<String, Object> body = Map.of("name", "Orphan", "lineId", 9999, "status", "ACTIVE");

        mockMvc.perform(post(SENSORS)
                        .header(HttpHeaders.AUTHORIZATION, tokenFor("admin@quantifeel.io", Role.ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(body)))
                .andExpect(status().isNotFound());
    }

    @Test
    void getMissingSensorReturns404() throws Exception {
        mockMvc.perform(get(SENSORS + "/9999")
                        .header(HttpHeaders.AUTHORIZATION, tokenFor("op@quantifeel.io", Role.OPERATOR)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void deleteAsAdminReturns204() throws Exception {
        ProductionLine line = seedLine();
        Sensor sensor = sensors.save(new Sensor("Shock-4", line, SensorStatus.ACTIVE));

        mockMvc.perform(delete(SENSORS + "/" + sensor.getId())
                        .header(HttpHeaders.AUTHORIZATION, tokenFor("admin@quantifeel.io", Role.ADMIN)))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteAsOperatorReturns403() throws Exception {
        ProductionLine line = seedLine();
        Sensor sensor = sensors.save(new Sensor("Shock-5", line, SensorStatus.ACTIVE));

        mockMvc.perform(delete(SENSORS + "/" + sensor.getId())
                        .header(HttpHeaders.AUTHORIZATION, tokenFor("op@quantifeel.io", Role.OPERATOR)))
                .andExpect(status().isForbidden());
    }
}
