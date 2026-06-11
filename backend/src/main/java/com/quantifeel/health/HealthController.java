package com.quantifeel.health;

import java.sql.Connection;
import java.time.Instant;
import javax.sql.DataSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Lightweight liveness/readiness probe. Reports overall status plus database
 * connectivity so `docker compose up` and orchestrators can verify the stack.
 */
@RestController
public class HealthController {

    private final DataSource dataSource;

    public HealthController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/health")
    public ResponseEntity<Health> health() {
        boolean dbUp = isDatabaseUp();
        Health body = new Health(dbUp ? "UP" : "DOWN", dbUp ? "UP" : "DOWN", Instant.now());
        return dbUp
                ? ResponseEntity.ok(body)
                : ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }

    private boolean isDatabaseUp() {
        try (Connection connection = dataSource.getConnection()) {
            return connection.isValid(2);
        } catch (Exception e) {
            return false;
        }
    }

    public record Health(String status, String database, Instant timestamp) {
    }
}
