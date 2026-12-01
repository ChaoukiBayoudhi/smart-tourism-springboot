package tn.sesame.smartTourism.dto;

import java.util.UUID;

public record MediaResponse(
        UUID id,
        UUID tourismPlaceId,
        String fileUrl,
        String mediaType,
        String caption
) {
}
