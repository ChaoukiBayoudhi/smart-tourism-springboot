package tn.sesame.smartTourism.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record MCPToolRequest(
        @NotNull(message = "mcpServerId is required")
        UUID mcpServerId,

        @NotBlank(message = "tool name could not be blank")
        String name,

        String description,
        String inputSchema,
        String requiredScope
) {
}
