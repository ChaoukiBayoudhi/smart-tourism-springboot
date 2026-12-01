package tn.sesame.smartTourism.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

// Security-by-design: totalAmount, status, and touristId are never accepted
// from client payloads (touristId comes from JWT sub; totalAmount is computed server-side).
public record BookingRequest(
        @Size(min = 3, max = 3, message = "currency must be a 3-letter ISO code")
        String currency,

        @NotEmpty(message = "booking must contain at least one item")
        List<@Valid BookingItemRequest> items
) {
}
