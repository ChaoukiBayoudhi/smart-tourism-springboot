package tn.sesame.smartTourism.Entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.UUID;

@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"tourismPlace"})
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Table(name = "bookable_offerings")
public class BookableOffering {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @NotBlank(message = "offering title could not be blank")
    @Column(nullable = false)
    String title;

    @Column(columnDefinition = "TEXT")
    String description;

    @DecimalMin(value = "0.0", message = "basePrice must be non-negative")
    @Column(precision = 12, scale = 2, nullable = false)
    BigDecimal basePrice;

    @Column(length = 10)
    String currency;

    boolean active;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tourism_place_id", nullable = false)
    TourismPlace tourismPlace;
}
