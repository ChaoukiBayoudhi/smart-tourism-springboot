package tn.sesame.smartTourism.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record TourismProviderRequest(
        @NotBlank(message = "businessName could not be blank")
        String businessName,

        @NotBlank(message = "registrationNumber could not be blank")
        String registrationNumber,

        @Email(message = "email must be valid")
        String email,

        String phone,

        @Valid
        AddressDto registeredAddress,

        // Optional subclass fields depending on providerType
        String providerType,
        String transportType,
        String serviceArea,
        String specialization,
        String certification
) {
}
