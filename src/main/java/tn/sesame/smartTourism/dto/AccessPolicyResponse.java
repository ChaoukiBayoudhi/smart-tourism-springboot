package tn.sesame.smartTourism.dto;

import java.util.UUID;

public record AccessPolicyResponse(
        UUID id,
        String name,
        String resource,
        String action,
        String effect
) {
}
