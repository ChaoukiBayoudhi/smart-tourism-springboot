package tn.sesame.smartTourism.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import tn.sesame.smartTourism.Entities.PaymentMethod;
import tn.sesame.smartTourism.Entities.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        UUID bookingId,
        String transactionReference,
        BigDecimal amount,
        String currency,
        PaymentMethod method,
        PaymentStatus status,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime paidAt
) {
}
