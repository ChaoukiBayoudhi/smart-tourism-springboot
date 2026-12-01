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
@ToString(exclude = {"agentSessions", "auditLogs", "tourists"})
@Entity
@Table(name = "ai_travel_agents")
public class AITravelAgent {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @NotBlank(message = "agent name could not be blank")
    @Column(nullable = false)
    String name;

    @NotBlank(message = "model could not be blank")
    @Column(nullable = false)
    String model;

    String purpose;
    boolean active;

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "aiTravelAgent")
    List<AgentSession> agentSessions = new ArrayList<>();

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "aiTravelAgent")
    List<AuditLog> auditLogs = new ArrayList<>();

    @JsonIgnore
    @Builder.Default
    @ManyToMany(mappedBy = "interactedAgents")
    Set<Tourist> tourists = new HashSet<>();
}
