package tn.sesame.smartTourism.Entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"mcpTool", "agentSession", "accessPolicy", "externalAPIIntegration"})
@Entity
@Table(name = "tool_executions")
public class ToolExecution {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    LocalDateTime executedAt;

    @Column(columnDefinition = "TEXT")
    String inputParameters;

    @Column(columnDefinition = "TEXT")
    String outputResult;

    String executionStatus;
    Integer durationMs;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mcp_tool_id", nullable = false)
    MCPTool mcpTool;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agent_session_id", nullable = false)
    AgentSession agentSession;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "access_policy_id", nullable = false)
    AccessPolicy accessPolicy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "external_api_integration_id")
    ExternalAPIIntegration externalAPIIntegration;

    @PrePersist
    protected void onExecute() {
        if (this.executedAt == null) {
            this.executedAt = LocalDateTime.now();
        }
    }
}
