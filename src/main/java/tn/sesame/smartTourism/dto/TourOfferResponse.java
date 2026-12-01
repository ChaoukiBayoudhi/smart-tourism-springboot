package tn.sesame.smartTourism.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record TourOfferResponse(
        UUID id,
        UUID tourismPlaceId,
        String title,
        String description,
        BigDecimal basePrice,
        String currency,
        boolean active,
        Integer durationMinutes,
        Integer maximumParticipants,
        String language
) {
}
