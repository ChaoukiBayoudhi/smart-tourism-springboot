package tn.sesame.smartTourism.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ItineraryResponse(
        UUID id,
        UUID tripId,
        String title,
        Integer totalDuration,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime createdAt,
        List<ItineraryItemResponse> items
) {
}
