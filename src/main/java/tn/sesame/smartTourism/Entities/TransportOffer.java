package tn.sesame.smartTourism.Entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@Entity
@Table(name = "transport_offers")
public class TransportOffer extends BookableOffering {
    String origin;
    String destination;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    LocalDateTime departureTime;

    Integer availableSeats;
}
