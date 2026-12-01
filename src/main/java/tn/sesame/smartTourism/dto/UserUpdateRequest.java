package tn.sesame.smartTourism.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UserUpdateRequest(
        @NotBlank(message = "firstName could not be blank")
        String firstName,

        @NotBlank(message = "lastName could not be blank")
        String lastName,

        @Pattern(regexp = "\\d{8}", message = "phone must contain exactly 8 digits")
        String phone
) {
}
