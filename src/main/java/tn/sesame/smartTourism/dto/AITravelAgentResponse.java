package tn.sesame.smartTourism.dto;

import java.util.UUID;

public record AITravelAgentResponse(
        UUID id,
        String name,
        String model,
        String purpose,
        boolean active
) {
}
