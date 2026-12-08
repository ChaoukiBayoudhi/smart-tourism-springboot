package tn.sesame.smartTourism.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import tn.sesame.smartTourism.Services.UserService;
import tn.sesame.smartTourism.dto.UserResponse;
import tn.sesame.smartTourism.dto.UserUpdateRequest;

import java.util.List;
import java.util.UUID;

/**
 * User profile API under {@code /api/v1/users}.
 *
 * <p>{@code GET /me} is the safe “who am I?” endpoint: it uses the JWT subject
 * to load the matching local {@code User} (via {@code keycloakSub}), so a caller
 * cannot ask for someone else's profile by inventing a path id.
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * Returns the profile of the authenticated caller.
     * {@code @AuthenticationPrincipal Jwt} injects the already-validated token.
     */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserResponse> me(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(userService.getCurrentUser(jwt));
    }

    /** List all users — admin directory view. */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> listAll() {
        return ResponseEntity.ok(userService.findAll());
    }

    /** Load any user by internal id — admin only. */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getById(id));
    }

    /** Update profile fields allowed by {@link UserUpdateRequest} — admin only. */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody UserUpdateRequest request) {
        return ResponseEntity.ok(userService.update(id, request));
    }
}
