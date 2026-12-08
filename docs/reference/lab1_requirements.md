# Lab 1 Requirements Reference

**Source:** `Lab1_SpringBoot_SmartTourism.pdf` (19 pages)  
**Mapped against:** `smartTourism/` Spring Boot project (verified 8 Dec 2026)

Status legend:

| Status | Meaning |
|---|---|
| IMPLEMENTED | Present and coherent in current project |
| PARTIAL | Present but incomplete, unused, or drifted from PDF |
| DIFFERENT | Implemented with different names/paths/structure |
| NOT_IMPLEMENTED | Specified in PDF / needed for exercises, missing in code |
| UNVERIFIABLE | Cannot confirm without runtime Keycloak/UI |

---

## IAM & Architecture

| ID | Description | Category | Related component | Expected behavior | PDF page | Status |
|---|---|---|---|---|---|---|
| REQ-IAM-01 | Centralize IAM in Keycloak; forbid homemade OAuth/token minting | Architecture | Keycloak + SecurityConfig | No local Authorization Server; no app-signed access tokens for Lab | 1–2 | PARTIAL (policy followed in SecurityConfig; Register/Login DTOs exist unused) |
| REQ-IAM-02 | Spring Boot acts only as OAuth2 Resource Server | Architecture | `spring-boot-starter-security-oauth2-resource-server` | Validate Bearer JWTs via JWKS | 2 | IMPLEMENTED |
| REQ-IAM-03 | Separate Keycloak vs Spring responsibilities | Architecture | Table 1 | Credentials/token issuance in Keycloak; authz in Spring | 2–3 | IMPLEMENTED (design) |
| REQ-IAM-04 | Realm `smart-tourism` | IAM config | Keycloak | Isolated tenant for app identities | 3–5 | UNVERIFIABLE (compose present; realm import not in repo) |
| REQ-IAM-05 | Clients: frontend, API, agent service | IAM config | Keycloak clients | Public SPA + confidential API/agent | 5 | UNVERIFIABLE |

## Infrastructure

| ID | Description | Category | Related component | Expected behavior | PDF page | Status |
|---|---|---|---|---|---|---|
| REQ-INF-01 | Docker Compose: Postgres pgvector:pg17 | Infra | `docker-compose.yml` | DB for app (+ Keycloak DB) | 4 | IMPLEMENTED |
| REQ-INF-02 | Keycloak 26 container | Infra | `keycloak` service | IdP on port 8080 | 4–5 | IMPLEMENTED (`quay.io/keycloak/keycloak:26.0.0`) |
| REQ-INF-03 | Ollama for local LLM | Infra | `ollama` service | Inference only | 4–5 | IMPLEMENTED |
| REQ-INF-04 | App listens on 8081 | Infra | `server.port` | Avoid clash with Keycloak 8080 | 7,11 | IMPLEMENTED |

## Spring Security Configuration

| ID | Description | Category | Related component | Expected behavior | PDF page | Status |
|---|---|---|---|---|---|---|
| REQ-SEC-01 | Maven OAuth2 Resource Server dependency | Dependencies | `pom.xml` | Starter present | 5–6 | IMPLEMENTED |
| REQ-SEC-02 | JWKS URI + issuer + audience config | Config | `application.properties` | Externalized via env | 6–7 | IMPLEMENTED (properties, not yml) |
| REQ-SEC-03 | `KeycloakJwtAuthenticationConverter` | Security | `security/KeycloakJwtAuthenticationConverter.java` | Map scopes + realm + client roles | 7–8 | IMPLEMENTED (package DIFFERENT) |
| REQ-SEC-04 | Stateless SecurityFilterChain + CSRF off | Security | `SecurityConfig` | STATELESS; CSRF disabled for API | 8–9 | IMPLEMENTED |
| REQ-SEC-05 | JwtDecoder with iss + aud validators | Security | `SecurityConfig.jwtDecoder` | Reject wrong issuer/audience | 9–10 | IMPLEMENTED |
| REQ-SEC-06 | Method security enabled | Security | `@EnableMethodSecurity` | Allow `@PreAuthorize` | 8–9 | IMPLEMENTED |
| REQ-SEC-07 | Role hierarchy isolating AI agent | Security | `RoleHierarchy` bean | ADMIN implies human roles; not TOURISM_AGENT | project/tests | IMPLEMENTED (project extension beyond PDF listing) |
| REQ-SEC-08 | Public actuator health | Security | permitAll matchers | `/actuator/health` open | 9 | IMPLEMENTED (+ `/actuator/info` in project) |

## Authorization & Endpoints

