package com.quantifeel.reading;

import com.quantifeel.reading.dto.LatestReadingResponse;
import com.quantifeel.reading.dto.ReadingResponse;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Read-only telemetry endpoints. Available to any authenticated user; this
 * deployment is single-tenant, so there is no per-user scoping (see CLAUDE.md).
 */
@RestController
public class ReadingController {

    private final ReadingService service;

    public ReadingController(ReadingService service) {
        this.service = service;
    }

    /** Time-series for the sensor detail charts. {@code window} is 24h | 7d | 30d. */
    @GetMapping("/api/sensors/{sensorId}/readings")
    @PreAuthorize("isAuthenticated()")
    public List<ReadingResponse> forSensor(
            @PathVariable Long sensorId,
            @RequestParam(defaultValue = "24h") String window) {
        return service.forWindow(sensorId, ReadingWindow.fromCode(window));
    }

    /** Latest reading per sensor, batched for the dashboard cards. */
    @GetMapping("/api/readings/latest")
    @PreAuthorize("isAuthenticated()")
    public List<LatestReadingResponse> latest() {
        return service.latestPerSensor();
    }
}
