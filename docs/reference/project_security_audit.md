# Project Security Audit — Smart Tourism

**Scope:** Static analysis of `smartTourism/src`, configuration, `pom.xml`, `docker-compose.yml`, `.env.example`  
**Date:** 8 Dec 2026  
**Important:** Compiling successfully does **not** mean the application is secure.  
**Distinction used below:** *Verified issue* (evidence in code/config) vs *Potential risk* (likely concern, needs runtime confirmation) vs *Missing control* (expected control absent).

---

## 1. Executive summary

The project has a **solid OAuth2 Resource Server foundation** (Keycloak JWT validation with issuer/audience checks, role hierarchy isolating AI agents, BOLA helper service). However, the **business API surface is almost empty**, method-level authorization is **enabled but unused**, and several **Lab-required endpoints/controllers are missing**. Operational configs still contain **lab default secrets** in compose/examples.

**Verdict:** Security architecture direction is correct for Lab 1; **implementation coverage is incomplete**. Do not claim production readiness.

---

## 2. Authentication posture

| Topic | Finding | Classification |
|---|---|---|
| Auth mechanism | OAuth2 Resource Server JWT via JWKS | Verified control present |
| Token issuer | Keycloak expected (`app.security.expected-issuer`) | Verified |
| Audience validation | `aud` must contain `smart-tourism-api` | Verified |
| Homemade token minting | No Authorization Server / JWT issuer code found | Verified absence (good for Lab) |
| Form login / HTTP Basic defaults | Custom `SecurityFilterChain` replaces defaults | Verified |
| Sessions | `STATELESS` | Verified |
| Login/Register HTTP API | DTOs exist; **no endpoints** | Missing feature / ambiguity |

---

## 3. Authorization posture

| Topic | Finding | Classification |
|---|---|---|
| URL authorization | Role matchers for `/api/v1/**` patterns | Verified config |
| Controllers for those URLs | **Missing** | Missing control / incomplete |
| Method security | `@EnableMethodSecurity` on; **zero `@PreAuthorize`** | Missing usage |
| Ownership / BOLA | `OwnershipGuardService` implemented + unit tested | Verified helper; **unwired** to HTTP |
| Local Role/Permission entities | Persistable RBAC model unused by Security | Potential dual-source confusion |
| Default deny | `anyRequest().authenticated()` | Verified (authenticated, not permitAll) |

---

## 4. Public vs sensitive endpoints

### Public (explicit permitAll)

- `/actuator/health`
- `/actuator/info`

### Sensitive (authenticated / role-restricted by config)

- `/users` (scaffold)
- `/api/v1/admin/**` (no controller)
- `/api/v1/destinations/**` (no controller)
- `/api/v1/hotels/**` (no controller)
- `/api/v1/bookings/**` (no controller)
- All other paths: authenticated

### Missing authentication

- Not observed as open business APIs, because business controllers are absent.
- **Potential risk:** future controllers added under forgotten `permitAll` or without role checks.

---

## 5. Input validation

| Control | Status |
|---|---|
| Jakarta Validation on many DTO records | Present |
| Controller `@Valid` usage | **Not observed** (no request-mapping methods) |
| Entity-level constraints | Present on several entities |
| Mass assignment defenses in DTOs | Partially evidenced (e.g. booking request comments/design; `UserResponse` omits password) | 

**Missing control:** end-to-end validation enforcement at controller layer.

---

## 6. Injection risks

| Risk | Assessment |
|---|---|
| SQL injection | JPA repositories; only standard derived query methods observed on `UserRepository`. **Potential risk** if future native queries concatenate input. |
| XSS | JSON API; no HTML views observed. Lower immediate risk; still sanitize any future stored HTML. |
| SpEL injection | Ownership checks use method args + Authentication; no user-controlled SpEL strings observed. |
| LLM prompt injection → privilege | AI agent identity isolation helps; **potential risk** if tools execute with over-broad roles later. |

