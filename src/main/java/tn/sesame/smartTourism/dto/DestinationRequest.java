package tn.sesame.smartTourism.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

public record DestinationRequest(
        @NotBlank(message = "destination name could not be blank")
        String name,

        String description,

        @NotBlank(message = "country could not be blank")
        String country,

        String region,
        String climate,
        boolean active,

        @Valid
        GeoLocationDto center
) {
}
