package tn.sesame.smartTourism.Entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"destination", "tourismProvider", "gallery", "reviews", "offerings"})
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Table(name = "tourism_places")
public class TourismPlace {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @NotBlank(message = "place name could not be blank")
    @Column(nullable = false)
    String name;

    @Column(columnDefinition = "TEXT")
    String description;

    String category;
    String openingHours;

    @Column(precision = 3, scale = 2)
    BigDecimal averageRating;

    boolean active;

    @Embedded
    GeoLocation coordinates;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "address_id")
    Address location;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_id")
    Destination destination;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tourism_provider_id")
    TourismProvider tourismProvider;

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "tourismPlace", cascade = CascadeType.ALL, orphanRemoval = true)
    List<Media> gallery = new ArrayList<>();

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "tourismPlace")
    List<Review> reviews = new ArrayList<>();

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "tourismPlace")
    List<BookableOffering> offerings = new ArrayList<>();
}
