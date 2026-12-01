package tn.sesame.smartTourism.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import tn.sesame.smartTourism.Entities.TripStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record TripResponse(
        UUID id,
        UUID touristId,
        UUID agentSessionId,
        String title,
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate startDate,
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate endDate,
        BigDecimal estimatedBudget,
        String currency,
        TripStatus status
) {
}
