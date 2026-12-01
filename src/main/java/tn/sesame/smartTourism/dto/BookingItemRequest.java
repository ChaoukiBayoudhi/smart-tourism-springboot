package tn.sesame.smartTourism.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

// Security-by-design: unitPrice and subtotal are strictly calculated server-side
// from BookableOffering.basePrice to prevent client-side price tampering.
public record BookingItemRequest(
        @NotNull(message = "bookableOfferingId is required")
        UUID bookableOfferingId,

        @NotNull(message = "quantity is required")
        @Min(value = 1, message = "quantity must be at least 1")
        Integer quantity
) {
}
