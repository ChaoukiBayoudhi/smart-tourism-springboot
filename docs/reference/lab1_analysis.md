# Lab 1 PDF Analysis — Enterprise Smart Tourism Platform

**Source document:** `Lab1_SpringBoot_SmartTourism.pdf`  
**Location:** workspace root  
**Pages:** 19 (A4)  
**Producer:** pdfTeX 1.40.29 (LaTeX with hyperref)  
**Creation date (PDF metadata):** 11 Nov 2026  
**Course:** Secure Software Development & Enterprise Architecture  
**Institution:** SESAME University — Academic Year 2026–2027  
**Analysis status:** Verified from full text extraction (`pdftotext`) of all 19 pages.  
**Analysis date:** 8 Dec 2026

---

## 1. Document overview

Despite the filename `Lab1_SpringBoot_SmartTourism.pdf`, this laboratory is **not** a beginner CRUD introduction. It is a **security-first enterprise laboratory** that mandates:

- **Keycloak 26** as the sole centralized Identity Provider (IdP) / OAuth 2.0 / OIDC Authorization Server.
- **Spring Boot 4.1.2 on Java 25 LTS** as a **stateless OAuth2 Resource Server**.
- Explicit **prohibition of homemade authentication and local token minting**.
- Extension topics: GraphQL security, Model Context Protocol (MCP) OAuth 2.1, agentic AI identities (Ollama), production hardening, and a Spring Boot vs Django comparison.

The PDF is a teaching manual with listings, tables, exercises, test cases, and a final architecture diagram (page 19).

---

## 2. Learning objectives

Students should be able to:

1. Explain why enterprise apps must centralize IAM rather than store credentials per microservice.
2. Install and configure Keycloak 26 (realm, clients, roles, scopes, users, service accounts).
3. Configure Spring Boot as an OAuth2 Resource Server with JWKS-based JWT verification.
4. Map Keycloak `realm_access` / `resource_access` claims to Spring `GrantedAuthority` objects.
5. Enforce URL-level and method-level authorization (`SecurityFilterChain`, `@PreAuthorize`).
6. Implement object ownership (BOLA) checks using JWT `sub` and custom claims.
7. Practice OAuth 2.0 flows: Authorization Code + PKCE and Client Credentials.
8. Validate JWT failure modes (expired, tampered, wrong issuer/audience, missing role).
9. Apply the same identity model to GraphQL resolvers and MCP tool gateways.
10. Isolate AI agent service accounts (`TOURISM_AGENT`) from human booking privileges.
11. Run a mandatory security test suite (14 scenarios) and apply 17 production hardening controls.

---

## 3. Application presentation

**Domain:** Smart Tourism platform (Tunisia-oriented examples: Sidi Bou Said, Djerba, Tozeur, Carthage Palace).

**Actors (from PDF):**

| Actor | Typical role | Notes |
|---|---|---|
| Tourist | `TOURIST` | Human traveler; may create bookings |
| Hotel manager | `HOTEL_MANAGER` | Owns specific hotels via `managerSub` / `managed_hotel_id` |
| Tourism operator | `TOURISM_OPERATOR` | Operational staff |
| Administrator | `ADMIN` | Full administrative privileges |
| AI Tourism Agent | `TOURISM_AGENT` | Service account; least-privilege; read destinations; **cannot** create bookings |

**Clients named in PDF:**

- `smart-tourism-frontend` — public SPA client (Auth Code + PKCE)
- `smart-tourism-api` — confidential/resource-server audience
- `tourism-agent-service` — confidential client / service account for the AI agent
- MCP resource audience: `smart-tourism-mcp-server` (remote MCP)

**Realm:** `smart-tourism`

---

## 4. Functional requirements (as stated by the PDF)

1. Authenticate humans via Keycloak (Auth Code + PKCE).
2. Authenticate machines/agents via Client Credentials.
3. Protect REST endpoints under `/api/v1/**` with Bearer JWTs.
4. Protect GraphQL (`/graphql`) with the same identity model + field-level checks.
5. Protect MCP tools (`/mcp/**`) with OAuth 2.1 bearer validation and per-tool RBAC.
6. Support destination search for tourists and agents.
7. Allow hotel managers to update only hotels they own (BOLA).
8. Deny tourists from admin operations.
9. Deny agents from creating bookings.
10. Require Human-in-the-Loop (HITL) approval for sensitive MCP tools.
11. Use local Ollama (`llama3.2`) for inference only — never for identity decisions.

