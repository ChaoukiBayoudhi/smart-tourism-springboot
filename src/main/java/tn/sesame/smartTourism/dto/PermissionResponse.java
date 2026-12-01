package tn.sesame.smartTourism.dto;

import java.util.UUID;

public record PermissionResponse(
        UUID id,
        String resource,
        String action
) {
}
