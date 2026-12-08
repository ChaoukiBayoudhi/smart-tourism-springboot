# Instructor Solutions — Security Course Exercises

**Audience:** instructors only (do not distribute to students with the slides).  
**Project:** Smart Tourism / Lab Approach B (Keycloak Resource Server).

---

## Chapter 1 — Introduction

1. **Comprehension:** Spring Boot validates Keycloak-issued JWTs; it does not mint access tokens.
2. **Code reading:** `User.keycloakSub` (JWT `sub`).
3. **Practical:** Alice may search destinations and manage her bookings; she must not approve operators or update arbitrary hotels.
4. **Challenge:** Agent has explicit read roles on catalogue endpoints but is excluded from booking create and from the human role hierarchy.

## Chapter 2 — Architecture

1. **Comprehension:** `BearerTokenAuthenticationFilter`.
2. **Code reading:** STATELESS clears per-request ThreadLocal context so identity does not leak across requests/threads.
3. **Practical:** AuthN = valid manager JWT; AuthZ = URL allows PUT + ownership SpEL true.
4. **Challenge:** `CorsFilter` (before Bearer authentication).

## Chapter 2b — Classic Auth Contrast

1. **Comprehension:** Keycloak.
2. **Code reading:** Credentials live in Keycloak; Resource Server only verifies JWTs.
3. **Practical:** Bypasses centralized IAM, key rotation, MFA/revocation, Lab policy, audit trail.
4. **Challenge:** Reject as Lab Approach B violation; require Keycloak-issued tokens verified via JWKS.

## Chapter 3 — JWT & OAuth2

1. **Comprehension:** Resource Owner (user), Authorization Server (Keycloak), Resource Server (API), Client (frontend).
2. **Code reading:** `realm_access.roles`.
3. **Practical:** `http://localhost:8080/realms/smart-tourism/protocol/openid-connect/certs`
4. **Challenge:** Accepts unsigned/tampered tokens as “valid”.

## Chapter 4 — Keycloak Integration

1. **Comprehension:** `hasRole` looks for `ROLE_*` authorities.
2. **Code reading:** Falls back to `jwt.getSubject()`.
3. **Practical:** Bearer → filter → decoder (JWKS) → converter → SecurityContext → controller.
4. **Challenge:** `ROLE_CLIENT_<name>` from `resource_access.smart-tourism-api.roles`.

## Chapter 5 — SecurityConfig

1. **Comprehension:** Stateless Bearer API; no cookie session CSRF vector.
2. **Code reading:** No `HttpSession` / `JSESSIONID`; identity only in JWT.
3. **Practical:** `.requestMatchers("/api/v1/version").permitAll()` before `anyRequest().authenticated()`.
4. **Challenge:** Prevents AI agents / other roles from creating bookings at URL layer.

## Chapter 6 — Method Security

1. **Comprehension:** URL = coarse path/method; method = fine-grained SpEL/ownership.
2. **Code reading:** Admins are platform operators; ownership bypass is intentional.
3. **Practical:** `@PreAuthorize("hasRole('ADMIN')")` on delete.
4. **Challenge:** `@PreAuthorize("hasRole('ADMIN') or @ownershipGuard.ownsBooking(#bookingId, authentication)")`.

## Chapter 7 — Ownership / BOLA

1. **Comprehension:** Authorization fails to check object ownership (IDOR).
2. **Code reading:** `Accommodation.managerSub`.
3. **Practical:** AuthN succeeds; ownership returns false → 403.
4. **Challenge:** Use `ownsReview` comparing JWT `sub` to review author’s `keycloakSub`.

## Chapter 8 — CORS & CSRF

1. **Comprehension:** Pure REST + Bearer + STATELESS (no session cookies).
2. **Code reading:** `Authorization`.
3. **Practical:** Add origin to `app.security.cors.allowed-origins`.
4. **Challenge:** Browsers disallow credentialed wildcard origins; also overly broad trust.

## Chapter 9 — Exceptions

1. **Comprehension:** RFC 9457.
2. **Code reading:** Avoid leaking internals/stack traces to clients.
3. **Practical:** `@ExceptionHandler` → `ProblemDetail` with 422.
4. **Challenge:** Filter `accessDeniedHandler` may write response before advice runs.

## Chapter 10 — Role Hierarchy

1. **Comprehension:** No — agent isolated from human ladder.
2. **Code reading:** `MethodSecurityExpressionHandler` / `methodSecurityExpressionHandler` bean.
3. **Practical:** `HOTEL_MANAGER`, `TOURIST` (plus itself).
4. **Challenge:** Read-only catalogue / recommendation scopes without booking create.

## Chapter 11 — Testing

1. **Comprehension:** Real Keycloak round-trip; injects test Authentication.
2. **Code reading:** `hotelUpdateByOtherManager_returnsForbidden` (and/or ownership unit test).
3. **Practical:** MockMvc GET without `jwt()` → expect 401.
4. **Challenge:** Perform PUT as ADMIN JWT without matching `managerSub` → 200.
