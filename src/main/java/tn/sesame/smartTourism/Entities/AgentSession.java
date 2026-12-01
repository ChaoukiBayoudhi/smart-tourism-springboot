package tn.sesame.smartTourism.Entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"tourist", "aiTravelAgent", "toolExecutions", "trips"})
@Entity
@Table(name = "agent_sessions")
public class AgentSession {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @NotBlank(message = "sessionReference could not be blank")
    @Column(nullable = false, unique = true)
    String sessionReference;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    LocalDateTime startedAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    LocalDateTime endedAt;

    String status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tourist_id", nullable = false)
    Tourist tourist;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ai_travel_agent_id", nullable = false)
    AITravelAgent aiTravelAgent;

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "agentSession", cascade = CascadeType.ALL, orphanRemoval = true)
    List<ToolExecution> toolExecutions = new ArrayList<>();

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "agentSession")
    List<Trip> trips = new ArrayList<>();

    @PrePersist
    protected void onStart() {
        if (this.startedAt == null) {
            this.startedAt = LocalDateTime.now();
        }
    }
}
