package tn.sesame.smartTourism.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.UUID;

public record MediaRequest(
        @NotNull(message = "tourismPlaceId is required")
        UUID tourismPlaceId,

        @NotBlank(message = "fileUrl could not be blank")
        @Pattern(regexp = "^https://.*", message = "fileUrl must use HTTPS")
        String fileUrl,

        String mediaType,
        String caption
) {
}
