package tn.sesame.smartTourism.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record AccommodationRequest(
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

        @Min(1)
        @Max(5)
        Integer starRating,

        Integer checkInHour,
        Integer checkOutHour
) {
}
