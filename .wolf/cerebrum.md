# Cerebrum — Smart Tourism / Secure Development Use Case

## User Preferences
- Author: Chaouki Bayoudhi; SESAME University teaching pack (2026–2027).
- Keycloak Resource Server only — never mint/homemade JWT in the app; Approach B (JWKS / iss / aud).
- Prefer docs + LaTeX teaching artefacts aligned with the live `smartTourism/` code.
- Prefer deep, easy-to-understand human-English comments on security/API code (why + how, not noise).
- Beamer course: progressive code teaching + Approach B lock; classic auth only as labeled contrast.
- Do not create git commits unless explicitly asked.
- Continue blocked/incomplete work without recap when user says "continue".
- Prefer a single `main` branch after feature work is ready (merge + delete feature branches).

## Key Learnings
- Stack: Spring Boot 4.1.2, Java 25 LTS, Keycloak 26, Maven modular monolith under `/api/v1`.
- Security: `SecurityConfig` + `KeycloakJwtAuthenticationConverter` + role hierarchy; `OwnershipGuardService` for BOLA; CSRF off + STATELESS; CORS via `CorsConfig`; errors as ProblemDetail.
- Roles include ADMIN, HOTEL_MANAGER, TOURISM_OPERATOR, TOURIST, TOURISM_AGENT (agent isolated from hierarchy).
- Teaching outputs: Beamer course (`docs/security_course`, 104+19 pp) and A4 tutorial book (`docs/security_tutorial`, 98 pp).
- On this host, TeX Live `biber` fails (`lipo` arm64 extract); tutorial uses `biblatex` `backend=bibtex`.
- Listings cannot be placed inside macro arguments of tcolorbox wrappers — use `*BoxEnv` environments / body macros.
- TikZ reserved keys: avoid `step` (use `jwstep`); avoid style names colliding with pgfkeys (`dash` → `dasharr` in Beamer).
- Unicode in listings/`pdflatex` is fragile — prefer ASCII or LaTeX macros.

## Do-Not-Repeat
- 2026-12-08: Do not use `backend=biber` on this machine until `biber --version` works; use bibtex.
- 2026-12-08: Do not put `\begin{lstlisting}` inside `\expected{...}` / tip macros — use environments.
- 2026-12-08: Do not use Java `instanceof Jwt jwt` pattern-matching in listings for this pdflatex setup.
- 2026-12-08: Do not treat biblatex’s post-run “rerun BibTeX / undefined references” as fatal when PDF has no `??` and bibliography entries print.

## Decision Log
- 2026-12-08: Approach B — Spring OAuth2 Resource Server validating Keycloak JWTs (no local token minting).
- 2026-12-08: Tutorial bibliography switched permanently (for this host) to bibtex backend.
- 2026-12-08: Ownership / BOLA enforced via SpEL `@ownershipGuard...` in addition to RBAC.

## Decision Log (infra automation)
- 2026-12-08: Flyway owns schema; compose Postgres:5433 Keycloak:8180; realm import + bootstrap.sh.
