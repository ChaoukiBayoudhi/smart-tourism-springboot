package tn.sesame.smartTourism.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record RestaurantRequest(
        @NotBlank(message = "place name could not be blank")
        String name,

        String description,
        String category,
        String openingHours,
        UUID destinationId,
        UUID tourismProviderId,

        @Valid
        GeoLocationDto coordinates,

        @Valid
        AddressDto location,

        String cuisineType,
        String priceRange,
        boolean reservationRequired
) {
}
