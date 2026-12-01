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
@ToString(exclude = {"rolePermissions"})
@Entity
@Table(name = "permissions",
        uniqueConstraints = {
                @UniqueConstraint(name = "unique_resource_action", columnNames = {"resource", "action"})
        })
public class Permission {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @NotBlank(message = "resource could not be blank")
    @Column(nullable = false)
    String resource;

    @NotBlank(message = "action could not be blank")
    @Column(nullable = false)
    String action;

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "permission", cascade = CascadeType.ALL, orphanRemoval = true)
    List<RolePermission> rolePermissions = new ArrayList<>();
}
