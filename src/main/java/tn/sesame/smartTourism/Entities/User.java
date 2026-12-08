package tn.sesame.smartTourism.Entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"password", "createdAt", "consents", "notifications", "userRoles", "auditLogs"})
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Table(name = "users",
        uniqueConstraints = {
                @UniqueConstraint(name = "unique_email", columnNames = {"email"})
        })
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @NotBlank(message = "username could not be blank")
    @Column(nullable = false, unique = true)
    String username;

    String firstName;
    String lastName;

    @JsonIgnore
    // Password strength is validated on RegisterRequest (plaintext).
    // Do not put @Pattern here: after hashing, the stored value will no longer match.
    // In Keycloak-backed deployments, credential storage is delegated to Keycloak.
    String password;

    @Email(message = "email must be valid")
    @NotBlank(message = "email could not be blank")
    @Column(nullable = false)
    String email;

    @Pattern(regexp = "\\d{8}", message = "phone must contain exactly 8 digits")
    String phone;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    LocalDateTime createdAt;

    boolean active;

    /**
     * Keycloak subject claim ({@code sub}) for this person.
     *
     * <p>We keep a separate local primary key ({@code id}) for database relations,
     * and store Keycloak's stable user id here. Ownership checks and
     * {@code /users/me} look up rows by this field, not by inventing path UUIDs.
     * In Keycloak-backed mode, passwords live in Keycloak — not in {@code password}.
     */
    @Column(unique = true)
    String keycloakSub;

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    List<Consent> consents = new ArrayList<>();

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    List<Notification> notifications = new ArrayList<>();

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    List<UserRole> userRoles = new ArrayList<>();

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "user")
    List<AuditLog> auditLogs = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}
