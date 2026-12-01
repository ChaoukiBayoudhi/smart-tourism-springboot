package tn.sesame.smartTourism.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.util.UUID;

public record AttractionRequest(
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

        String attractionType,

        @DecimalMin(value = "0.0", message = "entranceFee must be non-negative")
        BigDecimal entranceFee,

        Integer estimatedVisitMinutes
) {
}
