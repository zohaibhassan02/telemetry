package com.quantifeel;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

/**
 * Composed annotation for repository slice tests:
 * <ul>
 *   <li>{@code @DataJpaTest} — JPA slice, repositories + EntityManager.</li>
 *   <li>{@code replace = NONE} — use the Testcontainers Postgres, not an embedded DB.</li>
 *   <li>Flyway autoconfig — build the real schema before Hibernate validates against it.</li>
 *   <li>ddl-auto=validate — entities must match the Flyway schema, never generate it.</li>
 * </ul>
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=validate")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ImportAutoConfiguration(FlywayAutoConfiguration.class)
@Import(TestcontainersConfiguration.class)
public @interface RepositoryTest {
}
