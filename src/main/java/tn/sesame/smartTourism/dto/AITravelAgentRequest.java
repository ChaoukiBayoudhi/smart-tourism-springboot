package tn.sesame.smartTourism.dto;

import jakarta.validation.constraints.NotBlank;

public record AITravelAgentRequest(
        @NotBlank(message = "agent name could not be blank")
        String name,

        @NotBlank(message = "model could not be blank")
        String model,

        String purpose,
        boolean active
) {
}
