package tn.sesame.smartTourism.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record AttractionResponse(
        UUID id,
        String name,
        String description,
        String category,
        String openingHours,
        BigDecimal averageRating,
        boolean active,
        UUID destinationId,
        UUID tourismProviderId,
        GeoLocationDto coordinates,
        AddressDto location,
        String attractionType,
        BigDecimal entranceFee,
        Integer estimatedVisitMinutes
) {
}
