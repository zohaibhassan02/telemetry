package com.quantifeel;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * Spins up a real PostgreSQL 16 container for tests. {@code @ServiceConnection}
 * wires Spring Boot's datasource to the container automatically, and Boot
 * manages the container lifecycle. We test against Postgres (not H2) so
 * behavior matches production.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer<?> postgresContainer() {
        return new PostgreSQLContainer<>("postgres:16-alpine");
    }
}
