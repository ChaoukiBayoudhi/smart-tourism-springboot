package tn.sesame.smartTourism.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TourGuideResponse(
        UUID id,
        String username,
        String firstName,
        String lastName,
        String email,
        String phone,
        boolean active,
        String licenseNumber,
        String biography,
        BigDecimal hourlyRate,
        boolean verified,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime createdAt
) {
}
