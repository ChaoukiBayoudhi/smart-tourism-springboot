package tn.sesame.smartTourism.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import tn.sesame.smartTourism.Entities.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record BookingResponse(
        UUID id,
        String reference,
        UUID touristId,
        BookingStatus status,
        BigDecimal totalAmount,
        String currency,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime bookingDate,
        List<BookingItemResponse> items
) {
}
