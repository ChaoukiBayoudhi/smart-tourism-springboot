package tn.sesame.smartTourism.dto;

import java.util.UUID;

public record DestinationResponse(
        UUID id,
        String name,
        String description,
        String country,
        String region,
        String climate,
        boolean active,
        GeoLocationDto center
) {
}
