package tn.sesame.smartTourism.Entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"user"})
@Entity
@Table(name = "notifications")
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @NotBlank(message = "title could not be blank")
    @Column(nullable = false)
    String title;

    @NotBlank(message = "message could not be blank")
    @Column(nullable = false, columnDefinition = "TEXT")
    String message;

    String channel;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    LocalDateTime sentAt;

    @Column(name = "is_read", nullable = false)
    boolean read;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    User user;

    @PrePersist
    protected void onSend() {
        if (this.sentAt == null) {
            this.sentAt = LocalDateTime.now();
        }
    }
}
