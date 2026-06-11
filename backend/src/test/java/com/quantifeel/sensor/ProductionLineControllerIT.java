package com.quantifeel.sensor;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.quantifeel.AbstractIntegrationTest;
import com.quantifeel.user.Role;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

class ProductionLineControllerIT extends AbstractIntegrationTest {

    private static final String LINES = "/api/production-lines";

    private String json(Object body) throws Exception {
        return objectMapper.writeValueAsString(body);
    }

    @Test
    void listWithoutTokenReturns401() throws Exception {
        mockMvc.perform(get(LINES))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listWithValidTokenReturns200() throws Exception {
        seedLine();
        mockMvc.perform(get(LINES).header(HttpHeaders.AUTHORIZATION,
                        tokenFor("op@quantifeel.io", Role.OPERATOR)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].facility").value("Plant 1"));
    }

    @Test
    void createAsAdminReturns201() throws Exception {
        mockMvc.perform(post(LINES)
                        .header(HttpHeaders.AUTHORIZATION, tokenFor("admin@quantifeel.io", Role.ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("name", "Line B", "facility", "Plant 2"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Line B"));
    }

    @Test
    void createAsOperatorReturns403() throws Exception {
        mockMvc.perform(post(LINES)
                        .header(HttpHeaders.AUTHORIZATION, tokenFor("op@quantifeel.io", Role.OPERATOR))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("name", "Line C", "facility", "Plant 3"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void createWithBlankFieldsReturns400WithFieldErrors() throws Exception {
        mockMvc.perform(post(LINES)
                        .header(HttpHeaders.AUTHORIZATION, tokenFor("admin@quantifeel.io", Role.ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("name", "", "facility", ""))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors", hasSize(2)));
    }

    @Test
    void updateMissingLineReturns404() throws Exception {
        mockMvc.perform(put(LINES + "/9999")
                        .header(HttpHeaders.AUTHORIZATION, tokenFor("admin@quantifeel.io", Role.ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("name", "X", "facility", "Y"))))
                .andExpect(status().isNotFound());
    }
}
