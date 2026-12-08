package tn.sesame.smartTourism.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.sesame.smartTourism.Entities.BookableOffering;
import tn.sesame.smartTourism.Entities.Booking;
import tn.sesame.smartTourism.Entities.BookingItem;
import tn.sesame.smartTourism.Entities.BookingStatus;
import tn.sesame.smartTourism.Entities.Tourist;
import tn.sesame.smartTourism.Repositories.BookableOfferingRepository;
import tn.sesame.smartTourism.Repositories.BookingRepository;
import tn.sesame.smartTourism.dto.BookingItemRequest;
import tn.sesame.smartTourism.dto.BookingRequest;
import tn.sesame.smartTourism.dto.BookingResponse;
import tn.sesame.smartTourism.exception.BusinessRuleException;
import tn.sesame.smartTourism.exception.ResourceNotFoundException;
import tn.sesame.smartTourism.mapper.BookingMapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Booking workflow: create, list mine, cancel.
 *
 * <p><b>Pricing rule:</b> unit prices are taken from the database offering,
 * never trusted from the client JSON. That stops OWASP-style price tampering.
 *
 * <p>The tourist attached to a booking comes from the JWT (via
 * {@link UserService#resolveOrCreateTourist}), so ownership stays consistent
 * with Keycloak's {@code sub} claim.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BookableOfferingRepository bookableOfferingRepository;
    private final UserService userService;
    private final BookingMapper bookingMapper;

    /**
     * Creates a PENDING booking for the tourist behind this JWT.
     * Totals are computed server-side from active offerings.
     */
    public BookingResponse create(BookingRequest request, Jwt jwt) {
        Tourist tourist = userService.resolveOrCreateTourist(jwt);

        Booking booking = Booking.builder()
                .reference("BK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .status(BookingStatus.PENDING)
                .currency(request.currency() != null ? request.currency() : "TND")
                .tourist(tourist)
                .items(new ArrayList<>())
                .build();

        BigDecimal total = BigDecimal.ZERO;
        for (BookingItemRequest itemRequest : request.items()) {
            BookableOffering offering = bookableOfferingRepository.findById(itemRequest.bookableOfferingId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Bookable offering not found: " + itemRequest.bookableOfferingId()));
            if (!offering.isActive()) {
                throw new BusinessRuleException("Offering is not active: " + offering.getId());
            }
            // Server-side price — ignore any client-supplied amount.
            BigDecimal unitPrice = offering.getBasePrice();
            BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(itemRequest.quantity()));
            BookingItem item = BookingItem.builder()
                    .quantity(itemRequest.quantity())
                    .unitPrice(unitPrice)
                    .subtotal(subtotal)
                    .bookableOffering(offering)
                    .booking(booking)
                    .build();
            booking.getItems().add(item);
            total = total.add(subtotal);
        }
        booking.setTotalAmount(total);

        Booking saved = bookingRepository.save(booking);
        return bookingMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public BookingResponse getById(UUID id) {
        return bookingMapper.toResponse(requireBooking(id));
    }

    /** Returns bookings for the tourist linked to this JWT subject. */
    @Transactional(readOnly = true)
    public List<BookingResponse> findMine(Jwt jwt) {
        Tourist tourist = userService.resolveOrCreateTourist(jwt);
        return bookingRepository.findByTouristId(tourist.getId()).stream()
                .map(bookingMapper::toResponse)
                .toList();
    }

    /**
     * Cancels a booking when the state allows it.
     * Ownership was already verified by the controller's {@code @PreAuthorize}.
     */
    public BookingResponse cancel(UUID id) {
        Booking booking = requireBooking(id);
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BusinessRuleException("Booking already cancelled");
        }
        if (booking.getStatus() == BookingStatus.COMPLETED) {
            throw new BusinessRuleException("Completed bookings cannot be cancelled");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        return bookingMapper.toResponse(booking);
    }

    private Booking requireBooking(UUID id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + id));
    }
}
