package tn.sesame.smartTourism.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record AddressDto(
        UUID id,
        String street,
        @NotBlank(message = "city could not be blank")
        String city,
        String region,
        @NotBlank(message = "country could not be blank")
        String country,
        String postalCode
) {
}
