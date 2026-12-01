package tn.sesame.smartTourism.dto;

import java.util.UUID;

public record MCPToolResponse(
        UUID id,
        UUID mcpServerId,
        String name,
        String description,
        String inputSchema,
        String requiredScope
) {
}
