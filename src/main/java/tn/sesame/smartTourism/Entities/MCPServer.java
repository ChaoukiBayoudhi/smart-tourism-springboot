package tn.sesame.smartTourism.Entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"mcpTools", "externalAPIIntegrations"})
@Entity
@Table(name = "mcp_servers")
public class MCPServer {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @NotBlank(message = "server name could not be blank")
    @Column(nullable = false, unique = true)
    String name;

    @NotBlank(message = "endpoint could not be blank")
    @Column(nullable = false)
    String endpoint;

    String protocolVersion;
    boolean active;

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "mcpServer", cascade = CascadeType.ALL, orphanRemoval = true)
    List<MCPTool> mcpTools = new ArrayList<>();

    @JsonIgnore
    @Builder.Default
    @ManyToMany
    @JoinTable(
            name = "mcp_server_external_apis",
            joinColumns = @JoinColumn(name = "mcp_server_id"),
            inverseJoinColumns = @JoinColumn(name = "external_api_id")
    )
    Set<ExternalAPIIntegration> externalAPIIntegrations = new HashSet<>();
}
