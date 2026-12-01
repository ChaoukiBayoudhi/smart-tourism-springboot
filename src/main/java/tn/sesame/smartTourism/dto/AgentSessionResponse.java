package tn.sesame.smartTourism.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.UUID;

public record AgentSessionResponse(
        UUID id,
        String sessionReference,
        UUID touristId,
        UUID aiTravelAgentId,
        String status,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime startedAt,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime endedAt
) {
}
