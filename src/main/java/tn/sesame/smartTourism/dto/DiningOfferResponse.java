package tn.sesame.smartTourism.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record DiningOfferResponse(
        UUID id,
        UUID tourismPlaceId,
        String title,
        String description,
        BigDecimal basePrice,
        String currency,
        boolean active,
        String mealType,
        Integer seatingCapacity
) {
}
