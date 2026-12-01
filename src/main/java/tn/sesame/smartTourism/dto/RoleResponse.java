package tn.sesame.smartTourism.dto;

import java.util.UUID;

public record RoleResponse(
        UUID id,
        String name,
        String description
) {
}
