package tn.sesame.smartTourism.dto;

import jakarta.validation.constraints.NotBlank;

public record ExternalAPIIntegrationRequest(
        @NotBlank(message = "providerName could not be blank")
        String providerName,

        @NotBlank(message = "baseUrl could not be blank")
        String baseUrl,

        String apiType,
        boolean active
) {
}
