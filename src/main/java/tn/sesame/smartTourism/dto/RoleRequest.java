package tn.sesame.smartTourism.dto;

import jakarta.validation.constraints.NotBlank;

public record RoleRequest(
        @NotBlank(message = "role name could not be blank")
        String name,
        String description
) {
}
