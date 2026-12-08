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

        Accommodation owned = accommodationRepository.save(Accommodation.builder()
                .name("Carthage Palace")
                .category("HOTEL")
                .starRating(5)
                .active(true)
                .managerSub("manager-owner-sub")
                .build());
        ownedHotelId = owned.getId();

        Accommodation other = accommodationRepository.save(Accommodation.builder()
                .name("Other Hotel")
                .category("HOTEL")
                .starRating(4)
                .active(true)
                .managerSub("other-manager-sub")
                .build());
        otherHotelId = other.getId();
    }

    @Test
    void destinationsWithoutToken_returnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/destinations"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void destinationsWithTourist_returnsOk() throws Exception {
        mockMvc.perform(get("/api/v1/destinations")
                        .with(jwt().jwt(j -> j.subject("tourist-sub"))
                                .authorities(new SimpleGrantedAuthority("ROLE_TOURIST"))))
                .andExpect(status().isOk());
    }

    @Test
    void destinationsWithAgent_returnsOk() throws Exception {
        mockMvc.perform(get("/api/v1/destinations")
                        .with(jwt().jwt(j -> j.subject("service-account-tourism-agent"))
                                .authorities(new SimpleGrantedAuthority("ROLE_TOURISM_AGENT"))))
                .andExpect(status().isOk());
    }

    @Test
    void adminApproveWithTourist_returnsForbidden() throws Exception {
        mockMvc.perform(post("/api/v1/admin/operators/" + UUID.randomUUID() + "/approve")
                        .with(jwt().jwt(j -> j.subject("tourist-sub"))
                                .authorities(new SimpleGrantedAuthority("ROLE_TOURIST"))))
                .andExpect(status().isForbidden());
    }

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

