# Implementation Report — Secured Smart Tourism REST API

**Date:** 8 Dec 2026  
**Git branch:** `smartTourism/feature/secured-rest-api`  
**Parent commit (approx):** `3c29965` domain + Keycloak security baseline

---

## 1. Architecture before

- Domain + DTOs rich; services/controllers empty.
- OAuth2 Resource Server configured; method security unused.
- No Problem Details; no CORS; `/users` scaffold only.

## 2. Architecture after

- Modular monolith with `/api/v1` controllers, services, mappers, exception package, CORS config.
- Keycloak Resource Server remains the **only** authentication mechanism.
- URL + method authorization + ownership guards wired.

## 3. Main improvements

1. Lab-aligned REST endpoints implemented.
2. Thin controllers + transactional services.
3. DTO mapping layer.
4. Centralized `ProblemDetail` errors.
5. BOLA protection on hotel updates and booking reads/cancels.
6. MockMvc security integration tests.

## 4. New classes

| Area | Classes |
|---|---|
| web | `DestinationController`, `AccommodationController`, `BookingController`, `AdminController`; rewritten `UserController` |
| Services | `DestinationService`, `AccommodationService`, `BookingService`; rewritten `UserService` |
| mapper | `DestinationMapper`, `AccommodationMapper`, `BookingMapper`, `UserMapper` |
| exception | `GlobalExceptionHandler`, `ResourceNotFoundException`, `BusinessRuleException`, `DuplicateResourceException` |
| config | `CorsConfig` |
| test | `ApiSecurityIntegrationTests` |

## 5. Modified classes

- `User` — added `keycloakSub`
- `OwnershipGuardService` — ownership via `keycloakSub` (+ id fallback)
- `SecurityConfig` — CORS, 401/403 handlers, refined matchers
- `DestinationRepository`, `BookingRepository`, `TouristRepository`, `UserRepository`
- `application.properties` — CORS property

## 6. Dependencies

- **None added.** Used existing Boot 4 starters (Security, OAuth2 RS, Validation, WebMVC, Data JPA).

## 7. Design patterns applied

Controller–Service–Repository, DTO, Mapper, DI (constructor), Builder (existing), Global Exception Handler, Guard for object authz.

## 8. Security architecture

Approach **B** (Keycloak OIDC Resource Server). Approach A not activated.

Workflow:

1. Client obtains JWT from Keycloak.
2. API validates JWKS + `iss` + `aud`.
3. Converter maps roles/scopes.
4. Filter chain + `@PreAuthorize` + `ownershipGuard`.

## 9. Limitations

- Docker/Keycloak daemon not running during this session → no live token E2E against real IdP.
- MockMvc `jwt()` post-processor bypasses cryptographic validation (decoder still unit-configured).
- Not all domain entities exposed via REST.
- Local `Role`/`Permission` tables not yet driving HTTP authorities.
- GraphQL/MCP HTTP not implemented.

## 10. Build & tests (executed)

```
ApiSecurityIntegrationTests: 8 passed
SecurityConfigurationTests: 2 passed
SmartTourismApplicationTests: 2 passed
Total: 12 passed, 0 failed
```
