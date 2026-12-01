package tn.sesame.smartTourism.Entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"booking", "bookableOffering"})
@Entity
@Table(name = "booking_items")
public class BookingItem {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @Min(value = 1, message = "quantity must be at least 1")
    @Column(nullable = false)
    Integer quantity;

    @DecimalMin(value = "0.0", message = "unitPrice must be non-negative")
    @Column(precision = 12, scale = 2, nullable = false)
    BigDecimal unitPrice;

    @DecimalMin(value = "0.0", message = "subtotal must be non-negative")
    @Column(precision = 12, scale = 2, nullable = false)
    BigDecimal subtotal;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bookable_offering_id", nullable = false)
    BookableOffering bookableOffering;
}
