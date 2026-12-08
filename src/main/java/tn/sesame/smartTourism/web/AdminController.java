package tn.sesame.smartTourism.web;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.sesame.smartTourism.Entities.TourismProvider;
import tn.sesame.smartTourism.Repositories.TourismProviderRepository;
import tn.sesame.smartTourism.exception.ResourceNotFoundException;

import java.util.Map;
import java.util.UUID;

/**
 * Privileged administration endpoints under {@code /api/v1/admin}.
 *
 * <p>URL rules in {@code SecurityConfig} already require {@code ADMIN}.
 * We still put {@code @PreAuthorize} on the method so the rule stays obvious
 * next to the code (defense in depth / clearer teaching).
 *
 * <p>Sensitive flags like {@code verified} are changed only here — never via
 * mass-assignment on a public DTO.
 */
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final TourismProviderRepository tourismProviderRepository;

    /**
     * Marks a tourism operator / provider as verified after human review.
     */
    @PostMapping("/operators/{operatorId}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> approveOperator(@PathVariable UUID operatorId) {
        TourismProvider provider = tourismProviderRepository.findById(operatorId)
                .orElseThrow(() -> new ResourceNotFoundException("Operator not found: " + operatorId));
        provider.setVerified(true);
        tourismProviderRepository.save(provider);
        return ResponseEntity.ok(Map.of(
                "operatorId", operatorId,
                "verified", true,
                "status", "APPROVED"
        ));
    }
}
