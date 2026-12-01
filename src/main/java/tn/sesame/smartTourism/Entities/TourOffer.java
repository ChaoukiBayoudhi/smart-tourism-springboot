package tn.sesame.smartTourism.Entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.HashSet;
import java.util.Set;

@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true, exclude = {"tourGuides"})
@Entity
@Table(name = "tour_offers")
public class TourOffer extends BookableOffering {
    Integer durationMinutes;
    Integer maximumParticipants;
    String language;

    @JsonIgnore
    @Builder.Default
    @ManyToMany
    @JoinTable(
            name = "tour_offer_guides",
            joinColumns = @JoinColumn(name = "tour_offer_id"),
            inverseJoinColumns = @JoinColumn(name = "tour_guide_id")
    )
    Set<TourGuide> tourGuides = new HashSet<>();
}
