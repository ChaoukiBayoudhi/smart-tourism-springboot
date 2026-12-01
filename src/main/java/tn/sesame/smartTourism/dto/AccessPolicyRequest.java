package tn.sesame.smartTourism.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AccessPolicyRequest(
        @NotBlank(message = "policy name could not be blank")
        String name,

        @NotBlank(message = "resource could not be blank")
        String resource,

        @NotBlank(message = "action could not be blank")
        String action,

        @NotBlank(message = "effect could not be blank")
        @Pattern(regexp = "ALLOW|DENY", message = "effect must be ALLOW or DENY")
        String effect
) {
}
