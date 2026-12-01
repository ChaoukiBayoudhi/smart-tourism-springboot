package tn.sesame.smartTourism.dto;

import jakarta.validation.constraints.NotBlank;

public record PermissionRequest(
        @NotBlank(message = "resource could not be blank")
        String resource,

        @NotBlank(message = "action could not be blank")
        String action
) {
}
