package tn.sesame.smartTourism.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import tn.sesame.smartTourism.Services.BookingService;
import tn.sesame.smartTourism.dto.BookingRequest;
import tn.sesame.smartTourism.dto.BookingResponse;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    @PreAuthorize("hasRole('TOURIST')")
    public ResponseEntity<BookingResponse> create(
            @Valid @RequestBody BookingRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.create(request, jwt));
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('TOURIST')")
    public ResponseEntity<List<BookingResponse>> mine(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(bookingService.findMine(jwt));
    }

    @GetMapping("/{bookingId}")
    @PreAuthorize("hasRole('ADMIN') or @ownershipGuard.ownsBooking(#bookingId, authentication)")
    public ResponseEntity<BookingResponse> getById(@PathVariable UUID bookingId) {
        return ResponseEntity.ok(bookingService.getById(bookingId));
    }

    @PostMapping("/{bookingId}/cancel")
    @PreAuthorize("hasRole('ADMIN') or @ownershipGuard.ownsBooking(#bookingId, authentication)")
    public ResponseEntity<BookingResponse> cancel(@PathVariable UUID bookingId) {
        return ResponseEntity.ok(bookingService.cancel(bookingId));
    }
}
