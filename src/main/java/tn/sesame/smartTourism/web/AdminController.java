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

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final TourismProviderRepository tourismProviderRepository;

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
