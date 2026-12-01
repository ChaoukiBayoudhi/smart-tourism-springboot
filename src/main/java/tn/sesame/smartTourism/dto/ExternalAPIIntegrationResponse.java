package tn.sesame.smartTourism.dto;

import java.util.UUID;

public record ExternalAPIIntegrationResponse(
        UUID id,
        String providerName,
        String baseUrl,
        String apiType,
        boolean active
) {
}
