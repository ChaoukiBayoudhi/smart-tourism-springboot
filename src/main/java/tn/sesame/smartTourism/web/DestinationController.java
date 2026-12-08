package tn.sesame.smartTourism.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.sesame.smartTourism.Services.DestinationService;
import tn.sesame.smartTourism.dto.DestinationRequest;
import tn.sesame.smartTourism.dto.DestinationResponse;

import java.util.List;
import java.util.UUID;

/**
 * Destination catalogue API under {@code /api/v1/destinations}.
 *
 * <p>Reads are shared with tourists and AI agents. Writes are reserved for
 * tourism operators and admins (content stewards), not hotel managers or agents.
 */
@RestController
@RequestMapping("/api/v1/destinations")
@RequiredArgsConstructor
public class DestinationController {

    private final DestinationService destinationService;

    /**
     * Search destinations. Default lab example filters {@code region=Tunisia}.
     * Pass {@code country} to override the region-based search.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('TOURIST','TOURISM_OPERATOR','ADMIN','TOURISM_AGENT','HOTEL_MANAGER')")
    public ResponseEntity<List<DestinationResponse>> search(
            @RequestParam(required = false) String country,
            @RequestParam(required = false, defaultValue = "Tunisia") String region) {
        if (country != null && !country.isBlank()) {
            return ResponseEntity.ok(destinationService.search(country, null));
        }
        return ResponseEntity.ok(destinationService.search(null, region));
    }

    /** Get a single destination by id. */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('TOURIST','TOURISM_OPERATOR','ADMIN','TOURISM_AGENT','HOTEL_MANAGER')")
    public ResponseEntity<DestinationResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(destinationService.getById(id));
    }

    /** Create a destination — operators and admins only. */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','TOURISM_OPERATOR')")
    public ResponseEntity<DestinationResponse> create(@Valid @RequestBody DestinationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(destinationService.create(request));
    }

    /** Update a destination — operators and admins only. */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TOURISM_OPERATOR')")
    public ResponseEntity<DestinationResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody DestinationRequest request) {
        return ResponseEntity.ok(destinationService.update(id, request));
    }

    /** Hard delete — admin only (destructive catalogue change). */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        destinationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
