# Project Analysis — Smart Tourism Spring Boot Application

**Project path:** `smartTourism/`  
**GroupId / ArtifactId:** `tn.sesame` / `smartTourism`  
**Version:** `0.0.1-SNAPSHOT`  
**Audit date:** 8 Dec 2026  
**Method:** Direct source inspection under `src/` (not README-only).  
**Original application code was not modified during this audit.**

---

## 1. Project identity

Enterprise educational Smart Tourism platform for SESAME University (Secure Software Development 2026–2027). The codebase combines:

- A rich JPA domain model (43 entities + 4 enums + embeddables).
- Immutable Java `record` DTOs with Jakarta Validation.
- Spring Security OAuth2 Resource Server integration targeting Keycloak 26.
- Spring AI 2.0.1 (Ollama + PgVector) readiness entities.
- Sparse application services/controllers (domain model ahead of REST surface).

---

## 2. Build & runtime environment (verified)

| Item | Value | Evidence |
|---|---|---|
| Build system | **Maven** | `pom.xml` (no Gradle files) |
| Spring Boot | **4.1.2** | parent in `pom.xml` |
| Java (project property) | **25** | `<java.version>25</java.version>` |
| Observed JDK | OpenJDK **27.0.1.1** | `java -version` on audit machine |
| Maven | **3.10.2** | `mvn -v` |
| Persistence | Spring Data JPA + PostgreSQL | starters + driver |
| Security | Spring Security + OAuth2 Resource Server | starters |
| AI | Spring AI 2.0.1 | BOM + Ollama/PgVector starters |
| Validation | Jakarta Validation | starter + annotations |
| Lombok | present | optional dependency + annotation processors |
| Web stack | `spring-boot-starter-webmvc` | Boot 4 naming |

---

## 3. Application entry point

`tn.sesame.smartTourism.SmartTourismApplication`

- Annotated with `@SpringBootApplication`.
- Standard `SpringApplication.run(...)`.
- No custom bootstrap logic.

---

## 4. Package organization

```
tn.sesame.smartTourism
├── SmartTourismApplication.java
├── Entities/          # JPA entities, enums, embeddables
├── Repositories/      # Spring Data JPA interfaces
├── Services/          # Business services (only UserService today)
├── dto/               # Request/response records
├── web/               # REST controllers (only UserController)
└── security/          # SecurityConfig, JWT converter, ownership guard
```

**Convention notes:**

- Package segments use mixed casing: `Entities`, `Repositories`, `Services` (capitalized), `dto`, `web`, `security` (lowercase).
- Prefer preserving existing casing when adding classes.

---

## 5. Domain model summary

### Inheritance hierarchies

1. **User (JOINED)** → `Tourist`, `Administrator`, `TourGuide`
2. **TourismPlace (JOINED)** → `Accommodation`, `Attraction`, `Restaurant`
3. **BookableOffering (JOINED)** → `RoomOffer`, `DiningOffer`, `TourOffer`, `TransportOffer`
4. **TourismProvider (SINGLE_TABLE)** → `TourOperator`, `TransportOperator`

### Aggregates

- `Trip` → `Itinerary` → `ItineraryItem`
- `Booking` → `BookingItem` (+ `Payment`)

### Identity / RBAC entities

- `User`, `Role`, `Permission`, `UserRole`, `RolePermission`
- `Consent`, `Notification`, `AuditLog`, `AccessPolicy`

### AI / MCP entities

- `AITravelAgent`, `AgentSession`, `MCPServer`, `MCPTool`, `ToolExecution`, `ExternalAPIIntegration`

### Enums

- `TripStatus`, `BookingStatus`, `PaymentMethod`, `PaymentStatus`

### Security-relevant fields

- `User.password` exists but comments state Keycloak-backed deployments delegate credentials; `@JsonIgnore` applied.
- `Accommodation.managerSub` stores Keycloak subject for BOLA checks.
- Trip/Booking/Review ownership correlates JWT `sub` with `Tourist.id`.

---

## 6. Important classes (selected deep dive)

### `User`

- Responsibility: root identity entity for humans in the local domain DB.
- Why: profile/RBAC/consent relationships live in PostgreSQL even when credentials live in Keycloak.
- Relations: consents, notifications, userRoles, auditLogs; subclasses add tourist/guide/admin fields.
- Workflow: intended to be loaded by repositories/services after JWT authentication maps `sub`/username.

