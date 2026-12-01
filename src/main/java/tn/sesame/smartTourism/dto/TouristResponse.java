package tn.sesame.smartTourism.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.UUID;

public record TouristResponse(
        UUID id,
        String username,
        String firstName,
        String lastName,
        String email,
        String phone,
        boolean active,
        String nationality,
        String preferredLanguage,
        String travelPreferences,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime createdAt
) {
}
