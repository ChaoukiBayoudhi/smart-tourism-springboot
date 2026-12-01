package tn.sesame.smartTourism.Entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"tourist"})
@Entity
@Table(name = "travel_preferences")
public class TravelPreference {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @NotBlank(message = "category could not be blank")
    @Column(nullable = false)
    String category;

    @NotBlank(message = "preferenceValue could not be blank")
    @Column(nullable = false)
    String preferenceValue;

    Integer priority;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tourist_id", nullable = false)
    Tourist tourist;
}
