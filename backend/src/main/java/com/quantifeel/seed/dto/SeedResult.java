package com.quantifeel.seed.dto;

import java.time.Instant;

/**
 * Summary returned by the dev seed endpoint: how much synthetic telemetry was
 * generated and the time span it covers.
 */
public record SeedResult(
        int sensorsSeeded,
        int readingsCreated,
        Instant from,
        Instant to) {
}
