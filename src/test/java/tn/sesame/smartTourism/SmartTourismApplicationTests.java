package tn.sesame.smartTourism;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tn.sesame.smartTourism.Entities.*;
import tn.sesame.smartTourism.Repositories.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class SmartTourismApplicationTests {

    @Autowired private TouristRepository touristRepository;
    @Autowired private AdministratorRepository administratorRepository;
    @Autowired private TourGuideRepository tourGuideRepository;
    @Autowired private DestinationRepository destinationRepository;
    @Autowired private AccommodationRepository accommodationRepository;
    @Autowired private TourismProviderRepository tourismProviderRepository;
    @Autowired private TripRepository tripRepository;
    @Autowired private BookingRepository bookingRepository;
    @Autowired private BookableOfferingRepository bookableOfferingRepository;
    @Autowired private PaymentRepository paymentRepository;
    @Autowired private AITravelAgentRepository aiTravelAgentRepository;
    @Autowired private AgentSessionRepository agentSessionRepository;
    @Autowired private MCPServerRepository mcpServerRepository;
    @Autowired private MCPToolRepository mcpToolRepository;
    @Autowired private AccessPolicyRepository accessPolicyRepository;
    @Autowired private ToolExecutionRepository toolExecutionRepository;

    @Test
    void contextLoads() {
    }

    @Test
    @Transactional
    void domainEntitiesAndRelationshipsPersistCleanly() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);

        // BC1: User inheritance hierarchy (JOINED)
        Tourist tourist = touristRepository.save(Tourist.builder()
                .username("amira_" + suffix)
                .firstName("Amira")
                .lastName("Ben Ali")
                .email("amira." + suffix + "@example.tn")
                .phone("22123456")
                .active(true)
                .nationality("Tunisian")
                .preferredLanguage("fr")
                .travelPreferences("Cultural, Coastal")
                .build());

        Administrator admin = administratorRepository.save(Administrator.builder()
                .username("sami_" + suffix)
                .firstName("Sami")
                .lastName("Trabelsi")
                .email("sami." + suffix + "@example.tn")
                .phone("55123456")
                .active(true)
                .department("Platform Governance")
                .build());

        TourGuide guide = tourGuideRepository.save(TourGuide.builder()
                .username("karim_" + suffix)
                .firstName("Karim")
                .lastName("Mansouri")
                .email("karim." + suffix + "@example.tn")
                .phone("98123456")
                .active(true)
                .licenseNumber("LIC-" + suffix)
                .hourlyRate(new BigDecimal("85.00"))
                .verified(true)
                .build());

        assertThat(tourist.getId()).isNotNull();
        assertThat(admin.getId()).isNotNull();
        assertThat(guide.getId()).isNotNull();

        // BC4 & BC5: Destination, GeoLocation (@Embeddable), TourismProvider (SINGLE_TABLE), Accommodation (JOINED)
        Destination destination = destinationRepository.save(Destination.builder()
                .name("Sidi Bou Said")
                .country("Tunisia")
                .region("Tunis")
                .climate("Mediterranean")
                .active(true)
                .center(GeoLocation.builder()
                        .latitude(new BigDecimal("36.8687000"))
                        .longitude(new BigDecimal("10.3417000"))
                        .timezone("Africa/Tunis")
                        .build())
                .build());

        TourOperator operator = (TourOperator) tourismProviderRepository.save(TourOperator.builder()
                .businessName("Carthage Heritage Tours")
                .registrationNumber("REG-" + suffix)
                .email("contact." + suffix + "@carthagetours.tn")
                .phone("71123456")
                .verified(true)
                .specialization("Cultural Heritage")
                .certification("ONTT-2026")
                .registeredAddress(Address.builder()
                        .street("Avenue Habib Bourguiba")
                        .city("Tunis")
                        .country("Tunisia")
                        .postalCode("1000")
                        .build())
                .build());

        Accommodation hotel = accommodationRepository.save(Accommodation.builder()
                .name("Dar El Marsa")
                .category("HOTEL")
                .starRating(5)
                .checkInHour(14)
                .checkOutHour(12)
                .averageRating(new BigDecimal("4.85"))
                .active(true)
                .destination(destination)
                .tourismProvider(operator)
                .coordinates(GeoLocation.builder()
                        .latitude(new BigDecimal("36.8783000"))
                        .longitude(new BigDecimal("10.3247000"))
                        .timezone("Africa/Tunis")
                        .build())
                .location(Address.builder()
                        .street("Corniche La Marsa")
                        .city("La Marsa")
                        .country("Tunisia")
                        .postalCode("2070")
                        .build())
                .build());

        // BC5: BookableOffering (JOINED) + Booking/BookingItem Composition + Payment
        RoomOffer roomOffer = (RoomOffer) bookableOfferingRepository.save(RoomOffer.builder()
                .title("Sea View Junior Suite")
                .basePrice(new BigDecimal("350.00"))
                .currency("TND")
                .active(true)
                .tourismPlace(hotel)
                .roomType("JUNIOR_SUITE")
                .capacity(2)
                .availableRooms(4)
                .build());

        Booking booking = Booking.builder()
                .reference("BK-" + suffix)
                .status(BookingStatus.CONFIRMED)
                .totalAmount(new BigDecimal("700.00"))
                .currency("TND")
                .tourist(tourist)
                .build();
        booking.getItems().add(BookingItem.builder()
                .booking(booking)
                .bookableOffering(roomOffer)
                .quantity(2)
                .unitPrice(new BigDecimal("350.00"))
                .subtotal(new BigDecimal("700.00"))
                .build());
        booking = bookingRepository.save(booking);

        Payment payment = paymentRepository.save(Payment.builder()
                .transactionReference("TX-" + suffix)
                .amount(new BigDecimal("700.00"))
                .currency("TND")
                .method(PaymentMethod.CARD)
                .status(PaymentStatus.PAID)
                .paidAt(LocalDateTime.now())
                .booking(booking)
                .build());

        assertThat(booking.getItems()).hasSize(1);
        assertThat(payment.getId()).isNotNull();

        // BC3: Trip -> Itinerary -> ItineraryItem Composition
        Trip trip = Trip.builder()
                .title("Tunis Coastal Weekend")
                .startDate(LocalDate.of(2026, 12, 10))
                .endDate(LocalDate.of(2026, 12, 13))
                .estimatedBudget(new BigDecimal("1200.00"))
                .currency("TND")
                .status(TripStatus.PLANNED)
                .tourist(tourist)
                .build();
        Itinerary itinerary = Itinerary.builder()
                .title("Day 1 - Sidi Bou Said & La Marsa")
                .totalDuration(360)
                .trip(trip)
                .build();
        itinerary.getDestinations().add(destination);
        itinerary.getItems().add(ItineraryItem.builder()
                .sequence(1)
                .startTime(LocalDateTime.of(2026, 12, 10, 14, 0))
                .endTime(LocalDateTime.of(2026, 12, 10, 18, 0))
                .notes("Check-in and seafront walk")
                .itinerary(itinerary)
                .tourismPlace(hotel)
                .booking(booking)
                .build());
        trip.getItineraries().add(itinerary);
        trip = tripRepository.save(trip);

        assertThat(trip.getItineraries()).hasSize(1);
        assertThat(trip.getItineraries().getFirst().getItems()).hasSize(1);

        // BC2: Agentic AI & MCP Infrastructure
        AITravelAgent agent = aiTravelAgentRepository.save(AITravelAgent.builder()
                .name("SmartTourismConcierge")
                .model("llama3.2")
                .purpose("Trip planning and destination discovery")
                .active(true)
                .build());
        AgentSession session = agentSessionRepository.save(AgentSession.builder()
                .sessionReference("SESS-" + suffix)
                .status("ACTIVE")
                .tourist(tourist)
                .aiTravelAgent(agent)
                .build());
        MCPServer server = mcpServerRepository.save(MCPServer.builder()
                .name("tourism-mcp-" + suffix)
                .endpoint("http://localhost:8081/mcp")
                .protocolVersion("2025-03-26")
                .active(true)
                .build());
        MCPTool tool = mcpToolRepository.save(MCPTool.builder()
                .name("search_destinations")
                .description("Search destinations by region")
                .requiredScope("read:hotels")
                .mcpServer(server)
                .build());
        AccessPolicy policy = accessPolicyRepository.save(AccessPolicy.builder()
                .name("allow-read-destinations-" + suffix)
                .resource("destinations")
                .action("read")
                .effect("ALLOW")
                .build());
        ToolExecution execution = toolExecutionRepository.save(ToolExecution.builder()
                .mcpTool(tool)
                .agentSession(session)
                .accessPolicy(policy)
                .inputParameters("{\"region\":\"Tunisia\"}")
                .outputResult("[\"Sidi Bou Said\"]")
                .executionStatus("SUCCESS")
                .durationMs(42)
                .build());

        assertThat(execution.getId()).isNotNull();
    }
}
