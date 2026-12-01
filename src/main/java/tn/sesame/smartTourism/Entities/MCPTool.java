package tn.sesame.smartTourism.Entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"mcpServer", "toolExecutions"})
@Entity
@Table(name = "mcp_tools")
public class MCPTool {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @NotBlank(message = "tool name could not be blank")
    @Column(nullable = false)
    String name;

    @Column(columnDefinition = "TEXT")
    String description;

    @Column(columnDefinition = "TEXT")
    String inputSchema;

    String requiredScope;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mcp_server_id", nullable = false)
    MCPServer mcpServer;

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "mcpTool")
    List<ToolExecution> toolExecutions = new ArrayList<>();
}
