package tn.sesame.smartTourism.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransportOfferRequest(
        @NotNull(message = "tourismPlaceId is required")
        UUID tourismPlaceId,

        @NotBlank(message = "offering title could not be blank")
        String title,

        String description,

        @NotNull(message = "basePrice is required")
        @DecimalMin(value = "0.0", message = "basePrice must be non-negative")
        BigDecimal basePrice,

        String currency,
        boolean active,

        @NotBlank(message = "origin could not be blank")
        String origin,

        @NotBlank(message = "destination could not be blank")
        String destination,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime departureTime,

        @Min(0)
        Integer availableSeats
) {
}
