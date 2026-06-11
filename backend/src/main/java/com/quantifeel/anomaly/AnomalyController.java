package com.quantifeel.anomaly;

import com.quantifeel.anomaly.dto.AnomalyResponse;
import com.quantifeel.reading.ReadingWindow;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Anomaly flags for a sensor — readings above the shock threshold over a window.
 * Read-only and available to any authenticated user.
 */
@RestController
public class AnomalyController {

    private final AnomalyService service;

    public AnomalyController(AnomalyService service) {
        this.service = service;
    }

    /** Flagged anomalies for the sensor detail page. {@code window} is 24h | 7d | 30d. */
    @GetMapping("/api/sensors/{sensorId}/anomalies")
    @PreAuthorize("isAuthenticated()")
    public List<AnomalyResponse> forSensor(
            @PathVariable Long sensorId,
            @RequestParam(defaultValue = "24h") String window) {
        return service.forWindow(sensorId, ReadingWindow.fromCode(window));
    }
}
