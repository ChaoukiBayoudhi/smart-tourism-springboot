package tn.sesame.smartTourism.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record RecommendationResponse(
        UUID id,
        UUID tripId,
        UUID itineraryId,
        UUID tourismPlaceId,
        String explanation,
        BigDecimal confidenceScore,
        String algorithm,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime generatedAt
) {
}
