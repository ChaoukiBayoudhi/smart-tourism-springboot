package tn.sesame.smartTourism.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record TravelPreferenceRequest(
        @NotBlank(message = "category could not be blank")
        String category,

        @NotBlank(message = "preferenceValue could not be blank")
        String preferenceValue,

        @Min(1)
        @Max(10)
        Integer priority
) {
}
