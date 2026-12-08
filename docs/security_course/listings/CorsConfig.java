package tn.sesame.smartTourism.config;

// --- imports omitted for slide space (same as live project) ---

/**
 * LIVE CLASS: CorsConfig
 *
 * Browsers block cross-origin calls unless the API answers OPTIONS
 * preflight with the right Access-Control-* headers.
 * SecurityConfig enables this bean via .cors(Customizer.withDefaults()).
 */
@Configuration
public class CorsConfig {

    // Comma-separated SPA origins, e.g. http://localhost:3000
    @Value("${app.security.cors.allowed-origins:http://localhost:3000}")
    private String allowedOrigins;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Exact origins only -- never combine "*" with credentials
        List<String> origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        configuration.setAllowedOrigins(origins);

        // HTTP methods the frontend is allowed to use
        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

        // Authorization carries the Bearer JWT
        configuration.setAllowedHeaders(List.of(
                "Authorization", "Content-Type",
                "X-Requested-With", "X-Correlation-ID"));

        // Let the browser read correlation ids from responses
        configuration.setExposedHeaders(List.of("X-Correlation-ID"));

        // Needed when the SPA sends cookies or auth headers
        configuration.setAllowCredentials(true);

        // Cache preflight for 1 hour to reduce OPTIONS traffic
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();
        // Apply CORS rules to every path
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
