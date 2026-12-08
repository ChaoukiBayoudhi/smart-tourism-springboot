package tn.sesame.smartTourism;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.transaction.annotation.Transactional;
import tn.sesame.smartTourism.Entities.Accommodation;
import tn.sesame.smartTourism.Repositories.AccommodationRepository;
import tn.sesame.smartTourism.security.OwnershipGuardService;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Focused unit-style checks for security building blocks
 * (role hierarchy + ownership guard) without going through HTTP.
 */
@SpringBootTest
class SecurityConfigurationTests {

    @Autowired
    private RoleHierarchy roleHierarchy;

    @Autowired
    private OwnershipGuardService ownershipGuardService;

    @Autowired
    private AccommodationRepository accommodationRepository;

    /**
     * ADMIN inherits human roles down the ladder, but never TOURISM_AGENT.
     * An agent with only TOURISM_AGENT reaches no human booking roles.
     */
    @Test
    void roleHierarchyGrantsAdminImpliedHumanRolesAndIsolatesAiAgent() {
        Collection<? extends GrantedAuthority> adminAuthorities =
                roleHierarchy.getReachableGrantedAuthorities(List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        Set<String> adminRoles = adminAuthorities.stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        assertThat(adminRoles).contains("ROLE_ADMIN", "ROLE_HOTEL_MANAGER", "ROLE_TOURISM_OPERATOR", "ROLE_TOURIST");
        assertThat(adminRoles).doesNotContain("ROLE_TOURISM_AGENT");

        Collection<? extends GrantedAuthority> agentAuthorities =
                roleHierarchy.getReachableGrantedAuthorities(List.of(new SimpleGrantedAuthority("ROLE_TOURISM_AGENT")));
        Set<String> agentRoles = agentAuthorities.stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        assertThat(agentRoles).containsExactly("ROLE_TOURISM_AGENT");
    }

    /**
     * Same role (HOTEL_MANAGER), different JWT subjects:
     * only the owner whose {@code sub} matches {@code managerSub} may modify.
     */
    @Test
    @Transactional
    void ownershipGuardBlocksUnauthorizedHotelManagerBola() {
        Accommodation hotel = accommodationRepository.save(Accommodation.builder()
                .name("Carthage Palace")
                .category("HOTEL")
                .starRating(5)
                .active(true)
                .managerSub("manager-owner-sub")
                .build());

        Jwt ownerJwt = Jwt.withTokenValue("token-owner")
                .header("alg", "RS256")
                .subject("manager-owner-sub")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(300))
                .build();

        Jwt attackerJwt = Jwt.withTokenValue("token-attacker")
                .header("alg", "RS256")
                .subject("manager-attacker-sub")
                .claims(c -> c.putAll(Map.of("managed_hotel_id", "00000000-0000-0000-0000-000000000000")))
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(300))
                .build();

        var ownerAuth = new JwtAuthenticationToken(ownerJwt, List.of(new SimpleGrantedAuthority("ROLE_HOTEL_MANAGER")));
        var attackerAuth = new JwtAuthenticationToken(attackerJwt, List.of(new SimpleGrantedAuthority("ROLE_HOTEL_MANAGER")));

        assertThat(ownershipGuardService.canModifyAccommodation(hotel.getId(), ownerAuth)).isTrue();
        assertThat(ownershipGuardService.canModifyAccommodation(hotel.getId(), attackerAuth)).isFalse();
    }
}
