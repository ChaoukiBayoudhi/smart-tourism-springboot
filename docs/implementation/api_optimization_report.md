# API Optimization Report

**Branch:** `feature/secured-rest-api`  
**Date:** 8 Dec 2026

---

## Summary

The Smart Tourism API moved from an empty controller scaffold to a secured `/api/v1` surface covering Lab scenarios: destinations, hotels, bookings, users, and admin operator approval.

---

## Controllers

| Before | After |
|---|---|
| Empty `UserController` at `/users` | Versioned controllers under `/api/v1` |
| No DTO validation at boundary | `@Valid` on request bodies |
| Field `@Autowired` | Constructor injection (`@RequiredArgsConstructor`) |
| Entities potentially exposable | Record DTOs only |

**New controllers:** `DestinationController`, `AccommodationController`, `BookingController`, `UserController`, `AdminController`.

---

## Services

- Business logic moved into `DestinationService`, `AccommodationService`, `BookingService`, `UserService`.
- `@Transactional` / `readOnly` applied appropriately.
- Server-side booking pricing (unit price from `BookableOffering.basePrice`).
- Lazy tourist provisioning from JWT (`keycloakSub`).

---

## Repositories

- Added query methods: destination active/country/region filters; `Booking.findByTouristId`; tourist/user `findByKeycloakSub`.

---

## Validation & errors

- Jakarta Validation retained on DTOs; enforced via `@Valid`.
- `GlobalExceptionHandler` returns RFC 9457 `ProblemDetail` (no stack traces to clients).

---

## Security-related API quality

- Method-level `@PreAuthorize` + `ownershipGuard` for BOLA.
- Consistent 401/403 via security entry/denied handlers.
- CORS externalized (`app.security.cors.allowed-origins`).

---

## Intentionally not done

- Full CRUD for all 43 entities (out of scope for this security vertical).
- GraphQL / MCP gateways.
- OpenAPI starter (avoided extra dependency; can add later).