---

## 5. Non-functional requirements

- **Zero-trust / centralized IAM:** no fragmented password stores.
- **Stateless resource server:** no server-side sessions for API auth (`SessionCreationPolicy.STATELESS`).
- **Cryptographic token validation:** RS256 JWTs verified via JWKS; validate `iss`, `aud`, `exp`.
- **Least privilege:** AI agents isolated from human privilege hierarchies.
- **Production hardening:** TLS 1.3, secret injection, key rotation, brute-force protection, HA, non-root containers.
- **Observability:** Keycloak metrics/health; audit events to SIEM (guidance).
- **Short-lived access tokens** (5–15 min) with awareness of revocation limits for stateless JWTs.

---

## 6. Application architecture (PDF)

Trust boundary diagram (page 19):

```
User / SPA (smart-tourism-frontend)
        │ Auth Code + PKCE
        ▼
Keycloak 26 (realm smart-tourism, JWKS/OIDC)
        │ RS256 JWT + JWKS verification
        ▼
Spring Boot 4.1.2 OAuth2 Resource Server
  ├── REST API Controllers
  ├── Spring GraphQL API
  ├── Business Services & BOLA Ownership Layer
  └── AI Agent Orchestrator (tourism-agent-service)
           ├── Ollama (inference only)
           └── MCP Server (per-tool RBAC)
                    ▼
             PostgreSQL 17 (smart_tourism_db)
```

**Division of responsibilities (Table 1, page 2–3):**

| Domain | Keycloak | Spring Security |
|---|---|---|
| Credentials | Stores hashes, WebAuthn, OTP | Never stores/accepts raw passwords for IAM |
| Auth flows | Login, PKCE, lockouts, federation | Returns 401 if unauthenticated |
| Tokens | Issues Access/ID/Refresh (RS256) | Verifies via JWKS; checks iss/aud/exp |
| Roles | Embeds realm/client roles in JWT | Converts to `GrantedAuthority` |
| Authorization | Role/group definitions | URL rules, `@PreAuthorize`, BOLA |

---

## 7. Technology stack (PDF)

| Technology | Version / note |
|---|---|
| Java | 25 LTS |
| Spring Boot | 4.1.2 |
| Keycloak | 26 |
| PostgreSQL | 17 (`pgvector/pgvector:pg17` in compose) |
| Ollama | local LLM `llama3.2` |
| OAuth / OIDC | OAuth 2.0 / OIDC; MCP cites OAuth 2.1 |
| GraphQL | Spring for GraphQL (illustrated) |
| Comparison stack | Django 6 / Python 3.15 / 3.14.8 (comparative chapter only) |

PDF listings use package `com.example.smarttourism.*`. The **actual project** uses `tn.sesame.smartTourism.*`.

---

## 8. Database model (PDF level)

The PDF does **not** provide a full ERD of tourism domain tables. It assumes:

- PostgreSQL 17 for application data (`smart_tourism_db`).
- Separate Keycloak database (`keycloak_db` in docker-compose excerpts).
- Domain objects referenced in security scenarios: hotels, destinations, bookings, operators.
- Ownership attribute: hotel `managerSub` and JWT claim `managed_hotel_id`.

Full domain model lives in the existing Spring Boot project (see `project_analysis.md`), not in the PDF ERD.

---

## 9. Entity descriptions and relationships (PDF-implied)

PDF-implied security-relevant entities:

| Concept | PDF reference |
|---|---|
| Hotel | `managerSub`, update via `PUT /api/v1/hotels/{hotelId}` |
| Destination | searchable via `GET /api/v1/destinations` |
| Booking | create via `POST /api/v1/bookings`; object ownership by tourist `sub` |
| Operator approval | admin endpoint `POST /api/v1/admin/operators/1/approve` |
| MCP tools | e.g. `create_booking`, `search_destinations` |

