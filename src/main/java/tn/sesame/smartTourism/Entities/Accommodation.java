package tn.sesame.smartTourism.Entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@Entity
@Table(name = "accommodations")
public class Accommodation extends TourismPlace {
    @Min(1)
    @Max(5)
    Integer starRating;

    Integer checkInHour;
    Integer checkOutHour;

    /**
     * Keycloak user id ({@code sub}) of the hotel manager who owns this row.
     * Compared by {@code OwnershipGuardService} so one manager cannot update
     * another manager's hotel by guessing the URL id (BOLA / IDOR defense).
     */
    String managerSub;
}
