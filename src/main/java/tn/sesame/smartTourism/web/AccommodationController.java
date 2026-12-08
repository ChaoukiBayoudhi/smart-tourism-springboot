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

/**
 * Hotel (accommodation) API under {@code /api/v1/hotels}.
 *
 * <p>Shows the two layers of authorization used in this project:
 * <ul>
 *   <li><b>Role checks</b> — who is allowed to call the endpoint at all.</li>
 *   <li><b>Ownership checks</b> — for updates, a hotel manager may change only
 *       hotels they manage (see {@code @ownershipGuard}).</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1/hotels")
@RequiredArgsConstructor
public class AccommodationController {

    private final AccommodationService accommodationService;

    /** Browse hotels — open to human roles and the AI tourism agent. */
    @GetMapping
    @PreAuthorize("hasAnyRole('TOURIST','HOTEL_MANAGER','ADMIN','TOURISM_OPERATOR','TOURISM_AGENT')")
    public ResponseEntity<List<AccommodationResponse>> list() {
        return ResponseEntity.ok(accommodationService.findAll());
    }

    /** Fetch one hotel by id — same read audience as the list endpoint. */
    @GetMapping("/{hotelId}")
    @PreAuthorize("hasAnyRole('TOURIST','HOTEL_MANAGER','ADMIN','TOURISM_OPERATOR','TOURISM_AGENT')")
    public ResponseEntity<AccommodationResponse> getById(@PathVariable UUID hotelId) {
        return ResponseEntity.ok(accommodationService.getById(hotelId));
    }

    /**
     * Create a hotel. Only managers and admins.
     * The JWT is passed so the service can store {@code managerSub = jwt.sub}.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('HOTEL_MANAGER','ADMIN')")
    public ResponseEntity<AccommodationResponse> create(
            @Valid @RequestBody AccommodationRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accommodationService.create(request, jwt));
    }

    /**
     * Update a hotel.
     *
     * <p>Admins may update any hotel. A hotel manager may update only if
     * {@code OwnershipGuardService.canModifyAccommodation} returns true for
     * this {@code hotelId} and the current authentication. That is the BOLA defense.
     */
    @PutMapping("/{hotelId}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('HOTEL_MANAGER') and @ownershipGuard.canModifyAccommodation(#hotelId, authentication))")
    public ResponseEntity<AccommodationResponse> update(
            @PathVariable UUID hotelId,
            @Valid @RequestBody AccommodationRequest request) {
        return ResponseEntity.ok(accommodationService.update(hotelId, request));
    }
}