Detailed JPA entities are **project-side** expansions beyond the PDF listings.

---

## 10. REST API specifications (PDF)

| Method | Endpoint | Authorization (PDF) | Scenario |
|---|---|---|---|
| GET | `/api/v1/destinations` | `TOURIST`, `TOURISM_OPERATOR`, `ADMIN`, `TOURISM_AGENT` | A, E |
| PUT | `/api/v1/hotels/{hotelId}` | `HOTEL_MANAGER` + ownership | B |
| POST | `/api/v1/bookings` | Tourist (human); **denied** for agent | C / agent denial |
| POST | `/api/v1/admin/operators/{id}/approve` | `ADMIN` | Exercise 4 |
| GET | `/actuator/health` | public | ops |
| POST | `/graphql` | authenticated + resolver rules | GraphQL chapter |
| POST | `/mcp/tools/...` | authenticated + tool RBAC / HITL | MCP chapter |

**Implementation status in current project:** Security rules partially present in `SecurityConfig`; **controllers for these paths are not implemented** (only empty `/users` controller exists).

---

## 11. Implementation workflow (PDF)

1. Understand Keycloak vs Spring Security responsibilities.
2. Learn 20 foundational IAM concepts.
3. Bring up Docker Compose (Postgres + Keycloak + Ollama).
4. Administer Keycloak (realm, clients, roles, users, service accounts).
5. Add Maven OAuth2 Resource Server dependencies and JWT config.
6. Implement `KeycloakJwtAuthenticationConverter`.
7. Implement `SecurityFilterChain` + `JwtDecoder` (iss/aud validators).
8. Implement ownership service + protected REST/GraphQL/MCP examples.
9. Complete Exercises 1–6 (PKCE, client credentials, JWT failure modes, RBAC, BOLA, revocation).
10. Run 14 mandatory security tests.
11. Apply 17 production hardening controls.

---

## 12. Important Spring Boot / Security concepts introduced

- OAuth2 Resource Server (not Authorization Server)
- JWKS / `NimbusJwtDecoder`
- `DelegatingOAuth2TokenValidator`, `JwtClaimValidator` (`iss`, `aud`)
- `SecurityFilterChain`, CSRF disable for stateless APIs, `STATELESS` sessions
- `Converter<Jwt, AbstractAuthenticationToken>`
- Realm roles → `ROLE_*`, client roles → `ROLE_CLIENT_*`, scopes → `SCOPE_*`
- `@EnableMethodSecurity` / `@PreAuthorize`
- SpEL ownership beans (`@hotelOwnership.canModifyHotel(...)`)
- `@AuthenticationPrincipal Jwt`
- PKCE, Client Credentials, token introspection (RFC 7662), token exchange (RFC 8693) overview
- GraphQL method/field security
- MCP OAuth 2.1 protected resource metadata (RFC 9728)

---

## 13. Detailed explanation of the exercises

### Exercise 1 — Authorization Code + PKCE (page 10–11)

Generate `code_verifier` / `code_challenge`, authorize as SPA client, exchange code for tokens, call API with Bearer access token.

### Exercise 2 — Client Credentials (page 11–12)

Obtain agent token; allow destination search; deny booking creation (403).

### Exercise 3 — JWT inspection & crypto tests (page 12)

Six failure modes: expired, modified payload, invalid signature, wrong issuer, wrong audience, missing role.

### Exercise 4 — RBAC (page 12)

Tourist calling admin approve → 403.

### Exercise 5 — BOLA (page 12)

Hotel manager A modifying hotel B → 403 despite valid role.

### Exercise 6 — Revocation limits (page 12)

OIDC logout; explain that unexpired access JWTs remain valid unless short TTL + introspection/denylist.

---

## 14. Expected results

- Unauthenticated API calls → **401 Unauthorized**.
- Authenticated but unauthorized role/ownership → **403 Forbidden**.
- Valid tourist/agent destination search → **200 OK**.
- Agent booking attempts → **403**.
- Tampered/wrong-issuer/wrong-audience tokens → **401**.
- GraphQL unauthorized field/operation → GraphQL error with FORBIDDEN classification (PDF test expects HTTP 200 with errors array for one GraphQL case).
- MCP sensitive tool without HITL → **403**.

