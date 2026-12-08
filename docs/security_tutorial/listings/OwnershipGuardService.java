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

@Service("ownershipGuard")
@RequiredArgsConstructor
public class OwnershipGuardService {

    private final AccommodationRepository accommodationRepository;
    private final TripRepository tripRepository;
    private final BookingRepository bookingRepository;
    private final ReviewRepository reviewRepository;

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

    private boolean ownsTourist(String keycloakSub, UUID touristId, String jwtSub) {
        if (jwtSub == null) {
            return false;
        }
        if (keycloakSub != null && jwtSub.equals(keycloakSub)) {
            return true;
        }
        return touristId != null && jwtSub.equals(touristId.toString());
    }

    private Jwt extractJwt(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof Jwt) {
            return (Jwt) authentication.getPrincipal();
        }
        return null;
    }
}
