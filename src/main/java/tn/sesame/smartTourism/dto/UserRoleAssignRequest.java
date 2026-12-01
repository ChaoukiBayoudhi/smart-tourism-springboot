package tn.sesame.smartTourism.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record UserRoleAssignRequest(
        @NotNull(message = "userId is required")
        UUID userId,

        @NotNull(message = "roleId is required")
        UUID roleId
) {
}