No verified exploitable injection PoC was executed in this audit (static only).

---

## 7. CORS

- No explicit `CorsConfigurationSource` / `http.cors(...)` found in `SecurityConfig`.
- **Missing control / potential risk** for browser SPAs: browsers may block or, if defaults change, behave unexpectedly.
- Recommendation: configure explicit allowed origins (never `*` with credentials).

---

## 8. CSRF

- CSRF **disabled** (`AbstractHttpConfigurer::disable`) — common for bearer-token stateless APIs.
- **Acceptable** when clients send Authorization headers and cookies are not used for session auth.
- **Risk returns** if cookie-based auth is introduced without re-enabling CSRF.

---

## 9. Password management

| Item | Finding |
|---|---|
| Keycloak stores credentials (Lab model) | Intended |
| `User.password` field in JPA entity | Present; `@JsonIgnore`; comment notes Keycloak delegation |
| Password encoder bean | **Not found** |
| Plaintext password APIs | Login/Register DTOs exist but unused |
| Password in API responses | `UserResponse` excludes password (**good**) |

**Potential risk:** developers may start hashing/storing passwords locally and minting JWTs, violating Lab policy.

---

## 10. Sensitive configuration exposure

| Item | Finding | Classification |
|---|---|---|
| DB password defaults in `application-dev.properties` | `smart_tourism_pass` default | Verified lab default secret |
| `.env.example` placeholder | `CHANGE_ME_STRONG_PASSWORD` | OK as example |
| Compose Keycloak admin password | hardcoded `AdminInitialLabPassword2026!` | Verified lab secret in repo |
| Prod profile | requires env vars; no hardcoded DB password | Good |
| JWT HMAC secret in app | Not used (JWKS/asymmetric) | Good |
| Actuator in prod | locked down / separate port | Good direction |
| Error disclosure prod | stacktrace/message disabled | Good |
| `spring.jpa.show-sql=true` in dev | may log sensitive data | Potential risk in shared logs |

---

## 11. Error-handling risks

- No `@RestControllerAdvice` found.
- **Potential risk:** inconsistent 401/403 bodies; possible information leakage in **dev**.
- Prod properties reduce stacktrace leakage.

---

## 12. Dependency-related concerns

| Concern | Notes |
|---|---|
| Spring Boot 4.1.2 / Security via BOM | Very new stack — follow official docs for that line |
| `ollama:latest` floating tag | Supply-chain / reproducibility risk |
| Large AI attack surface | Tool execution entities exist; gateway not implemented yet |
| No Dependabot evidence in this folder | Process gap (environment-dependent) |

No CVE scan was executed in this audit (**unverified** vulnerability database status).

---

## 13. Verified strengths

1. Resource Server with JWKS verification.
2. Explicit issuer + audience validators.
3. Stateless session policy.
4. Role hierarchy isolates `TOURISM_AGENT`.
5. BOLA helper + unit test for hotel ownership.
6. Password omitted from `UserResponse`.
7. Prod hardening properties for DB TLS and actuator lockdown.
8. Optional `.env` import with example file and README guidance not to commit secrets.

---

## 14. Priority remediation list (recommendations)

1. Implement `/api/v1` controllers and attach `@PreAuthorize` + ownership checks.
2. Add MockMvc tests for 401/403/BOLA/agent denial.
3. Resolve Login/Register DTO ambiguity (Keycloak Admin API provisioning vs delete).
4. Add CORS policy for the real frontend origin.
5. Add `AuthenticationEntryPoint` / `AccessDeniedHandler`.
6. Replace compose bootstrap admin password with env secret; add realm import.
7. Pin Ollama image digest/tag.
8. Decide how local `Role`/`Permission` tables relate to Keycloak roles.

---

## 15. What this audit did **not** do

- Runtime penetration testing against a live Keycloak realm.
- Dependency CVE scanning.
- Dynamic CORS/CSRF browser verification.
- GraphQL/MCP attack demos (components absent).
