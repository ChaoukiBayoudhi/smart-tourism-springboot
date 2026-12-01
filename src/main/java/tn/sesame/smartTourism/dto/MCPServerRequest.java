package tn.sesame.smartTourism.dto;

import jakarta.validation.constraints.NotBlank;

public record MCPServerRequest(
        @NotBlank(message = "server name could not be blank")
        String name,

        @NotBlank(message = "endpoint could not be blank")
        String endpoint,

        String protocolVersion,
        boolean active
) {
}
