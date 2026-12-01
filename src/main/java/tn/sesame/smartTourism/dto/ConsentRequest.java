package tn.sesame.smartTourism.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public record ConsentRequest(
        @NotBlank(message = "purpose could not be blank")
        String purpose,

        boolean granted,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime expiresAt
) {
}
