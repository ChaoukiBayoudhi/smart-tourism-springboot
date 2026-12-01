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
@ToString(exclude = {"mcpServers", "toolExecutions"})
@Entity
@Table(name = "external_api_integrations")
public class ExternalAPIIntegration {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @NotBlank(message = "providerName could not be blank")
    @Column(nullable = false)
    String providerName;

    @NotBlank(message = "baseUrl could not be blank")
    @Column(nullable = false)
    String baseUrl;

    String apiType;
    boolean active;

    @JsonIgnore
    @Builder.Default
    @ManyToMany(mappedBy = "externalAPIIntegrations")
    Set<MCPServer> mcpServers = new HashSet<>();

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "externalAPIIntegration")
    List<ToolExecution> toolExecutions = new ArrayList<>();
}
