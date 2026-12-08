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
 * Central Spring Security setup for Smart Tourism.
 *
 * <p><b>Big picture (Lab 1 Approach B):</b> this application is only an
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
 * (roles + ownership / BOLA).
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    /** URL where Keycloak publishes the public keys used to verify JWT signatures. */
    @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri}")
    private String jwkSetUri;

    /** Expected {@code iss} claim — must match your Keycloak realm issuer exactly. */
    @Value("${app.security.expected-issuer}")
    private String expectedIssuer;

    /**
     * Expected {@code aud} value — usually the API client id (for example
     * {@code smart-tourism-api}). Rejects tokens meant for another audience.
     */
    @Value("${app.security.expected-audience}")
    private String expectedAudience;

    /** Turns Keycloak JWT claims into Spring {@code GrantedAuthority} objects. */
    private final KeycloakJwtAuthenticationConverter keycloakConverter;

    public SecurityConfig(KeycloakJwtAuthenticationConverter keycloakConverter) {
        this.keycloakConverter = keycloakConverter;
    }

    /**
     * Human role ladder: higher roles inherit lower ones.
     *
     * <p>Example: an {@code ADMIN} automatically satisfies {@code hasRole('TOURIST')}
     * checks because ADMIN implies HOTEL_MANAGER / TOURISM_OPERATOR, which imply TOURIST.
     *
     * <p><b>Important:</b> {@code TOURISM_AGENT} (AI / service account) is
     * intentionally <em>not</em> in this tree. An agent can read catalogue data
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
     * Makes {@code @PreAuthorize} aware of the role hierarchy above.
     * Without this bean, hierarchy would apply only to HTTP matchers, not methods.
     */
    @Bean
    public MethodSecurityExpressionHandler methodSecurityExpressionHandler(RoleHierarchy roleHierarchy) {
        DefaultMethodSecurityExpressionHandler handler = new DefaultMethodSecurityExpressionHandler();
        handler.setRoleHierarchy(roleHierarchy);
        return handler;
    }

    /**
     * Builds the HTTP security filter chain — the ordered list of checks every
     * request passes through before reaching a controller.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                // Stateless JWT APIs do not use browser cookie sessions, so the
                // classic CSRF attack against session cookies does not apply.
                // We disable CSRF and rely on Bearer tokens instead.
                .csrf(AbstractHttpConfigurer::disable)
                // Use the CorsConfigurationSource bean from CorsConfig.
                .cors(Customizer.withDefaults())
                // Never create an HTTP session; identity lives only in the JWT.
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        // No / invalid token → 401 Unauthorized (caller must authenticate).
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                        // Valid token but wrong role / ownership → 403 Forbidden.
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpStatus.FORBIDDEN.value());
                            response.setContentType("application/problem+json");
                            response.getWriter().write(
                                    "{\"title\":\"Forbidden\",\"status\":403,\"detail\":\"Access is denied\"}"
                            );
                        })
                )
                .authorizeHttpRequests(auth -> auth
                        // Liveness / info endpoints stay public for ops monitoring.
                        .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                        // Admin console-style routes: humans with ADMIN only.
                        .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                        // Catalogue reads: tourists, operators, managers, admins, and AI agents.
                        .requestMatchers(HttpMethod.GET, "/api/v1/destinations/**")
                            .hasAnyRole("TOURIST", "TOURISM_AGENT", "TOURISM_OPERATOR", "ADMIN", "HOTEL_MANAGER")
                        // Updating a hotel at URL level: managers or admins.
                        // Ownership (BOLA) is enforced again on the controller with @PreAuthorize.
                        .requestMatchers(HttpMethod.PUT, "/api/v1/hotels/**")
                            .hasAnyRole("HOTEL_MANAGER", "ADMIN")
                        // Creating a booking is for human tourists only — never AI agents.
                        .requestMatchers(HttpMethod.POST, "/api/v1/bookings")
                            .hasRole("TOURIST")
                        // Other booking paths require a logged-in caller; ownership
                        // details are checked with @ownershipGuard on the controller.
                        .requestMatchers("/api/v1/bookings/**")
                            .authenticated()
                        // Default: any other API call needs a valid JWT.
                        .anyRequest().authenticated()
                )
                // Wire Resource Server mode: decode JWT + map Keycloak roles.
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.decoder(jwtDecoder()).jwtAuthenticationConverter(keycloakConverter))
                )
                .build();
    }

    /**
     * Creates the JWT decoder used on every authenticated request.
     *
     * <p>Steps:
     * <ol>
     *   <li>Download Keycloak public keys from {@code jwkSetUri}.</li>
     *   <li>Verify signature, expiry, and standard claims.</li>
     *   <li>Require our expected issuer.</li>
     *   <li>Require our expected audience in the {@code aud} claim.</li>
     * </ol>
     * If any check fails, Spring Security rejects the request with 401.
     */
    @Bean
    public JwtDecoder jwtDecoder() {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();
        OAuth2TokenValidator<Jwt> issuerValidator = JwtValidators.createDefaultWithIssuer(expectedIssuer);
        OAuth2TokenValidator<Jwt> audienceValidator = new JwtClaimValidator<List<String>>(
                JwtClaimNames.AUD, aud -> aud != null && aud.contains(expectedAudience)
        );
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(issuerValidator, audienceValidator));
        return decoder;
    }
}
