package tn.sesame.smartTourism.Entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true, exclude = {"preferences", "interactedAgents", "agentSessions", "trips", "bookings", "reviews"})
@Entity
@Table(name = "tourists")
public class Tourist extends User {

    String nationality;
    String preferredLanguage;

    @Column(columnDefinition = "TEXT")
    String travelPreferences;

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "tourist", cascade = CascadeType.ALL, orphanRemoval = true)
    List<TravelPreference> preferences = new ArrayList<>();

    @JsonIgnore
    @Builder.Default
    @ManyToMany
    @JoinTable(
            name = "tourist_ai_agents",
            joinColumns = @JoinColumn(name = "tourist_id"),
            inverseJoinColumns = @JoinColumn(name = "agent_id")
    )
    Set<AITravelAgent> interactedAgents = new HashSet<>();

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "tourist")
    List<AgentSession> agentSessions = new ArrayList<>();

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "tourist")
    List<Trip> trips = new ArrayList<>();

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "tourist")
    List<Booking> bookings = new ArrayList<>();

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "tourist")
    List<Review> reviews = new ArrayList<>();
}
