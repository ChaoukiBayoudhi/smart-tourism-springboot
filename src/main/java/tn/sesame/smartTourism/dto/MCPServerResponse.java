package tn.sesame.smartTourism.dto;

import java.util.UUID;

public record MCPServerResponse(
        UUID id,
        String name,
        String endpoint,
        String protocolVersion,
        boolean active
) {
}
