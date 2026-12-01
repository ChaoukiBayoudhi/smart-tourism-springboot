package tn.sesame.smartTourism.Entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@Entity
@Table(name = "attractions")
public class Attraction extends TourismPlace {
    String attractionType;

    @DecimalMin(value = "0.0", message = "entranceFee must be non-negative")
    @Column(precision = 10, scale = 2)
    BigDecimal entranceFee;

    Integer estimatedVisitMinutes;
}
