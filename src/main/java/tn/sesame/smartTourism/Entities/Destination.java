package tn.sesame.smartTourism.Entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"places"})
@Entity
@Table(name = "destinations")
public class Destination {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @NotBlank(message = "destination name could not be blank")
    @Column(nullable = false)
    String name;

    @Column(columnDefinition = "TEXT")
    String description;

    @NotBlank(message = "country could not be blank")
    @Column(nullable = false)
    String country;

    String region;
    String climate;
    boolean active;

    @Embedded
    GeoLocation center;

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "destination")
    List<TourismPlace> places = new ArrayList<>();
}
