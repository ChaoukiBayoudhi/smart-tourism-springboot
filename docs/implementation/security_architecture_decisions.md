# Security Architecture Decisions

**Project:** Smart Tourism (`tn.sesame.smartTourism`)  
**Date:** 8 Dec 2026

---

## Approach A — Application-managed JWT

The API would store password hashes, authenticate locally (`AuthenticationManager` + `UserDetailsService`), and mint HMAC/RSA access tokens.

| Pros | Cons |
|---|---|
| Simple for demos without IdP | Violates Lab 1 policy |
| Full control in one process | Credential sprawl; weak SSO |
| | Secret/key management burden |

## Approach B — External IdP (Keycloak) OAuth2/OIDC Resource Server (**SELECTED**)

Keycloak authenticates users/agents and issues RS256 JWTs. Spring Boot validates JWKS signatures and enforces authorization.

| Pros | Cons |
|---|---|
| Matches Lab 1 mandatory model | Requires Keycloak for full E2E |
| Central MFA, SSO, audit | Realm/client setup overhead |
| Asymmetric keys via JWKS | Stateless JWT revocation limits |

**Primary production/lab architecture: Approach B.**

Approach A is **not activated**. Educational JWT anatomy is taught in the Beamer course using Keycloak-issued tokens; homemade minting is labeled forbidden.

---

## Concrete decisions

1. **Resource Server only** — no `spring-boot-starter-oauth2-client` login flow in the API process.
2. **Authorities from JWT** — `realm_access` / `resource_access` / scopes; local `Role`/`Permission` entities support future governance APIs, not HTTP authority loading in this increment.
3. **Roles used:** `ADMIN`, `HOTEL_MANAGER`, `TOURISM_OPERATOR`, `TOURIST`, `TOURISM_AGENT` (aligned with existing hierarchy).
4. **Object-level authz:** `OwnershipGuardService` + `@PreAuthorize`.
5. **Tourist binding:** `User.keycloakSub` stores Keycloak `sub` for stable ownership checks without forcing PK = Keycloak UUID.
6. **Secrets:** env / `.env` (gitignored); placeholders in `.env.example` only.
7. **CSRF:** disabled for Bearer-stateless API.
8. **CORS:** explicit allowed origins via configuration property.

---

## Competing configurations

No secondary `SecurityFilterChain` for homemade JWT is registered. This prevents accidental dual authentication.