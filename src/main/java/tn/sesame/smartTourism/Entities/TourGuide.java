package tn.sesame.smartTourism.Entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true, exclude = {"tourOffers"})
@Entity
@Table(name = "tour_guides")
public class TourGuide extends User {

    @NotBlank(message = "licenseNumber could not be blank")
    @Column(nullable = false, unique = true)
    String licenseNumber;

    @Column(columnDefinition = "TEXT")
    String biography;

    @DecimalMin(value = "0.0", message = "hourlyRate must be non-negative")
    @Column(precision = 10, scale = 2)
    BigDecimal hourlyRate;

    boolean verified;

    @JsonIgnore
    @Builder.Default
    @ManyToMany(mappedBy = "tourGuides")
    Set<TourOffer> tourOffers = new HashSet<>();
}
