package tn.sesame.smartTourism.Entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"managedPlaces"})
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "provider_type", discriminatorType = DiscriminatorType.STRING)
@DiscriminatorValue("GENERAL_PROVIDER")
@Table(name = "tourism_providers")
public class TourismProvider {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @NotBlank(message = "businessName could not be blank")
    @Column(nullable = false)
    String businessName;

    @NotBlank(message = "registrationNumber could not be blank")
    @Column(nullable = false, unique = true)
    String registrationNumber;

    @Email(message = "email must be valid")
    String email;

    String phone;
    boolean verified;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "address_id")
    Address registeredAddress;

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "tourismProvider")
    List<TourismPlace> managedPlaces = new ArrayList<>();
}
