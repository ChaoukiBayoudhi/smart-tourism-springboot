# Enterprise Smart Tourism Platform

[[https://img.shields.io/badge/Java-25%20LTS%20%2F%20OpenJDK%2027-007396?logo=openjdk&logoColor=white]](https://openjdk.org/)
[[https://img.shields.io/badge/Spring%20Boot-4.1.2-6DB33F?logo=springboot&logoColor=white]](https://spring.io/projects/spring-boot)
[[https://img.shields.io/badge/Spring%20Security-7-6DB33F?logo=springsecurity&logoColor=white]](https://spring.io/projects/spring-security)
[[https://img.shields.io/badge/Spring%20AI-2.0.1-6DB33F?logo=spring&logoColor=white]](https://spring.io/projects/spring-ai)
[[https://img.shields.io/badge/PostgreSQL-17%20%2B%20pgvector-336791?logo=postgresql&logoColor=white]](https://www.postgresql.org/)
[[https://img.shields.io/badge/Keycloak-26%20OIDC%20%2F%20OAuth%202.1-4D4D4D?logo=keycloak&logoColor=white]](https://www.keycloak.org/)

An enterprise-grade, zero-trust **Smart Tourism Platform** built with **Spring Boot 4.1.2**, **Java 25 LTS**, **PostgreSQL 17**, **Keycloak 26**, and **Spring AI 2.0.1 (Ollama + PgVector)** for the *Secure Software Development* course at **SESAME University (2026-2027)**.

## Architectural Highlights

- **43 Domain Entities & 4 Enumerations** across **5 Bounded Contexts** mapped with Spring Data JPA, Lombok, and Jakarta Validation.
- **4 JPA Inheritance Hierarchies** (`JOINED` for `User`, `TourismPlace`, `BookableOffering`; `SINGLE_TABLE` for `TourismProvider`) and **3 Composite Aggregates** (`Trip` -> `Itinerary` -> `ItineraryItem`; `Booking` -> `BookingItem`).
- **74 Immutable Java 25 `record` DTOs** enforcing Jakarta Bean Validation and OWASP API3:2023 defenses (no password exposure, server-side pricing on bookings, no mass-assignment of `verified` or `status` flags).
- **Zero-Trust Centralized IAM (Keycloak 26)**: stateless OAuth2 Resource Server with strict `iss` and `aud` validation, custom `KeycloakJwtAuthenticationConverter`, `RoleHierarchy` isolating `TOURISM_AGENT` from human booking privileges, and `OwnershipGuardService` BOLA protection.
- **Multi-Profile Production Hardening**: `application.properties`, `application-dev.properties`, and `application-prod.properties` (TLS 1.3 `sslmode=verify-full`, `ddl-auto=validate`, HikariCP bounds, Actuator lockdown, and `.env.example`).
- **Agentic AI & MCP Readiness**: Spring AI 2.0.1 with local Ollama (`llama3.2`), PgVector integration, and governance entities (`AITravelAgent`, `AgentSession`, `MCPServer`, `MCPTool`, `ToolExecution`, `AccessPolicy`, `AuditLog`).

## Domain Model (5 Bounded Contexts)

| Bounded Context | Entities & Enumerations | Key Patterns |
|---|---|---|
| **1. Identity, RBAC & Governance** | `User`, `Tourist`, `Administrator`, `TourGuide`, `Role`, `Permission`, `UserRole`, `RolePermission`, `Consent`, `Notification`, `AuditLog`, `AccessPolicy` | `JOINED` inheritance on `User`; GDPR consent lifecycle; immutable audit trail. |
| **2. Agentic AI & MCP Infrastructure** | `AITravelAgent`, `AgentSession`, `MCPServer`, `MCPTool`, `ToolExecution`, `ExternalAPIIntegration` | Policy-evaluated MCP tool executions (`AccessPolicy`), isolated agent sessions. |
| **3. Trip Planning & Recommendations** | `TravelPreference`, `Trip`, `Itinerary`, `ItineraryItem`, `Recommendation`; enum `TripStatus` | Compositional cascades (`Trip` -> `Itinerary` -> `ItineraryItem`). |
| **4. Destinations, Places & Reviews** | `Destination`, `TourismPlace`, `Attraction`, `Accommodation`, `Restaurant`, `GeoLocation`, `Address`, `Media`, `Review` | `JOINED` inheritance on `TourismPlace`; `@Embeddable GeoLocation`; BOLA `managerSub`. |
| **5. Providers, Bookings & Offerings** | `TourismProvider`, `TransportOperator`, `TourOperator`, `Booking`, `BookingItem`, `Payment`, `BookableOffering`, `TourOffer`, `TransportOffer`, `DiningOffer`, `RoomOffer`; enums `BookingStatus`, `PaymentMethod`, `PaymentStatus` | `SINGLE_TABLE` on `TourismProvider`; `JOINED` on `BookableOffering`; server-calculated pricing. |

## Tech Stack

| Component | Version |
|---|---|
| **Java** | 25 LTS (verified on OpenJDK 27.0.1.1) |
| **Spring Boot** | 4.1.2 (WebMVC, Data JPA, Security, OAuth2 Resource Server, Actuator) |
| **Spring AI** | 2.0.1 (Ollama + PgVector) |
| **Database** | PostgreSQL 17 (`pgvector/pgvector:pg17`) |
| **IAM / IdP** | Keycloak 26.0.0 |
| **Build & Utilities** | Apache Maven 3.10+, Lombok 1.18.48 |

## Quick Start

1. Start PostgreSQL 17, Keycloak 26, and Ollama via `docker compose up -d` (or create `smart_tourism_db` and `smart_tourism_user` in local PostgreSQL 17).
2. Copy `.env.example` to `.env` (`chmod 600 .env`) and adjust credentials as needed. Never commit `.env` to Git.
3. Run tests and boot the API:
   - `mvn test`
   - `mvn spring-boot:run`
4. Verify endpoints:
   - `curl -i http://localhost:8081/actuator/health` -> HTTP 200 UP
   - `curl -i http://localhost:8081/users` -> HTTP 401 Unauthorized

## Author & Course

**Chaouki Bayoudhi** - *Secure Software Development & Enterprise Architecture*, **SESAME University (2026-2027)**.