### `Role` / `Permission` / `UserRole` / `RolePermission`

- Local RBAC model (resource+action permissions).
- **Not yet wired** into Spring Security authority loading (authorities currently come from Keycloak JWT claims).

### `SecurityConfig`

- Responsibility: HTTP security, JWT decoder, role hierarchy, method security enablement.
- Protects planned `/api/v1/**` routes; permits actuator health/info.
- Integrates `KeycloakJwtAuthenticationConverter`.

### `KeycloakJwtAuthenticationConverter`

- Converts JWT → `JwtAuthenticationToken` with SCOPE_*, ROLE_*, ROLE_CLIENT_* authorities.

### `OwnershipGuardService` (`ownershipGuard`)

- BOLA helpers for accommodation/trip/booking/review.
- Covered by unit test; **not referenced by `@PreAuthorize` yet**.

### `UserController` / `UserService`

- Scaffold only: mapping `/users`, no handler methods; service empty.
- Injected via field `@Autowired` (project otherwise often uses Lombok constructors elsewhere).

---

## 7. Request lifecycle (current reality)

```
HTTP Request
  → Spring Security Filter Chain (OAuth2 Resource Server)
      → JwtDecoder (JWKS, iss, aud, exp)
      → KeycloakJwtAuthenticationConverter
      → authorizeHttpRequests matchers
  → DispatcherServlet
      → Controllers (only empty UserController today)
      → Services (only empty UserService)
      → Repositories → PostgreSQL
  → HTTP Response
```

**Gap:** Security rules reference controllers that do not exist yet. Most authenticated requests that do not hit actuator will 401 without token, or 404/empty if a matching controller is later added without methods.

---

## 8. Implementation status matrix

| Area | Status |
|---|---|
| Domain entities | Largely implemented |
| DTOs | Largely implemented (74 records) |
| Repositories | Present; mostly empty interfaces; `UserRepository` has custom finders |
| Services | **Minimal** (`UserService` empty) |
| Controllers | **Minimal** (`UserController` empty) |
| Security Resource Server | Implemented |
| Method-level `@PreAuthorize` | Enabled but unused |
| Exception handling | Missing |
| GraphQL | Missing |
| MCP HTTP gateway | Missing (entities only) |
| Local JWT login API | Missing (and Lab-forbidden if used to mint tokens) |
| Tests | Context/persistence + 2 security tests |

---

## 9. Inconsistencies & weaknesses

1. **Path mismatch:** `SecurityConfig` uses `/api/v1/**`; sole controller is `/users`.
2. **Dead security rules:** matchers for destinations/hotels/bookings/admin have no controllers.
3. **Ownership guard unused** by annotations.
4. **Dual RBAC models:** local `Role`/`Permission` tables vs Keycloak realm roles — integration strategy undocumented in code.
5. **Register/Login DTOs** without endpoints — ambiguous vs Keycloak-only auth mandate.
6. **Password field on User** can mislead students into storing credentials locally.
7. **No `@ControllerAdvice`** — risk of stack traces / inconsistent error bodies (prod profile mitigates some disclosure).
8. **Field injection** in `UserController`/`UserService` vs constructor injection elsewhere.
9. **PDF package names** differ from project.
10. **Keycloak realm export** not present; compose uses `start-dev` and bootstrap admin password in compose file (lab risk).

---

## 10. Potential improvements (recommendations, not facts about current code)

1. Implement `/api/v1` controllers matching security matchers.
2. Apply `@PreAuthorize` + `@ownershipGuard.*` consistently.
3. Decide explicitly: local Role/Permission as **authorization mirror/cache** vs source of truth (Keycloak remains source for Lab).
4. Remove or clearly document Login/Register DTOs as **profile provisioning** helpers, not token issuers.
5. Add security MockMvc tests for 401/403 paths.
6. Add global security exception handling.
7. Externalize Keycloak admin bootstrap secrets; add realm-import JSON.
8. Align actuator exposure with prod hardening guide.

---

## 11. Tests

| Class | Role |
|---|---|
| `SmartTourismApplicationTests` | Context load + transactional persistence of major aggregates |
| `SecurityConfigurationTests` | Role hierarchy isolation; accommodation BOLA guard |

---

## Cross-references

- Architecture diagrams: `project_architecture.md`
- API inventory: `project_api_reference.md`
- Dependencies: `project_dependencies.md`
- Security posture: `project_security_audit.md`