| ID | Description | Category | Related component | Expected behavior | PDF page | Status |
|---|---|---|---|---|---|---|
| REQ-API-01 | `GET /api/v1/destinations` role-gated | REST | TourismRestController (PDF) | 200 for tourist/agent; auth required | 10–11 | NOT_IMPLEMENTED (matcher PARTIAL in SecurityConfig) |
| REQ-API-02 | `PUT /api/v1/hotels/{id}` manager + ownership | REST | ownership + controller | BOLA 403 for other hotels | 10,12 | NOT_IMPLEMENTED (guard exists PARTIAL) |
| REQ-API-03 | `POST /api/v1/bookings` tourist only | REST | bookings API | Agent denied 403 | 11–12 | NOT_IMPLEMENTED (matcher PARTIAL) |
| REQ-API-04 | Admin operator approve endpoint | REST | `/api/v1/admin/**` | ADMIN only | 12 | NOT_IMPLEMENTED (matcher PARTIAL) |
| REQ-API-05 | Ownership SpEL bean | Security | Ownership service | `canModifyHotel` / equivalent | 10 | DIFFERENT (`OwnershipGuardService` / `ownershipGuard`) |
| REQ-API-06 | Wire `@PreAuthorize` on controllers | Security | Controllers | Method-level authz | 10–13 | NOT_IMPLEMENTED |

## OAuth Exercises

| ID | Description | Category | Related component | Expected behavior | PDF page | Status |
|---|---|---|---|---|---|---|
| REQ-EX-01 | Auth Code + PKCE with frontend client | Exercise | Keycloak + SPA | Obtain access token | 10–11 | UNVERIFIABLE (no SPA in repo) |
| REQ-EX-02 | Client Credentials for agent | Exercise | `tourism-agent-service` | Token with TOURISM_AGENT | 11–12 | UNVERIFIABLE |
| REQ-EX-03 | Six JWT failure-mode tests | Exercise/Test | Resource Server | 401/403 as specified | 12 | PARTIAL (unit tests for hierarchy/BOLA only) |
| REQ-EX-04 | RBAC tourist→admin denied | Exercise | Admin API | 403 | 12 | NOT_IMPLEMENTED |
| REQ-EX-05 | BOLA cross-hotel update denied | Exercise | Hotels API | 403 | 12 | PARTIAL (service unit test only) |
| REQ-EX-06 | Understand JWT revocation limits | Exercise | Docs/Keycloak logout | Documented awareness | 12 | PARTIAL (documented in lab PDF; not coded) |

## GraphQL / MCP / AI

| ID | Description | Category | Related component | Expected behavior | PDF page | Status |
|---|---|---|---|---|---|---|
| REQ-GQL-01 | Secure GraphQL resolvers | GraphQL | TourismGraphqlController | Role + object + field authz | 11–12 | NOT_IMPLEMENTED |
| REQ-MCP-01 | MCP gateway with Bearer OAuth 2.1 | MCP | `/mcp/**` | Per-tool RBAC | 12–14 | NOT_IMPLEMENTED (entities exist) |
| REQ-MCP-02 | HITL for sensitive tools | MCP | headers/approval gate | Missing approval → 403 | 13–14,16 | NOT_IMPLEMENTED |
| REQ-AI-01 | Agent identity least privilege | AI | `TOURISM_AGENT` | No booking privilege inheritance | 14 | PARTIAL (hierarchy isolates agent) |
| REQ-AI-02 | Ollama never trusted for auth | AI | architecture | Inference only | 2,14 | IMPLEMENTED (design) |

## Testing & Hardening

| ID | Description | Category | Related component | Expected behavior | PDF page | Status |
|---|---|---|---|---|---|---|
| REQ-TEST-01 | 14 mandatory security scenarios | Testing | MockMvc suite | Cover authn/authz/GraphQL/MCP | 14–16 | PARTIAL (2 focused tests in `SecurityConfigurationTests`) |
| REQ-HARD-01 | 17 production hardening controls | Ops | Keycloak + app prod profile | TLS, secrets, MFA, HA, etc. | 16–17 | PARTIAL (`application-prod.properties` covers some app-side controls) |

## Comparative / Documentation

| ID | Description | Category | Related component | Expected behavior | PDF page | Status |
|---|---|---|---|---|---|---|
| REQ-DOC-01 | Understand Spring vs Django Keycloak mapping | Education | Table 4 | Conceptual | 17–18 | N/A (reading) |
| REQ-DOC-02 | Final trust-boundary architecture | Education | Page 19 diagram | Students can redraw/explain | 19 | N/A (reading) |
