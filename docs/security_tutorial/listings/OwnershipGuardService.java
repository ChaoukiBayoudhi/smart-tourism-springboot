package tn.sesame.smartTourism.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import tn.sesame.smartTourism.Repositories.AccommodationRepository;
import tn.sesame.smartTourism.Repositories.BookingRepository;
import tn.sesame.smartTourism.Repositories.ReviewRepository;
import tn.sesame.smartTourism.Repositories.TripRepository;

import java.util.UUID;

/**
 * Protects against Broken Object Level Authorization (BOLA / IDOR).
 *
 * <p><b>Problem we solve:</b> role checks alone are not enough. Two hotel managers
 * both have {@code ROLE_HOTEL_MANAGER}, but Manager A must not update Manager B's hotel
 * just by guessing the UUID in the URL.
 *
 * <p><b>How we use it:</b> controllers call this bean from SpEL, for example:
 * <pre>{@code
 * @PreAuthorize("hasRole('ADMIN') or @ownershipGuard.canModifyAccommodation(#hotelId, authentication)")
 * }</pre>
 * The bean name {@code ownershipGuard} comes from {@code @Service("ownershipGuard")}.
 *
 * <p>Each method returns {@code true} only when the JWT subject really owns
 * (or is allowed to manage) the target row in the database.
 */
@Service("ownershipGuard")
@RequiredArgsConstructor
public class OwnershipGuardService {

    private final AccommodationRepository accommodationRepository;
    private final TripRepository tripRepository;
    private final BookingRepository bookingRepository;
    private final ReviewRepository reviewRepository;

    /**
     * May this caller change the hotel with id {@code accommodationId}?
     *
     * <p>Allowed when either:
     * <ul>
     *   <li>the JWT {@code sub} matches the hotel's stored {@code managerSub}, or</li>
     *   <li>the JWT claim {@code managed_hotel_id} equals this hotel's id
     *       (useful when Keycloak issues a claim that pins a manager to one hotel).</li>
     * </ul>
     * Missing hotel, missing JWT, or mismatch → {@code false} (caller gets 403).
     */
    public boolean canModifyAccommodation(UUID accommodationId, Authentication authentication) {
        Jwt jwt = extractJwt(authentication);
        if (jwt == null || accommodationId == null) {
            return false;
        }
        String callerSub = jwt.getSubject();
        String managedHotelId = jwt.getClaimAsString("managed_hotel_id");
        return accommodationRepository.findById(accommodationId)
                .map(acc -> (callerSub != null && callerSub.equals(acc.getManagerSub()))
                        || accommodationId.toString().equals(managedHotelId))
                .orElse(false);
    }

    /**
     * True when the trip belongs to the tourist identified by the JWT subject.
     */
    public boolean ownsTrip(UUID tripId, Authentication authentication) {
        Jwt jwt = extractJwt(authentication);
        if (jwt == null || tripId == null || jwt.getSubject() == null) {
            return false;
        }
        return tripRepository.findById(tripId)
                .map(trip -> trip.getTourist() != null && ownsTourist(trip.getTourist().getKeycloakSub(),
                        trip.getTourist().getId(), jwt.getSubject()))
                .orElse(false);
    }

    /**
     * True when the booking belongs to the tourist behind this JWT.
     * Admins bypass this check in controllers with {@code hasRole('ADMIN') or ...}.
     */
    public boolean ownsBooking(UUID bookingId, Authentication authentication) {
        Jwt jwt = extractJwt(authentication);
        if (jwt == null || bookingId == null || jwt.getSubject() == null) {
            return false;
        }
        return bookingRepository.findById(bookingId)
                .map(booking -> booking.getTourist() != null && ownsTourist(booking.getTourist().getKeycloakSub(),
                        booking.getTourist().getId(), jwt.getSubject()))
                .orElse(false);
    }

    /**
     * True when the review was written by the tourist behind this JWT.
     */
    public boolean ownsReview(UUID reviewId, Authentication authentication) {
        Jwt jwt = extractJwt(authentication);
        if (jwt == null || reviewId == null || jwt.getSubject() == null) {
            return false;
        }
        return reviewRepository.findById(reviewId)
                .map(review -> review.getTourist() != null && ownsTourist(review.getTourist().getKeycloakSub(),
                        review.getTourist().getId(), jwt.getSubject()))
                .orElse(false);
    }

    /**
     * Links a Tourist row to a JWT subject.
     *
     * <p>Prefer {@code User.keycloakSub} (stable Keycloak user id). As a fallback,
     * some older data may have used the tourist UUID as the subject string.
     */
    private boolean ownsTourist(String keycloakSub, UUID touristId, String jwtSub) {
        if (jwtSub == null) {
            return false;
        }
        if (keycloakSub != null && jwtSub.equals(keycloakSub)) {
            return true;
        }
        return touristId != null && jwtSub.equals(touristId.toString());
    }

    /**
     * Pulls the JWT out of Spring's {@link Authentication}.
     * Returns {@code null} if the caller is anonymous or not JWT-based.
     */
    private Jwt extractJwt(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            return jwt;
        }
        return null;
    }
}
