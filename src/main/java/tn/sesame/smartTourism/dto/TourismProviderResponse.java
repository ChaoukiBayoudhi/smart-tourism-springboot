package tn.sesame.smartTourism.dto;

import java.util.UUID;

public record TourismProviderResponse(
        UUID id,
        String businessName,
        String registrationNumber,
        String email,
        String phone,
        boolean verified,
        AddressDto registeredAddress
) {
}
