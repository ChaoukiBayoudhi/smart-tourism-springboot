package tn.sesame.smartTourism.dto;

import jakarta.validation.constraints.NotNull;
import tn.sesame.smartTourism.Entities.PaymentMethod;

import java.util.UUID;

// PCI-DSS compliance: accepts tokenized gateway payment method only (never raw PAN/CVV).
public record PaymentRequest(
        @NotNull(message = "bookingId is required")
        UUID bookingId,

        @NotNull(message = "payment method is required")
        PaymentMethod method
) {
}
