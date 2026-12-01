package tn.sesame.smartTourism.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Set;
import java.util.UUID;

public record ItineraryRequest(
        @NotNull(message = "tripId is required")
        UUID tripId,

        @NotBlank(message = "itinerary title could not be blank")
        String title,

        Set<UUID> destinationIds
) {
}
