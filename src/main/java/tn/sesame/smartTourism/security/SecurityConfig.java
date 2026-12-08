package tn.sesame.smartTourism.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.expression.method.DefaultMethodSecurityExpressionHandler;
import org.springframework.security.access.expression.method.MethodSecurityExpressionHandler;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

import java.util.List;

/**
 * Central Spring Security setup for the Smart Tourism API.
 *
 * <p><b>Lab Approach B (important):</b> this application is only an
 * <em>OAuth2 Resource Server</em>. Keycloak creates and signs access tokens.
 * We never mint JWTs here. We only:
 * <ol>
 *   <li>read the {@code Authorization: Bearer ...} header,</li>
 *   <li>verify the signature with Keycloak's public keys (JWKS),</li>
 *   <li>check issuer ({@code iss}) and audience ({@code aud}),</li>
 *   <li>map Keycloak roles into Spring authorities,</li>
 *   <li>decide if the caller may hit each URL / method.</li>
 * </ol>
 *
 * <p>{@code @EnableMethodSecurity} turns on {@code @PreAuthorize} on controllers
 * so we can combine coarse URL rules (below) with fine-grained checks
 * (roles + ownership / BOLA via {@code OwnershipGuardService}).
 */
@Configuration                 // Tell Spring this class defines beans
@EnableWebSecurity             // Turn on HTTP security (SecurityFilterChain)
@EnableMethodSecurity          // Turn on @PreAuthorize / @PostAuthorize
public class SecurityConfig {

    // Where Keycloak publishes public keys (JWKS) used to verify JWT signatures
    @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri}")
    private String jwkSetUri;

    // Expected "iss" claim — must match the Keycloak realm issuer exactly
    @Value("${app.security.expected-issuer}")
    private String expectedIssuer;

    // Expected "aud" claim — usually our API client id (smart-tourism-api)
    @Value("${app.security.expected-audience}")
    private String expectedAudience;

    // Converts Keycloak JWT roles into Spring ROLE_* authorities
    private final KeycloakJwtAuthenticationConverter keycloakConverter;

    public SecurityConfig(KeycloakJwtAuthenticationConverter keycloakConverter) {
        this.keycloakConverter = keycloakConverter;
    }

    /**
     * Human role ladder: higher roles inherit lower ones.
     *
     * <p>Example: an {@code ADMIN} automatically satisfies {@code hasRole('TOURIST')}
     * because ADMIN implies HOTEL_MANAGER / TOURISM_OPERATOR, which imply TOURIST.
     *
     * <p><b>Important:</b> {@code TOURISM_AGENT} (AI / service account) is
     * intentionally <em>not</em> in this tree. An agent may read catalogue data
     * where we allow it explicitly, but it must never inherit booking or hotel
     * management powers from human roles.
     */
    @Bean
    public RoleHierarchy roleHierarchy() {
        return RoleHierarchyImpl.withDefaultRolePrefix()
                .role("ADMIN").implies("HOTEL_MANAGER")
                .role("ADMIN").implies("TOURISM_OPERATOR")
                .role("HOTEL_MANAGER").implies("TOURIST")
                .role("TOURISM_OPERATOR").implies("TOURIST")
                .build();
    }

    /**
     * Connects the role hierarchy to {@code @PreAuthorize} expressions.
     * Without this bean, hierarchy would apply only to HTTP URL matchers.
     */
    @Bean
    public MethodSecurityExpressionHandler methodSecurityExpressionHandler(RoleHierarchy roleHierarchy) {
        DefaultMethodSecurityExpressionHandler handler = new DefaultMethodSecurityExpressionHandler();
        handler.setRoleHierarchy(roleHierarchy);
        return handler;
    }

    /**
     * Main HTTP security recipe: the ordered checks every request must pass
     * before it reaches a controller.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                // REST + Bearer JWT: we do not use cookie sessions, so classic
                // CSRF against session cookies does not apply. We rely on Bearer tokens.
                .csrf(AbstractHttpConfigurer::disable)
                // Use the CorsConfigurationSource bean from CorsConfig
                .cors(Customizer.withDefaults())
                // Never create an HttpSession; identity lives only in the JWT
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        // Missing or invalid token → 401 Unauthorized
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                        // Valid token but wrong role / ownership → 403 Forbidden
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpStatus.FORBIDDEN.value());
                            response.setContentType("application/problem+json");
                            response.getWriter().write(
                                    "{\"title\":\"Forbidden\",\"status\":403,\"detail\":\"Access is denied\"}"
                            );
                        })
                )
                .authorizeHttpRequests(auth -> auth
                        // Public health / info endpoints for monitoring
                        .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                        // Admin-only area
                        .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                        // Destination catalogue reads (tourists, staff, and AI agent)
                        .requestMatchers(HttpMethod.GET, "/api/v1/destinations/**")
                            .hasAnyRole("TOURIST", "TOURISM_AGENT", "TOURISM_OPERATOR", "ADMIN", "HOTEL_MANAGER")
                        // Hotel updates at URL level (ownership is checked again with @PreAuthorize)
                        .requestMatchers(HttpMethod.PUT, "/api/v1/hotels/**")
                            .hasAnyRole("HOTEL_MANAGER", "ADMIN")
                        // Create booking: human tourists only — never AI agents
                        .requestMatchers(HttpMethod.POST, "/api/v1/bookings")
                            .hasRole("TOURIST")
                        // Other booking routes: must be logged in;
                        // ownership is checked with @ownershipGuard on the controller
                        .requestMatchers("/api/v1/bookings/**")
                            .authenticated()
                        // Default: any other API call still needs a valid JWT
                        .anyRequest().authenticated()
                )
                // Resource Server mode: verify JWT + map Keycloak roles
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .decoder(jwtDecoder())
                                .jwtAuthenticationConverter(keycloakConverter))
                )
                .build();
    }

    /**
     * JWT decoder used on every authenticated request.
     *
     * <p>Steps:
     * <ol>
     *   <li>Download Keycloak public keys from {@code jwkSetUri} (cached).</li>
     *   <li>Verify signature, expiry, and standard claims.</li>
     *   <li>Require our expected issuer ({@code iss}).</li>
     *   <li>Require our expected audience ({@code aud}).</li>
     * </ol>
     * If any check fails, Spring Security rejects the request with 401.
     */
    @Bean
    public JwtDecoder jwtDecoder() {
        // Load Keycloak public keys from the JWKS URL
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();
        // Built-in checks: signature, expiry, and exact issuer match
        OAuth2TokenValidator<Jwt> issuerValidator = JwtValidators.createDefaultWithIssuer(expectedIssuer);
        // Extra check: token audience must include our API client id
        OAuth2TokenValidator<Jwt> audienceValidator = new JwtClaimValidator<List<String>>(
                JwtClaimNames.AUD, aud -> aud != null && aud.contains(expectedAudience)
        );
        // Run issuer + audience validators together; any failure => 401
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(issuerValidator, audienceValidator));
        return decoder;
    }
}
