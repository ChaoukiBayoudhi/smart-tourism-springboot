# Lab 1 Technical Reference

Reusable glossary and technical map derived from `Lab1_SpringBoot_SmartTourism.pdf` and verified against the Smart Tourism project where applicable.

---

## 1. Terminology

| Term | Definition (Lab context) |
|---|---|
| **IdP / IAM** | Keycloak 26 — issues tokens, stores credentials, runs auth flows |
| **Resource Server** | Spring Boot API that validates JWTs; does not mint access tokens |
| **Authorization Server** | Keycloak OIDC endpoints under `/realms/smart-tourism/protocol/openid-connect/*` |
| **Realm** | Security tenant; app uses `smart-tourism` (not `master`) |
| **Client** | OAuth application registration (SPA, API, agent service) |
| **Public client** | Cannot keep a secret (SPA); uses PKCE |
| **Confidential client** | Can keep a secret (backend/agent); may use client credentials |
| **Access token** | Short-lived JWT Bearer for APIs |
| **ID token** | OIDC token for the client UI; **not** for API authorization |
| **Refresh token** | Long-lived token to obtain new access tokens |
| **JWKS** | JSON Web Key Set published by Keycloak for signature verification |
| **`iss`** | Issuer claim — must match `http://localhost:8080/realms/smart-tourism` (dev) |
| **`aud`** | Audience — must include `smart-tourism-api` for the API |
| **`sub`** | Subject — stable user/service identity UUID |
| **Realm role** | Global role in realm → Spring `ROLE_<NAME>` |
| **Client role** | Role scoped to client → Spring `ROLE_CLIENT_<NAME>` |
| **Scope** | OAuth scope → Spring `SCOPE_<name>` |
| **BOLA** | Broken Object Level Authorization — ownership bypass risk |
| **HITL** | Human-in-the-Loop approval for sensitive agent/MCP actions |
| **MCP** | Model Context Protocol — tool/resource interface for AI agents |
| **PKCE** | Proof Key for Code Exchange — protects Auth Code flow for public clients |

---

## 2. Technology versions (Lab + verified project)

| Component | Lab PDF | Project (`pom.xml` / compose / props) |
|---|---|---|
| Java | 25 LTS | `java.version` 25 (runtime observed: OpenJDK 27.0.1.1) |
| Spring Boot | 4.1.2 | 4.1.2 parent |
| Spring Security | (via Boot) | Starters for security + oauth2-resource-server |
| Spring AI | mentioned with Ollama | 2.0.1 BOM |
| Keycloak | 26 | 26.0.0 image |
| PostgreSQL | 17 | `pgvector/pgvector:pg17` |
| Build | Maven | Maven (`pom.xml`) |
| App port | 8081 | 8081 default |
| Keycloak port | 8080 | 8080 |

---

## 3. Keycloak clients (Lab)

| Client ID | Type | Purpose |
|---|---|---|
| `smart-tourism-frontend` | Public | SPA Auth Code + PKCE |
| `smart-tourism-api` | Resource / audience | API audience (`aud`) |
| `tourism-agent-service` | Confidential | AI agent service account |
| MCP audience | Resource | `smart-tourism-mcp-server` |

---

## 4. Roles (Lab + project hierarchy)

| Role | Intended use |
|---|---|
| `ADMIN` | Full administration |
| `HOTEL_MANAGER` | Manage owned hotels |
| `TOURISM_OPERATOR` | Operational tourism tasks |
| `TOURIST` | End-user traveler |
| `TOURISM_AGENT` | AI/service account; isolated |

**Project role hierarchy (verified in `SecurityConfig` + tests):**

```
ADMIN → HOTEL_MANAGER → TOURIST
ADMIN → TOURISM_OPERATOR → TOURIST
TOURISM_AGENT  (isolated; no human privilege inheritance)
```

---

## 5. JWT claim mapping

| Keycloak claim path | Spring authority |
|---|---|
| `scope` / space-separated scopes | `SCOPE_<scope>` via `JwtGrantedAuthoritiesConverter` |
| `realm_access.roles[]` | `ROLE_<role>` |
| `resource_access.smart-tourism-api.roles[]` | `ROLE_CLIENT_<role>` |
| `preferred_username` | Principal name (fallback: `sub`) |
| `managed_hotel_id` | Custom claim used by ownership checks |
| `sub` | Ownership correlation with domain IDs / `managerSub` |

---

## 6. Endpoint map (Lab target)

| Method | Path | Authz intent |
|---|---|---|
| GET | `/actuator/health` | Public |
| GET | `/api/v1/destinations` | TOURIST / OPERATOR / ADMIN / AGENT |
| PUT | `/api/v1/hotels/{hotelId}` | HOTEL_MANAGER + ownership |
| POST | `/api/v1/bookings` | TOURIST (not AGENT) |
| POST | `/api/v1/admin/**` | ADMIN |
| * | `/graphql` | Authenticated + resolver rules |
| * | `/mcp/**` | Authenticated + tool rules |

---

## 7. Important implementation concepts

### Resource Server filter flow (simplified)

1. Client sends `Authorization: Bearer <JWT>`.
2. Spring Security OAuth2 Resource Server filter extracts token.
3. `JwtDecoder` fetches/caches JWKS, verifies signature, `exp`, `iss`, `aud`.
4. `KeycloakJwtAuthenticationConverter` builds authorities.
5. `SecurityContext` holds `JwtAuthenticationToken`.
6. URL matchers and `@PreAuthorize` enforce authorization.
7. Ownership beans may inspect `Jwt` principal for BOLA checks.

### Forbidden patterns (Lab)

- Homemade Authorization Server in Spring Boot.
- Local minting of access JWTs with HMAC secrets for Lab submission.
- Trusting LLM output for authorization.
- Sending ID tokens to APIs as Bearer credentials.

### Allowed educational patterns

- Teaching JWT structure using Keycloak-issued tokens.
- Illustrating why homemade JWT auth is weaker for enterprise IAM.
- Using `jjwt`/Nimbus only for **validation learning**, not production token issuance in this lab.

---

## 8. Configuration keys

| Property | Purpose |
|---|---|
| `spring.security.oauth2.resourceserver.jwt.jwk-set-uri` | JWKS endpoint |
| `app.security.expected-issuer` | Exact `iss` |
| `app.security.expected-audience` | Required `aud` value |
| `server.port` | API port (8081) |
| `spring.profiles.active` | `dev` / `prod` |

---

## 9. Security test taxonomy (14 scenarios — PDF)

Categories covered by Lab listing 12:

1. Missing token → 401  
2. Valid tourist access → 200  
3–6. JWT crypto/claim failures → 401  
7. Missing role → 403  
8. BOLA hotel update → 403  
9. Agent destination OK  
10. Agent booking denied  
11. Unauthorized GraphQL  
12–13. Unauthorized MCP / agent misuse  
14. Missing HITL on sensitive MCP tool  

---

## 10. References for future AI agents

- Prefer actual project sources under `smartTourism/src` over OCR’d PDF listings.
- Package root: `tn.sesame.smartTourism`.
- Ownership bean name: `ownershipGuard` (not PDF’s `hotelOwnership`).
- Config format: `application*.properties` (not PDF’s `application.yml`).
- See also: `docs/context.md`, `docs/reference/project_*.md`.
