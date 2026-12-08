package tn.sesame.smartTourism.security;

// --- imports omitted for slide space (same as live project) ---

/**
 * LIVE CLASS: KeycloakJwtAuthenticationConverter
 *
 * Problem: Spring's default JWT converter understands scopes,
 * but Keycloak puts roles under realm_access.roles.
 * Without this class, hasRole('TOURIST') never matches.
 */
@Component
public class KeycloakJwtAuthenticationConverter
        implements Converter<Jwt, AbstractAuthenticationToken> {

    // Keeps standard OAuth2 scopes as SCOPE_... authorities
    private final JwtGrantedAuthoritiesConverter scopeConverter =
            new JwtGrantedAuthoritiesConverter();

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        // 1) Read scopes from the token (openid, profile, ...)
        Collection<GrantedAuthority> scopeAuthorities =
                Optional.ofNullable(scopeConverter.convert(jwt))
                        .orElseGet(Set::of);

        // 2) Merge scopes WITH Keycloak realm/client roles
        Collection<GrantedAuthority> authorities = Stream.concat(
                scopeAuthorities.stream(),
                extractKeycloakRoles(jwt).stream()
        ).collect(Collectors.toSet());

        // 3) Prefer human username; fall back to stable Keycloak sub
        String principalName = Optional
                .ofNullable(jwt.getClaimAsString("preferred_username"))
                .orElse(jwt.getSubject());

        // 4) This Authentication is stored in SecurityContext
        return new JwtAuthenticationToken(jwt, authorities, principalName);
    }

    private Set<GrantedAuthority> extractKeycloakRoles(Jwt jwt) {
        Set<GrantedAuthority> authorities = new HashSet<>();

        // Realm roles: "TOURIST" -> ROLE_TOURIST (needed by hasRole)
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess != null
                && realmAccess.get("roles") instanceof Collection<?> roles) {
            roles.forEach(r ->
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + r)));
        }

        // Optional client roles for client id smart-tourism-api
        Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
        if (resourceAccess != null
                && resourceAccess.get("smart-tourism-api") instanceof Map<?, ?> clientMap) {
            Object clientRoles = clientMap.get("roles");
            if (clientRoles instanceof Collection<?> roles) {
                roles.forEach(r ->
                        authorities.add(
                                new SimpleGrantedAuthority("ROLE_CLIENT_" + r)));
            }
        }
        return authorities;
    }
}
