package tn.sesame.smartTourism.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record BookingItemResponse(
        UUID id,
        UUID bookableOfferingId,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal subtotal
) {
}
