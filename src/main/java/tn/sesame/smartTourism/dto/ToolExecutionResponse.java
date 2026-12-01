package tn.sesame.smartTourism.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.UUID;

public record ToolExecutionResponse(
        UUID id,
        UUID mcpToolId,
        UUID agentSessionId,
        UUID accessPolicyId,
        String executionStatus,
        Integer durationMs,
        String outputResult,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime executedAt
) {
}
