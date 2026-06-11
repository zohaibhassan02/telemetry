package com.quantifeel;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quantifeel.auth.JwtService;
import com.quantifeel.reading.SensorReadingRepository;
import com.quantifeel.sensor.ProductionLine;
import com.quantifeel.sensor.ProductionLineRepository;
import com.quantifeel.sensor.SensorRepository;
import com.quantifeel.user.Role;
import com.quantifeel.user.User;
import com.quantifeel.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Base for MockMvc integration tests: full application context against a real
 * Testcontainers Postgres (not H2), so the security filter chain, Flyway schema
 * and JPA behavior all match production. Each test starts from a clean database.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public abstract class AbstractIntegrationTest {

    protected static final String PASSWORD = "password123";

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected UserRepository users;

    @Autowired
    protected SensorRepository sensors;

    @Autowired
    protected SensorReadingRepository readings;

    @Autowired
    protected ProductionLineRepository lines;

    @Autowired
    protected PasswordEncoder passwordEncoder;

    @Autowired
    protected JwtService jwtService;

    @BeforeEach
    void resetDatabase() {
        // FK order: readings reference sensors, sensors reference lines; users are independent.
        readings.deleteAll();
        sensors.deleteAll();
        lines.deleteAll();
        users.deleteAll();
    }

    /** Persists a user and returns a valid {@code Authorization} header value for them. */
    protected String tokenFor(String email, Role role) {
        User user = users.save(new User(email, passwordEncoder.encode(PASSWORD), role));
        return "Bearer " + jwtService.generateToken(user);
    }

    protected ProductionLine seedLine() {
        return lines.save(new ProductionLine("Line A", "Plant 1"));
    }
}
