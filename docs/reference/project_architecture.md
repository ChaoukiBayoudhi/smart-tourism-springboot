# Project Architecture — Smart Tourism

**Verified:** 8 Dec 2026 from `smartTourism/src`

---

## 1. High-level architecture

```mermaid
flowchart TB
  subgraph Clients
    SPA[SPA / API Client]
    Agent[AI Agent Client]
  end

  subgraph IAM
    KC[Keycloak 26<br/>Realm smart-tourism]
  end

  subgraph App[Spring Boot 4.1.2 Resource Server :8081]
    SCF[SecurityFilterChain]
    JWT[JwtDecoder + KeycloakJwtAuthenticationConverter]
    WEB[web controllers]
    SVC[Services]
    REPO[Repositories]
    OWN[OwnershipGuardService]
  end

  subgraph Data
    PG[(PostgreSQL 17)]
  end

  subgraph AI
    OLL[Ollama llama3.2]
  end

  SPA -->|Auth Code+PKCE| KC
  Agent -->|Client Credentials| KC
  SPA -->|Bearer JWT| SCF
  Agent -->|Bearer JWT| SCF
  SCF --> JWT --> WEB --> SVC --> REPO --> PG
  WEB -.-> OWN
  SVC -.-> OLL
```

**Fact:** Clients, GraphQL, and MCP gateways shown in Lab PDF are **target architecture**. Current code realizes Resource Server security + domain persistence; REST business surface is mostly absent.

---

## 2. Package organization

| Package | Responsibility |
|---|---|
| `tn.sesame.smartTourism` | Boot entry |
| `...Entities` | JPA model |
| `...Repositories` | Data access |
| `...Services` | Business logic |
| `...dto` | API contracts (records) |
| `...web` | REST adapters |
| `...security` | Security configuration & helpers |

---

## 3. Component responsibilities

| Component | Responsibility | Status |
|---|---|---|
| Keycloak | Authenticate users/agents; issue JWTs | Infra via compose |
| `SecurityConfig` | HTTP authz rules, JWT validation, role hierarchy | Present |
| `KeycloakJwtAuthenticationConverter` | Claim → authority mapping | Present |
| `OwnershipGuardService` | Object-level authorization helpers | Present, unused by annotations |
| Controllers | Expose HTTP API | Scaffold only |
| Services | Orchestrate domain use cases | Scaffold only |
| Repositories | Persist aggregates | Present |
| Spring AI / Ollama | LLM inference | Configured; not core auth |

---

## 4. Class relationships (identity & security)

```mermaid
classDiagram
  User <|-- Tourist
  User <|-- Administrator
  User <|-- TourGuide
  User "1" --> "*" UserRole
  Role "1" --> "*" UserRole
  Role "1" --> "*" RolePermission
  Permission "1" --> "*" RolePermission
  Accommodation --> User : managerSub~String Keycloak sub~
  Tourist "1" --> "*" Trip
  Tourist "1" --> "*" Booking
  Tourist "1" --> "*" Review
  SecurityConfig --> KeycloakJwtAuthenticationConverter
  OwnershipGuardService --> AccommodationRepository
  OwnershipGuardService --> TripRepository
  OwnershipGuardService --> BookingRepository
  OwnershipGuardService --> ReviewRepository
```

---

## 5. Application execution flow (authenticated REST — intended)

1. Client obtains JWT from Keycloak.
2. Client calls API with `Authorization: Bearer ...`.
3. Resource Server validates signature (JWKS) and claims (`iss`, `aud`, `exp`).
4. Converter builds `GrantedAuthority` set.
5. URL authorization (`authorizeHttpRequests`) runs.
6. Controller method executes; optional `@PreAuthorize` / ownership SpEL.
7. Service persists via repository; DTO returned.

**Current deviation:** step 6 controllers for `/api/v1/**` are missing.

---

## 6. Database interactions

- Datasource: PostgreSQL via HikariCP (`SmartTourismHikariPool`).
- Dev profile: `ddl-auto=update`, SQL logging on.
- Prod profile: `ddl-auto=validate`, TLS `sslmode=verify-full`, secrets from env.
- Optional `.env` import: `spring.config.import=optional:file:.env[.properties]`.
- PgVector schema init disabled by default (`PGVECTOR_INIT_SCHEMA=false`).

---

## 7. REST API architecture (planned vs actual)

**Planned (SecurityConfig + Lab):** versioned `/api/v1` resource-oriented API with role-based matchers.

**Actual:** single empty `@RequestMapping("/users")` controller.

Recommended alignment (recommendation): implement controllers under `/api/v1` and keep `/users` either deprecated or remapped.

---

## 8. Security architecture

```mermaid
sequenceDiagram
  participant C as Client
  participant KC as Keycloak
  participant F as Security Filters
  participant D as JwtDecoder
  participant X as Converter
  participant Ctrl as Controller

  C->>KC: Authenticate (PKCE / client_credentials)
  KC-->>C: Access JWT (RS256)
  C->>F: API + Bearer JWT
  F->>D: Validate signature/claims
  D-->>F: Jwt
  F->>X: Convert to Authentication
  X-->>F: JwtAuthenticationToken
  F->>Ctrl: Authorized request
  Ctrl-->>C: Response
```

---

## 9. Bounded contexts (from README + entities)

1. Identity, RBAC & Governance  
2. Agentic AI & MCP Infrastructure  
3. Trip Planning & Recommendations  
4. Destinations, Places & Reviews  
5. Providers, Bookings & Offerings  

These are **logical** groupings; not separate deployable modules in the current Maven single-module project.
