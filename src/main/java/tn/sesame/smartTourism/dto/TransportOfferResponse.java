package tn.sesame.smartTourism.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransportOfferResponse(
        UUID id,
        UUID tourismPlaceId,
        String title,
        String description,
        BigDecimal basePrice,
        String currency,
        boolean active,
        String origin,
        String destination,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime departureTime,
        Integer availableSeats
) {
}
