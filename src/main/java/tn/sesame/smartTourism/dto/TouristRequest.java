package tn.sesame.smartTourism.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record TouristRequest(
        @NotBlank(message = "username could not be blank")
        String username,

        @NotBlank(message = "email could not be blank")
        @Email(message = "email must be valid")
        String email,

        @NotBlank(message = "firstName could not be blank")
        String firstName,

        @NotBlank(message = "lastName could not be blank")
        String lastName,

        @Pattern(regexp = "\\d{8}", message = "phone must contain exactly 8 digits")
        String phone,

        String nationality,
        String preferredLanguage,
        String travelPreferences
) {
}
