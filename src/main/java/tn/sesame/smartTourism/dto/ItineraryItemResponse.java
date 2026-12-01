package tn.sesame.smartTourism.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.UUID;

public record ItineraryItemResponse(
        UUID id,
        UUID itineraryId,
        UUID tourismPlaceId,
        UUID bookingId,
        Integer sequence,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime startTime,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime endTime,
        String notes
) {
}
