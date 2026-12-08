package tn.sesame.smartTourism;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tn.sesame.smartTourism.Entities.Accommodation;
import tn.sesame.smartTourism.Entities.Destination;
import tn.sesame.smartTourism.Repositories.AccommodationRepository;
import tn.sesame.smartTourism.Repositories.DestinationRepository;

import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end HTTP security checks with MockMvc.
 *
 * <p>We do <b>not</b> call a real Keycloak. Instead,
 * {@code .with(jwt()...)} installs a fake authenticated JWT into the
 * SecurityContext — enough to exercise roles, agent isolation, and BOLA.
 *
 * <p>Remember the HTTP meanings used here:
 * <ul>
 *   <li>401 — anonymous / no usable token</li>
 *   <li>403 — authenticated but role or ownership forbids the action</li>
 *   <li>200 / 201 — allowed</li>
 * </ul>
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiSecurityIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DestinationRepository destinationRepository;

    @Autowired
    private AccommodationRepository accommodationRepository;

    private UUID ownedHotelId;
    private UUID otherHotelId;

    @BeforeEach
    void setUp() {
        destinationRepository.save(Destination.builder()
                .name("Sidi Bou Said")
                .country("Tunisia")
                .region("Tunisia")
                .active(true)
                .build());

        // Hotel owned by manager-owner-sub — used for the happy-path BOLA test.
        Accommodation owned = accommodationRepository.save(Accommodation.builder()
                .name("Carthage Palace")
                .category("HOTEL")
                .starRating(5)
                .active(true)
                .managerSub("manager-owner-sub")
                .build());
        ownedHotelId = owned.getId();

        // Different owner — the attacker manager must not be able to update this one.
        Accommodation other = accommodationRepository.save(Accommodation.builder()
                .name("Other Hotel")
                .category("HOTEL")
                .starRating(4)
                .active(true)
                .managerSub("other-manager-sub")
                .build());
        otherHotelId = other.getId();
    }

    /** No Authorization header → Resource Server rejects with 401. */
    @Test
    void destinationsWithoutToken_returnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/destinations"))
                .andExpect(status().isUnauthorized());
    }

    /** Tourist role may read the destination catalogue. */
    @Test
    void destinationsWithTourist_returnsOk() throws Exception {
        mockMvc.perform(get("/api/v1/destinations")
                        .with(jwt().jwt(j -> j.subject("tourist-sub"))
                                .authorities(new SimpleGrantedAuthority("ROLE_TOURIST"))))
                .andExpect(status().isOk());
    }

    /** AI agent may also read destinations (explicitly allowed). */
    @Test
    void destinationsWithAgent_returnsOk() throws Exception {
        mockMvc.perform(get("/api/v1/destinations")
                        .with(jwt().jwt(j -> j.subject("service-account-tourism-agent"))
                                .authorities(new SimpleGrantedAuthority("ROLE_TOURISM_AGENT"))))
                .andExpect(status().isOk());
    }

    /** Tourist calling an admin-only route → 403 (authenticated but forbidden). */
    @Test
    void adminApproveWithTourist_returnsForbidden() throws Exception {
        mockMvc.perform(post("/api/v1/admin/operators/" + UUID.randomUUID() + "/approve")
                        .with(jwt().jwt(j -> j.subject("tourist-sub"))
                                .authorities(new SimpleGrantedAuthority("ROLE_TOURIST"))))
                .andExpect(status().isForbidden());
    }

    /**
     * Agent isolation: TOURISM_AGENT must not create bookings even if it tries.
     * Role hierarchy intentionally does not grant TOURIST powers to agents.
     */
    @Test
    void createBookingWithAgent_returnsForbidden() throws Exception {
        String body = """
                {"currency":"TND","items":[{"bookableOfferingId":"%s","quantity":1}]}
                """.formatted(UUID.randomUUID());
        mockMvc.perform(post("/api/v1/bookings")
                        .with(jwt().jwt(j -> j.subject("service-account-tourism-agent"))
                                .authorities(new SimpleGrantedAuthority("ROLE_TOURISM_AGENT")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    /** Owner manager (sub matches managerSub) may update their hotel. */
    @Test
    void hotelUpdateByOwner_returnsOk() throws Exception {
        String body = """
                {"name":"Carthage Palace Updated","category":"HOTEL","starRating":5,"checkInHour":14,"checkOutHour":12}
                """;
        mockMvc.perform(put("/api/v1/hotels/" + ownedHotelId)
                        .with(jwt().jwt(j -> j.subject("manager-owner-sub"))
                                .authorities(new SimpleGrantedAuthority("ROLE_HOTEL_MANAGER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());
    }

    /**
     * Classic BOLA attempt: same HOTEL_MANAGER role, but JWT subject does not
     * own {@code otherHotelId} → ownership guard returns false → 403.
     */
    @Test
    void hotelUpdateByOtherManager_returnsForbidden() throws Exception {
        String body = """
                {"name":"Hacked Name","category":"HOTEL","starRating":3}
                """;
        mockMvc.perform(put("/api/v1/hotels/" + otherHotelId)
                        .with(jwt().jwt(j -> j
                                        .subject("manager-owner-sub")
                                        .claim("managed_hotel_id", "00000000-0000-0000-0000-000000000000"))
                                .authorities(new SimpleGrantedAuthority("ROLE_HOTEL_MANAGER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    /** Tourism operators may create destinations. */
    @Test
    void createDestinationAsOperator_returnsCreated() throws Exception {
        String body = """
                {"name":"Djerba","description":"Island destination","country":"Tunisia","region":"Tunisia","climate":"Mediterranean","active":true}
                """;
        mockMvc.perform(post("/api/v1/destinations")
                        .with(jwt().jwt(j -> j.subject("operator-sub"))
                                .authorities(new SimpleGrantedAuthority("ROLE_TOURISM_OPERATOR")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());
    }
}
