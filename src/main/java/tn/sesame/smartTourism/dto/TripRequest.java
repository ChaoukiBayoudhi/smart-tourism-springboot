package tn.sesame.smartTourism.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TripRequest(
        @NotBlank(message = "trip title could not be blank")
        String title,

        @NotNull(message = "startDate is required")
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate startDate,

        @NotNull(message = "endDate is required")
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate endDate,

        @DecimalMin(value = "0.0", message = "estimatedBudget must be non-negative")
        BigDecimal estimatedBudget,

        @Size(min = 3, max = 3, message = "currency must be a 3-letter ISO code")
        String currency
) {
}
