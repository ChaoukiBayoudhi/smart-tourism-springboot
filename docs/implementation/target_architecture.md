# Target Architecture — Smart Tourism Secured REST API

**Date:** 8 Dec 2026  
**Branch:** `smartTourism` → `feature/secured-rest-api`  
**Constraint:** Lab 1 mandates Keycloak as Authorization Server; Spring Boot is an OAuth2 Resource Server.

---

## 1. Current architecture (before this implementation)

- Single Maven module, layered packages (`web` / `Services` / `Repositories` / `Entities` / `dto` / `security`).
- Rich JPA domain (43 entities) and 74 DTOs.
- OAuth2 Resource Server security present (`SecurityConfig`, JWT converter, ownership guard).
- Controllers/services largely empty; `/api/v1/**` security rules ahead of handlers.

```mermaid
flowchart LR
  Client --> Security[SecurityFilterChain JWT]
  Security --> Web[Empty controllers]
  Web --> Svc[Empty services]
  Svc --> Repo --> DB[(PostgreSQL)]
```

### Weaknesses

1. No business REST surface for Lab scenarios.
2. Method security enabled but unused.
3. No global exception handling / Problem Details.
4. Field injection in `UserController` / `UserService`.
5. Ownership guard unwired to HTTP.
6. Dual RBAC (Keycloak roles vs local Role/Permission tables) unresolved.
7. No CORS configuration for SPA clients.
8. Path inconsistency (`/users` vs `/api/v1/**`).

---

## 2. Proposed architecture

**Modular monolith** (not microservices): one deployable Spring Boot app with clear packages.

```mermaid
flowchart TB
  SPA[SPA / Agent] -->|Bearer JWT| KC[Keycloak 26]
  SPA -->|API calls| API[Spring Boot Resource Server]
  KC -->|JWKS| API
  subgraph API
    F[Security filters + JwtDecoder]
    C[Controllers /api/v1]
    S[Services @Transactional]
    M[Mappers]
    R[Repositories]
    E[Exception Advice]
    O[ownershipGuard]
  end
  R --> PG[(PostgreSQL 17)]
```

### Package structure (additive)

```
tn.sesame.smartTourism
├── config/          # CORS, app properties
├── exception/       # ProblemDetail handlers + domain exceptions
├── mapper/          # Entity ↔ DTO mapping
├── security/        # existing + entry/denied handlers
├── web/             # REST controllers under /api/v1
├── Services/        # business services (existing casing preserved)
├── Repositories/
├── Entities/
└── dto/
```

---

## 3. Architectural decisions

| Decision | Choice | Justification |
|---|---|---|
| Auth architecture | **Approach B — Keycloak OIDC Resource Server** | Lab forbids homemade token minting |
| Approach A (app JWT) | Documented only / not activated | Educational contrast; competing filters avoided |
| Deployment shape | Modular monolith | Matches course scope; avoids distributed complexity |
| API prefix | `/api/v1` | Aligns with existing `SecurityConfig` |
| DTOs | Existing Java records | Already designed; no entity exposure |
| Mapping | Small dedicated mapper classes | Avoid MapStruct dependency unless needed |
| Errors | RFC 9457 `ProblemDetail` | Native in Spring 6 / Boot 4 |
| Transactions | Service-layer `@Transactional` | Controllers stay thin |
| Object authz | `@PreAuthorize` + `ownershipGuard` | BOLA defense for hotels/bookings |
| Local Role tables | Keep for domain governance; **authorities from JWT** | Keycloak remains authority source for HTTP authz |
| Password hashing | Not used for login (Keycloak) | `User.password` remains optional profile artifact; never returned |

---

## 4. Design patterns selected

| Pattern | Where | Why |
|---|---|---|
| Controller–Service–Repository | All vertical slices | Clear SoC |
| DTO | Request/response records | Decouple API from JPA |
| Mapper | `mapper/*` | Centralize conversion |
| Dependency Injection | Constructor injection | Testability |
| Builder | Existing Lombok entities | Unchanged |
| Global Exception Handler | `@RestControllerAdvice` | Consistent errors |
| Guard / Strategy-like | `OwnershipGuardService` | Object-level checks |
| Configuration Properties | Existing `app.security.*` | Externalized issuer/audience |

**Not introduced:** microservices, CQRS, hexagonal ports/adapters everywhere, Specification API (no complex search yet).

---

## 5. Security architecture (target)

1. Keycloak issues RS256 access tokens (`aud=smart-tourism-api`).
2. `NimbusJwtDecoder` validates signature, `iss`, `aud`, `exp`.
3. `KeycloakJwtAuthenticationConverter` maps realm/client roles + scopes.
4. URL rules in `SecurityFilterChain` + method `@PreAuthorize`.
5. `RoleHierarchy` isolates `TOURISM_AGENT`.
6. BOLA via `@ownershipGuard.canModifyAccommodation` / `ownsBooking`.
7. CSRF disabled (Bearer API); CORS explicit; sessions STATELESS.
8. Actuator health/info public; admin API `ROLE_ADMIN` only.

---

## 6. Migration strategy

1. Add infrastructure (exceptions, CORS, security handlers) — no behavior change for missing controllers.
2. Implement Destinations → Accommodations/Hotels → Bookings → Users/me → Admin stub.
3. Wire method security + ownership.
4. Add MockMvc security tests (jwt post-processor).
5. Document; keep Keycloak Docker optional when daemon unavailable.
6. Produce Beamer course reflecting **implemented** code.

---

## 7. Out of scope for this increment

- Full GraphQL / MCP HTTP gateways (Lab chapters; entities only today).
- Flyway migrations (dev still uses `ddl-auto=update`).
- Homemade JWT issuer profile (explicitly not activated).
