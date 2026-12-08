package tn.sesame.smartTourism.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.sesame.smartTourism.Entities.Tourist;
import tn.sesame.smartTourism.Entities.User;
import tn.sesame.smartTourism.Repositories.TouristRepository;
import tn.sesame.smartTourism.Repositories.UserRepository;
import tn.sesame.smartTourism.dto.UserResponse;
import tn.sesame.smartTourism.dto.UserUpdateRequest;
import tn.sesame.smartTourism.exception.ResourceNotFoundException;
import tn.sesame.smartTourism.mapper.UserMapper;

import java.util.List;
import java.util.UUID;

/**
 * Bridges Keycloak identities and local {@link User}/{@link Tourist} rows.
 *
 * <p>Keycloak remains the source of login credentials. This service keeps a
 * local profile so bookings, ownership, and preferences can use foreign keys.
 * The glue field is {@code keycloakSub} (= JWT {@code sub}).
 */
@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final TouristRepository touristRepository;
    private final UserMapper userMapper;

    /** Profile for {@code GET /api/v1/users/me}. */
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(Jwt jwt) {
        return userMapper.toResponse(resolveOrCreateTourist(jwt));
    }

    /**
     * Finds the tourist for this JWT, or creates one on first successful login.
     *
     * <p>Lookup order:
     * <ol>
     *   <li>by {@code keycloakSub} (preferred, stable),</li>
     *   <li>else by {@code preferred_username} (migration / lab convenience),</li>
     *   <li>else create a new Tourist row from JWT claims.</li>
     * </ol>
     */
    public Tourist resolveOrCreateTourist(Jwt jwt) {
        String sub = jwt.getSubject();
        return touristRepository.findByKeycloakSub(sub)
                .or(() -> {
                    String username = jwt.getClaimAsString("preferred_username");
                    if (username != null) {
                        return touristRepository.findByUsername(username);
                    }
                    return java.util.Optional.empty();
                })
                .orElseGet(() -> createTouristFromJwt(jwt));
    }

    /** First-time local profile from Keycloak claims (no password stored here). */
    private Tourist createTouristFromJwt(Jwt jwt) {
        String preferredUsername = jwt.getClaimAsString("preferred_username");
        String email = jwt.getClaimAsString("email");
        String givenName = jwt.getClaimAsString("given_name");
        String familyName = jwt.getClaimAsString("family_name");

        String username = preferredUsername != null ? preferredUsername : "user-" + jwt.getSubject().substring(0, 8);
        String safeEmail = email != null ? email : username + "@users.smart-tourism.local";

        Tourist tourist = Tourist.builder()
                .username(username)
                .email(safeEmail)
                .firstName(givenName != null ? givenName : "Tourist")
                .lastName(familyName != null ? familyName : "User")
                .active(true)
                .keycloakSub(jwt.getSubject())
                .preferredLanguage("en")
                .build();
        return touristRepository.save(tourist);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAll().stream().map(userMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getById(UUID id) {
        return userMapper.toResponse(requireUser(id));
    }

    /** Partial update of non-sensitive profile fields (admin path). */
    public UserResponse update(UUID id, UserUpdateRequest request) {
        User user = requireUser(id);
        if (request.firstName() != null) {
            user.setFirstName(request.firstName());
        }
        if (request.lastName() != null) {
            user.setLastName(request.lastName());
        }
        if (request.phone() != null) {
            user.setPhone(request.phone());
        }
        return userMapper.toResponse(user);
    }

    private User requireUser(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }
}
