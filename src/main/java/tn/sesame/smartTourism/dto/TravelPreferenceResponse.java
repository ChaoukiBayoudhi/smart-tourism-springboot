package tn.sesame.smartTourism.dto;

import java.util.UUID;

public record TravelPreferenceResponse(
        UUID id,
        UUID touristId,
        String category,
        String preferenceValue,
        Integer priority
) {
}
