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
@ToString(exclude = {"toolExecutions"})
@Entity
@Table(name = "access_policies")
public class AccessPolicy {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @NotBlank(message = "policy name could not be blank")
    @Column(nullable = false, unique = true)
    String name;

    @NotBlank(message = "resource could not be blank")
    @Column(nullable = false)
    String resource;

    @NotBlank(message = "action could not be blank")
    @Column(nullable = false)
    String action;

    @NotBlank(message = "effect could not be blank")
    @Column(nullable = false)
    String effect;

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "accessPolicy")
    List<ToolExecution> toolExecutions = new ArrayList<>();
}
