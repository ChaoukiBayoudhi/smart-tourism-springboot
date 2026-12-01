package tn.sesame.smartTourism.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

public record TourOfferRequest(
        @NotNull(message = "tourismPlaceId is required")
        UUID tourismPlaceId,

        @NotBlank(message = "offering title could not be blank")
        String title,

        String description,

        @NotNull(message = "basePrice is required")
        @DecimalMin(value = "0.0", message = "basePrice must be non-negative")
        BigDecimal basePrice,

        String currency,
        boolean active,

        @Min(1)
        Integer durationMinutes,

        @Min(1)
        Integer maximumParticipants,

        String language,
        Set<UUID> tourGuideIds
) {
}
