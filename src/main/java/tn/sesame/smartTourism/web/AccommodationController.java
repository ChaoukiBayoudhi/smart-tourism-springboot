package tn.sesame.smartTourism.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import tn.sesame.smartTourism.Services.AccommodationService;
import tn.sesame.smartTourism.dto.AccommodationRequest;
import tn.sesame.smartTourism.dto.AccommodationResponse;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/hotels")
@RequiredArgsConstructor
public class AccommodationController {

    private final AccommodationService accommodationService;

    @GetMapping
    @PreAuthorize("hasAnyRole('TOURIST','HOTEL_MANAGER','ADMIN','TOURISM_OPERATOR','TOURISM_AGENT')")
    public ResponseEntity<List<AccommodationResponse>> list() {
        return ResponseEntity.ok(accommodationService.findAll());
    }

    @GetMapping("/{hotelId}")
    @PreAuthorize("hasAnyRole('TOURIST','HOTEL_MANAGER','ADMIN','TOURISM_OPERATOR','TOURISM_AGENT')")
    public ResponseEntity<AccommodationResponse> getById(@PathVariable UUID hotelId) {
        return ResponseEntity.ok(accommodationService.getById(hotelId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('HOTEL_MANAGER','ADMIN')")
    public ResponseEntity<AccommodationResponse> create(
            @Valid @RequestBody AccommodationRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accommodationService.create(request, jwt));
    }

    @PutMapping("/{hotelId}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('HOTEL_MANAGER') and @ownershipGuard.canModifyAccommodation(#hotelId, authentication))")
    public ResponseEntity<AccommodationResponse> update(
            @PathVariable UUID hotelId,
            @Valid @RequestBody AccommodationRequest request) {
        return ResponseEntity.ok(accommodationService.update(hotelId, request));
    }
}
