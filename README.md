# Enterprise Smart Tourism Platform

[![Java](https://img.shields.io/badge/Java-25%20LTS-007396?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.2-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-7-6DB33F?logo=springsecurity&logoColor=white)](https://spring.io/projects/spring-security)
[![Spring AI](https://img.shields.io/badge/Spring%20AI-2.0.1-6DB33F?logo=spring&logoColor=white)](https://spring.io/projects/spring-ai)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17%20%2B%20pgvector-336791?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Keycloak](https://img.shields.io/badge/Keycloak-26%20OIDC%20%2F%20OAuth%202-4D4D4D?logo=keycloak&logoColor=white)](https://www.keycloak.org/)

An enterprise-grade, zero-trust **Smart Tourism Platform** built with **Spring Boot 4.1.2**, **Java 25 LTS**, **PostgreSQL 17**, **Keycloak 26**, and **Spring AI 2.0.1 (Ollama + PgVector)** for the *Secure Software Development* course at **SESAME University (2026–2027)**.

Branch `feature/secured-rest-api` hardens the API as a **stateless OAuth2 Resource Server** (Lab 1 Approach B). The application **never mints JWTs** — Keycloak is the only Authorization Server.

## Secured REST API (current)

| Concern | Implementation |
|---|---|
| AuthN | Bearer JWT validated via JWKS (`iss` + `aud`) |
| AuthZ | HTTP `SecurityFilterChain` + `@PreAuthorize` method security |
| Roles | `ADMIN` > `HOTEL_MANAGER` / `TOURISM_OPERATOR` > `TOURIST`; `TOURISM_AGENT` isolated |
| BOLA | `OwnershipGuardService` (SpEL) on accommodations / bookings |
| Sessions | `STATELESS`; CSRF disabled for the API |
| CORS | `CorsConfig` + `app.security.cors.allowed-origins` |
| Errors | `GlobalExceptionHandler` → RFC 9457 `ProblemDetail` |
| API base | `/api/v1` (destinations, hotels, bookings, users, admin) |

### Main endpoints

| Method | Path | Access (summary) |
|---|---|---|
| `GET` | `/api/v1/destinations` | Authenticated |
| `POST`/`PUT`/`DELETE` | `/api/v1/destinations/**` | Admin / operator (method security) |
| `GET` | `/api/v1/hotels` | Authenticated |
| `POST`/`PUT`/`DELETE` | `/api/v1/hotels/**` | Manager/admin + ownership where required |
| `GET`/`POST` | `/api/v1/bookings/**` | Owner or elevated roles |
| `GET`/`PATCH` | `/api/v1/users/me` | Authenticated caller |
| `GET` | `/api/v1/admin/**` | `ADMIN` |

### Security tests

```bash
mvn test
```

Expected: `ApiSecurityIntegrationTests` + `SecurityConfigurationTests` green (JWT MockMvc / filter-chain checks).

## Architectural Highlights

- **43 Domain Entities & 4 Enumerations** across **5 Bounded Contexts** mapped with Spring Data JPA, Lombok, and Jakarta Validation.
- **4 JPA Inheritance Hierarchies** (`JOINED` for `User`, `TourismPlace`, `BookableOffering`; `SINGLE_TABLE` for `TourismProvider`) and **3 Composite Aggregates** (`Trip` → `Itinerary` → `ItineraryItem`; `Booking` → `BookingItem`).
- **74 Immutable Java 25 `record` DTOs** enforcing Jakarta Bean Validation and OWASP API3:2023 defenses (no password exposure, server-side pricing on bookings, no mass-assignment of `verified` or `status` flags).
- **Zero-Trust Centralized IAM (Keycloak 26)**: custom `KeycloakJwtAuthenticationConverter`, role hierarchy, and `OwnershipGuardService` BOLA protection; `User.keycloakSub` links app users to IdP subjects.
- **Multi-Profile Production Hardening**: `application.properties` (+ env via `.env.example`), Actuator lockdown patterns, secrets kept out of Git.
- **Agentic AI & MCP Readiness**: Spring AI 2.0.1 with local Ollama (`llama3.2`), PgVector, and governance entities (`AITravelAgent`, `AgentSession`, `MCPServer`, `MCPTool`, …).

## Domain Model (5 Bounded Contexts)

| Bounded Context | Entities & Enumerations | Key Patterns |
|---|---|---|
| **1. Identity, RBAC & Governance** | `User`, `Tourist`, `Administrator`, `TourGuide`, `Role`, `Permission`, `UserRole`, `RolePermission`, `Consent`, `Notification`, `AuditLog`, `AccessPolicy` | `JOINED` inheritance on `User`; GDPR consent lifecycle; immutable audit trail. |
| **2. Agentic AI & MCP Infrastructure** | `AITravelAgent`, `AgentSession`, `MCPServer`, `MCPTool`, `ToolExecution`, `ExternalAPIIntegration` | Policy-evaluated MCP tool executions (`AccessPolicy`), isolated agent sessions. |
| **3. Trip Planning & Recommendations** | `TravelPreference`, `Trip`, `Itinerary`, `ItineraryItem`, `Recommendation`; enum `TripStatus` | Compositional cascades (`Trip` → `Itinerary` → `ItineraryItem`). |
| **4. Destinations, Places & Reviews** | `Destination`, `TourismPlace`, `Attraction`, `Accommodation`, `Restaurant`, `GeoLocation`, `Address`, `Media`, `Review` | `JOINED` inheritance on `TourismPlace`; `@Embeddable GeoLocation`; BOLA `managerSub`. |
| **5. Providers, Bookings & Offerings** | `TourismProvider`, `TransportOperator`, `TourOperator`, `Booking`, `BookingItem`, `Payment`, `BookableOffering`, `TourOffer`, `TransportOffer`, `DiningOffer`, `RoomOffer`; enums `BookingStatus`, `PaymentMethod`, `PaymentStatus` | `SINGLE_TABLE` on `TourismProvider`; `JOINED` on `BookableOffering`; server-calculated pricing. |

## Tech Stack

| Component | Version |
|---|---|
| **Java** | 25 LTS |
| **Spring Boot** | 4.1.2 (WebMVC, Data JPA, Security, OAuth2 Resource Server, Actuator) |
| **Spring AI** | 2.0.1 (Ollama + PgVector) |
| **Database** | PostgreSQL 17 (`pgvector/pgvector:pg17`) |
| **IAM / IdP** | Keycloak 26 |
| **Build** | Apache Maven 3.10+, Lombok |

## Quick Start (automated infra)

Database creation, Keycloak realm/clients/roles/users, and Flyway schema migrations are included in the project.

```bash
cp .env.example .env && chmod 600 .env   # once; never commit .env
make bootstrap                           # Postgres + Keycloak (+ realm import)
make app                                 # Flyway V1/V2 then Spring Boot on :8081
# optional: make bootstrap-ai            # also starts Ollama
# optional: make reset-infra             # wipe volumes and re-import (lab reset)
```

What bootstrap automates:

| Piece | Mechanism |
|---|---|
| Create `smart_tourism_db` + `keycloak_db` + `vector` | `init-databases.sql` on first Postgres volume |
| App tables + lab `roles` seed | Flyway `V1__baseline_schema.sql` + `V2__seed_lab_roles.sql` |
| Realm `smart-tourism`, clients, roles, demo users | `keycloak/import/smart-tourism-realm.json` via `--import-realm` |

Lab users (password grant, client `smart-tourism-spa`):

| Username | Password | Realm role |
|---|---|---|
| `admin` | `Admin123!` | `ADMIN` |
| `tourist` | `Tourist123!` | `TOURIST` |
| `hotel-manager` | `Manager123!` | `HOTEL_MANAGER` |
| `tourism-operator` | `Operator123!` | `TOURISM_OPERATOR` |
| `tourism-agent` | `Agent123!` | `TOURISM_AGENT` |

```bash
TOKEN=$(make token LAB_USER=tourist LAB_PASS=Tourist123!)
curl -i -H "Authorization: Bearer $TOKEN" http://localhost:8081/api/v1/destinations
curl -i http://localhost:8081/actuator/health          # 200 UP
curl -i http://localhost:8081/api/v1/destinations      # 401 without Bearer
./mvnw test
```

**Note:** Keycloak imports the realm only when it does not already exist. Use `make reset-infra` for a clean lab volume. Schema changes after V1 must be new Flyway files (`V3__...sql`); Hibernate `ddl-auto` is `validate` in both profiles.

**Ports (conflict-safe defaults):** Compose publishes Postgres on **5433** and Keycloak on **8180** so they do not fight a local Homebrew Postgres (5432) or nginx (8080). Override with `DB_PORT` / `KEYCLOAK_HOST_PORT` in `.env`.

## Teaching materials (`docs/`)

| Path | Description |
|---|---|
| `docs/context.md` | Shared project / lab context |
| `docs/reference/` | Lab 1 analysis + live codebase audit |
| `docs/implementation/` | Target architecture, decisions, test reports |
| `docs/security_course/` | Beamer course + student lab (see `VALIDATION_REPORT.md`) |
| `docs/security_course/output/` | `Spring_Boot_Security_Course.pdf`, `Spring_Boot_Security_Student_Lab.pdf` |
| `docs/security_tutorial/` | A4 complete teaching guide (12 chapters) |
| `docs/security_tutorial/output/Spring_Boot_Security_Complete_Guide.pdf` | Compiled tutorial (98 pp) |
| `docs/security_tutorial/VALIDATION_REPORT.md` | Tutorial compile + visual QC |

Compile the tutorial book (this host uses **bibtex**, not biber):

```bash
cd docs/security_tutorial
latexmk -pdf -bibtex -interaction=nonstopmode main.tex
cp -f main.pdf output/Spring_Boot_Security_Complete_Guide.pdf
```

**Lab policy:** Keycloak issues tokens; Spring Boot validates them as a Resource Server. Homemade JWT minting is forbidden for Lab 1.

## Author & Course

**Chaouki Bayoudhi** — *Secure Software Development & Enterprise Architecture*, **SESAME University (2026–2027)**.
