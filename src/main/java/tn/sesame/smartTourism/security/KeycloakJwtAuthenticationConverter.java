package tn.sesame.smartTourism.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Translates a verified Keycloak JWT into a Spring Security authentication object.
 *
 * <p><b>Problem this solves:</b> Spring's default JWT converter understands
 * OAuth2 <em>scopes</em> (often as {@code SCOPE_...}). Keycloak stores application
 * roles under nested claims such as {@code realm_access.roles}. Without this
 * converter, {@code hasRole('TOURIST')} never matches — even with a valid token.
 *
 * <p>After conversion, controllers can use normal Spring expressions:
 * {@code hasRole('TOURIST')}, {@code hasRole('ADMIN')}, etc.
 */
@Component
public class KeycloakJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    // Keeps standard OAuth2 scopes as SCOPE_... authorities
    private final JwtGrantedAuthoritiesConverter scopeConverter = new JwtGrantedAuthoritiesConverter();

    /**
     * Builds the authenticated principal for the current request.
     *
     * @param jwt already signature-validated token from {@link JwtDecoder}
     * @return a {@link JwtAuthenticationToken} with scopes + Keycloak roles
     */
    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        // 1) Read scopes from the token (openid, profile, ...)
        Collection<GrantedAuthority> scopeAuthorities = Optional.ofNullable(scopeConverter.convert(jwt))
                .orElseGet(Set::of);

        // 2) Merge scopes WITH Keycloak realm/client roles into one authority set
        Collection<GrantedAuthority> authorities = Stream.concat(
                scopeAuthorities.stream(),
                extractKeycloakRoles(jwt).stream()
        ).collect(Collectors.toSet());

        // 3) Prefer human-readable username; fall back to stable Keycloak subject (sub)
        String principalName = Optional.ofNullable(jwt.getClaimAsString("preferred_username"))
                .orElse(jwt.getSubject());

        // 4) This Authentication object is stored in the SecurityContext for the request
        return new JwtAuthenticationToken(jwt, authorities, principalName);
    }

    /**
     * Reads Keycloak-specific role claims and prefixes them the way Spring expects.
     *
     * <ul>
     *   <li>Realm roles → {@code ROLE_<name>} (used by {@code hasRole('...')})</li>
     *   <li>Client roles for {@code smart-tourism-api} → {@code ROLE_CLIENT_<name>}</li>
     * </ul>
     *
     * <p>Spring's {@code hasRole('ADMIN')} looks for {@code ROLE_ADMIN},
     * so we must add the {@code ROLE_} prefix ourselves.
     */
    private Set<GrantedAuthority> extractKeycloakRoles(Jwt jwt) {
        Set<GrantedAuthority> authorities = new HashSet<>();

        // Realm roles: "TOURIST" → ROLE_TOURIST
        // Claim shape: "realm_access": { "roles": ["TOURIST", "ADMIN", ...] }
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess != null && realmAccess.get("roles") instanceof Collection<?> roles) {
            roles.forEach(r -> authorities.add(new SimpleGrantedAuthority("ROLE_" + r)));
        }

        // Optional client-level roles for our API client id:
        // "resource_access": { "smart-tourism-api": { "roles": ["..."] } }
        Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
        if (resourceAccess != null && resourceAccess.get("smart-tourism-api") instanceof Map<?, ?> clientMap) {
            Object clientRoles = clientMap.get("roles");
            if (clientRoles instanceof Collection<?> roles) {
                roles.forEach(r -> authorities.add(new SimpleGrantedAuthority("ROLE_CLIENT_" + r)));
            }
        }
        return authorities;
    }
}
