package tn.sesame.smartTourism.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Browser Cross-Origin Resource Sharing (CORS) rules for the API.
 *
 * <p>Browsers block JavaScript on {@code http://localhost:3000} from calling
 * {@code http://localhost:8081} unless the API answers preflight ({@code OPTIONS})
 * requests with the right {@code Access-Control-*} headers.
 *
 * <p>Allowed origins come from {@code app.security.cors.allowed-origins}
 * (comma-separated). Never use {@code *} together with credentials in production.
 *
 * <p>This bean is picked up automatically because {@code SecurityConfig} calls
 * {@code .cors(Customizer.withDefaults())}.
 */
@Configuration
public class CorsConfig {

    // Comma-separated SPA origins, e.g. http://localhost:3000
    @Value("${app.security.cors.allowed-origins:http://localhost:3000}")
    private String allowedOrigins;

    /**
     * Builds the CORS policy used by Spring Security's {@code CorsFilter}.
     * Keep origins explicit (no {@code *}) when credentials are allowed.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Split the property into a clean list of origins
        List<String> origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        // Exact frontend origins only — not a wildcard
        configuration.setAllowedOrigins(origins);

        // HTTP methods the SPA is allowed to use (OPTIONS is required for preflight)
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

        // Authorization carries the Bearer JWT; Content-Type is needed for JSON bodies
        configuration.setAllowedHeaders(List.of(
                "Authorization", "Content-Type", "X-Requested-With", "X-Correlation-ID"));

        // Let the browser read correlation ids from responses (useful for support/debug)
        configuration.setExposedHeaders(List.of("X-Correlation-ID"));

        // Needed when the SPA sends cookies or Authorization headers
        configuration.setAllowCredentials(true);

        // Cache preflight answers for one hour to reduce OPTIONS traffic
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // Apply the same CORS policy to every API path
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