---

## 15. Important screenshots, diagrams, and listings (page references)

| Page | Content |
|---|---|
| 1 | Cover, abstract, TOC |
| 2–3 | Centralized IAM mandate; Table 1 responsibilities; 20 IAM concepts start |
| 4–5 | Docker Compose infrastructure; admin guide; Dev vs Prod Keycloak |
| 5–7 | Clients purpose; Maven deps; `application.yml` excerpt |
| 7–8 | `KeycloakJwtAuthenticationConverter` listing |
| 8–10 | `SecurityConfig` + `JwtDecoder`; ownership service; REST scenarios A–E |
| 10–12 | Exercises 1–6 |
| 11–12 | GraphQL security chapter |
| 12–14 | MCP security |
| 14 | Agentic AI identity management |
| 14–16 | 14 mandatory security test cases (listings) |
| 16–17 | 17 production hardening controls |
| 17–18 | Spring Boot vs Django comparative table |
| 19 | Final architecture & trust boundaries diagram |

No raster screenshots of IDE/UI were extractable as separate assets; diagrams are vector/layout figures inside the PDF.

---

## 16. Technical assumptions

1. Keycloak runs on `http://localhost:8080`; API on `8081`.
2. Realm name `smart-tourism`; audience `smart-tourism-api`.
3. Homemade JWT signing / local password-login Authorization Server is **forbidden**.
4. Ollama is untrusted for authz decisions.
5. Example package names in PDF (`com.example.smarttourism`) are pedagogical; real code may differ.
6. GraphQL and MCP controllers in PDF are instructional targets; may not exist yet in student project.
7. Students have Docker available.

---

## 17. Potential ambiguities and weaknesses

1. **Filename vs content:** “Lab1 SpringBoot SmartTourism” suggests CRUD; content is advanced IAM.
2. **Package mismatch:** PDF `com.example.smarttourism` vs project `tn.sesame.smartTourism`.
3. **Config format:** PDF shows `application.yml`; project uses `application.properties` (+ profiles).
4. **SecurityFilterChain drift:** PDF listing (page 9) differs slightly from current project `SecurityConfig` (project adds role hierarchy, more specific matchers, `/actuator/info`).
5. **Ownership bean naming:** PDF `hotelOwnership` / `HotelOwnershipService`; project `ownershipGuard` / `OwnershipGuardService`.
6. **Incomplete student project surface:** many PDF endpoints/controllers are specified but not present in current source.
7. **GraphQL/MCP:** heavily described; not present as runnable controllers in current project.
8. **Register/Login DTOs** exist in project but contradict “no homemade auth” if used to mint local tokens — must be clarified pedagogically (profile sync vs credential auth).
9. **Comparative Django chapter** may confuse students if they are only implementing Spring Boot.
10. **PDF OCR/extraction spacing** in code listings (broken identifiers) — students must use clean project sources, not OCR’d PDF text.

---

## 18. Recommendations for extending the project with Spring Security

**Aligned with Lab1 (preferred):**

1. Keep Keycloak as sole credential/token issuer.
2. Implement missing `/api/v1/**` REST controllers matching `SecurityConfig` matchers.
3. Wire `@PreAuthorize` + `@ownershipGuard` on service/controller methods.
4. Add AuthException handling (`AuthenticationEntryPoint`, `AccessDeniedHandler`).
5. Add MockMvc security tests for the 14 scenarios (adapt to real controllers).
6. Optionally add GraphQL and MCP gateways **after** REST security is solid.
7. Document that `RegisterRequest`/`LoginRequest` must **not** become a homemade JWT login API for Lab submissions.

**Educational contrast only (not for Lab grade):**

- A separate sandbox module may illustrate homemade JWT filters to teach token anatomy, then explicitly reject that pattern for the Smart Tourism lab.

---

## Cross-references

- Requirements matrix: `docs/reference/lab1_requirements.md`
- Technical glossary: `docs/reference/lab1_technical_reference.md`
- Project audit: `docs/reference/project_analysis.md`
- Reusable AI context: `docs/context.md`
