package tn.sesame.smartTourism.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AgentSessionRequest(
        @NotNull(message = "aiTravelAgentId is required")
        UUID aiTravelAgentId
) {
}
