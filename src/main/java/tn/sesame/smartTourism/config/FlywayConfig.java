package tn.sesame.smartTourism.config;

import org.springframework.boot.flyway.autoconfigure.FlywayConfigurationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Ensures Flyway can adopt an existing lab database (tables already created by
 * an earlier Hibernate {@code ddl-auto=update} run) without failing on
 * "non-empty schema without schema history table".
 *
 * <p>Properties in {@code application.properties} already set
 * {@code spring.flyway.baseline-on-migrate=true}; this customizer makes the
 * same settings explicit for Spring Boot 4 / Flyway 12.
 */
@Configuration
public class FlywayConfig {

    @Bean
    FlywayConfigurationCustomizer flywayBaselineCustomizer() {
        return configuration -> configuration
                .baselineOnMigrate(true)
                .baselineVersion("1");
    }
}
