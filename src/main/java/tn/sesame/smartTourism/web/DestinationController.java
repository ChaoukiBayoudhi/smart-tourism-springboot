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

@RestController
@RequestMapping("/api/v1/destinations")
@RequiredArgsConstructor
public class DestinationController {

    private final DestinationService destinationService;

    @GetMapping
    @PreAuthorize("hasAnyRole('TOURIST','TOURISM_OPERATOR','ADMIN','TOURISM_AGENT','HOTEL_MANAGER')")
    public ResponseEntity<List<DestinationResponse>> search(
            @RequestParam(required = false) String country,
            @RequestParam(required = false, defaultValue = "Tunisia") String region) {
        // Lab default example uses region=Tunisia; allow country override.
        if (country != null && !country.isBlank()) {
            return ResponseEntity.ok(destinationService.search(country, null));
        }
        return ResponseEntity.ok(destinationService.search(null, region));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('TOURIST','TOURISM_OPERATOR','ADMIN','TOURISM_AGENT','HOTEL_MANAGER')")
    public ResponseEntity<DestinationResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(destinationService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','TOURISM_OPERATOR')")
    public ResponseEntity<DestinationResponse> create(@Valid @RequestBody DestinationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(destinationService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TOURISM_OPERATOR')")
    public ResponseEntity<DestinationResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody DestinationRequest request) {
        return ResponseEntity.ok(destinationService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        destinationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
