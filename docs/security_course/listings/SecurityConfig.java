package tn.sesame.smartTourism.security;

// --- imports omitted for slide space (same as live project) ---

/**
 * LIVE CLASS: SecurityConfig
 *
 * Lab Approach B: this app is an OAuth2 Resource Server only.
 * Keycloak creates JWTs. We only verify them and enforce access rules.
 */
@Configuration                 // Tell Spring this class defines beans
@EnableWebSecurity             // Turn on HTTP security (filter chain)
@EnableMethodSecurity          // Turn on @PreAuthorize on controllers
public class SecurityConfig {

    // Where Keycloak publishes public keys (JWKS) to verify signatures
    @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri}")
    private String jwkSetUri;

    // Expected "iss" claim -- must match the Keycloak realm issuer exactly
    @Value("${app.security.expected-issuer}")
    private String expectedIssuer;

    // Expected "aud" claim -- usually our API client id (smart-tourism-api)
    @Value("${app.security.expected-audience}")
    private String expectedAudience;

    // Converts Keycloak roles into Spring ROLE_* authorities
    private final KeycloakJwtAuthenticationConverter keycloakConverter;

    public SecurityConfig(KeycloakJwtAuthenticationConverter keycloakConverter) {
        this.keycloakConverter = keycloakConverter;
    }

    /**
     * Human role ladder. Higher roles inherit lower ones.
     * TOURISM_AGENT is intentionally NOT in this tree (AI isolation).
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
     * Connect the hierarchy to @PreAuthorize expressions.
     * Without this bean, hierarchy works for URL rules only.
     */
    @Bean
    public MethodSecurityExpressionHandler methodSecurityExpressionHandler(
            RoleHierarchy roleHierarchy) {
        DefaultMethodSecurityExpressionHandler handler =
                new DefaultMethodSecurityExpressionHandler();
        handler.setRoleHierarchy(roleHierarchy);
        return handler;
    }

    /**
     * The main HTTP security recipe for every request.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {
        return http
                // REST + Bearer JWT: no cookie session -> CSRF can be off
                .csrf(AbstractHttpConfigurer::disable)
                // Use CorsConfig.corsConfigurationSource()
                .cors(Customizer.withDefaults())
                // Do not create HttpSession; identity lives in the JWT
                .sessionManagement(sm ->
                        sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        // Missing/invalid token -> 401
                        .authenticationEntryPoint(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                        // Valid token but not allowed -> 403 Problem+JSON
                        .accessDeniedHandler((request, response, denied) -> {
                            response.setStatus(HttpStatus.FORBIDDEN.value());
                            response.setContentType("application/problem+json");
                            response.getWriter().write(
                                    "{\"title\":\"Forbidden\",\"status\":403,"
                                            + "\"detail\":\"Access is denied\"}");
                        })
                )
                .authorizeHttpRequests(auth -> auth
                        // Public health endpoints for monitoring
                        .requestMatchers("/actuator/health", "/actuator/info")
                            .permitAll()
                        // Admin-only area
                        .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                        // Destination catalogue reads (includes AI agent)
                        .requestMatchers(HttpMethod.GET, "/api/v1/destinations/**")
                            .hasAnyRole("TOURIST", "TOURISM_AGENT",
                                    "TOURISM_OPERATOR", "ADMIN", "HOTEL_MANAGER")
                        // Hotel updates at URL level (ownership checked later)
                        .requestMatchers(HttpMethod.PUT, "/api/v1/hotels/**")
                            .hasAnyRole("HOTEL_MANAGER", "ADMIN")
                        // Create booking: human tourists only (never agents)
                        .requestMatchers(HttpMethod.POST, "/api/v1/bookings")
                            .hasRole("TOURIST")
                        // Other booking routes: must be logged in;
                        // ownership is checked with @PreAuthorize
                        .requestMatchers("/api/v1/bookings/**").authenticated()
                        // Everything else still needs a valid JWT
                        .anyRequest().authenticated()
                )
                // Resource Server: verify JWT + map Keycloak roles
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .decoder(jwtDecoder())
                                .jwtAuthenticationConverter(keycloakConverter)))
                .build();
    }

    /**
     * Build the JWT decoder used on every authenticated call.
     * Steps: load JWKS keys -> check signature/exp -> check iss -> check aud.
     */
    @Bean
    public JwtDecoder jwtDecoder() {
        NimbusJwtDecoder decoder =
                NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();

        OAuth2TokenValidator<Jwt> issuerValidator =
                JwtValidators.createDefaultWithIssuer(expectedIssuer);

        OAuth2TokenValidator<Jwt> audienceValidator =
                new JwtClaimValidator<List<String>>(
                        JwtClaimNames.AUD,
                        aud -> aud != null && aud.contains(expectedAudience));

        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                issuerValidator, audienceValidator));
        return decoder;
    }
}
