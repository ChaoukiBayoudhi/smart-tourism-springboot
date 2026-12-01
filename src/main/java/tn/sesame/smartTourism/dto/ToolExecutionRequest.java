package tn.sesame.smartTourism.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ToolExecutionRequest(
        @NotNull(message = "mcpToolId is required")
        UUID mcpToolId,

        @NotNull(message = "agentSessionId is required")
        UUID agentSessionId,

        String inputParameters
) {
}
