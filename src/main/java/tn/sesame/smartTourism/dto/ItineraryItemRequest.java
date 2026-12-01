package tn.sesame.smartTourism.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record ItineraryItemRequest(
        @NotNull(message = "itineraryId is required")
        UUID itineraryId,

        @NotNull(message = "tourismPlaceId is required")
        UUID tourismPlaceId,

        UUID bookingId,

        @NotNull(message = "sequence is required")
        @Min(value = 1, message = "sequence must be at least 1")
        Integer sequence,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime startTime,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime endTime,

        String notes
) {
}
