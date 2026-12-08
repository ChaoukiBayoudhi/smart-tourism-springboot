# Smart Tourism — Reusable Project Context for AI Agents

**Last verified:** 8 Dec 2026 (post secured REST API implementation)  
**Workspace:** `use_case_project/`  
**Application module:** `smartTourism/` (`feature/secured-rest-api` branch)

This file is the **primary context** for future AI-assisted work. Read it before modifying the project. Consult detailed files under `docs/reference/` when needed. **Always re-inspect source code** before changing behavior.

---

## 1. Project identity and purpose

Educational **Enterprise Smart Tourism Platform** for SESAME University course *Secure Software Development & Enterprise Architecture* (2026–2027). Demonstrates zero-trust IAM with **Keycloak 26** and **Spring Boot 4.1.2** as a **stateless OAuth2 Resource Server**, plus a rich tourism domain model and Spring AI readiness.

---

## 2. Educational context

- Lab manual: `Lab1_SpringBoot_SmartTourism.pdf` (19 pages).
- **Mandatory rule from Lab:** homemade authentication and local access-token minting are **prohibited**. Keycloak is the Authorization Server / IdP.
- Existing LaTeX hardening guide: `guide/Guide_Secure_PostgreSQL_Config_RBAC_SmartTourism.tex`.
- Security teaching guide (this effort): `docs/security_tutorial/`.

---

## 3. Original laboratory requirements (summary)

- Centralize IAM in Keycloak 26 (realm `smart-tourism`).
- Protect REST (and eventually GraphQL/MCP) with Bearer JWTs validated via JWKS.
- Validate `iss` and `aud`.
- Map realm/client roles to Spring authorities.
- Enforce RBAC and BOLA (object ownership).
- Isolate AI agent role `TOURISM_AGENT` from human booking privileges.
- Complete PKCE + client-credentials exercises and security tests.

Full matrix: `docs/reference/lab1_requirements.md`.

---

## 4. Technology stack and exact versions (verified)

| Component | Version |
|---|---|
| Build | **Maven** (`pom.xml`) — not Gradle |
| Spring Boot | **4.1.2** |
| Java (pom) | **25** |
| Observed JDK on author machine | OpenJDK **27.0.1.1** |
| Spring AI | **2.0.1** |
| Keycloak (compose) | **26.0.0** |
| PostgreSQL | **17** via `pgvector/pgvector:pg17` |
| App port | **8081** (Keycloak **8080**) |
| Package root | `tn.sesame.smartTourism` |

---

## 5. Project directory structure (essential)

```
use_case_project/
├── Lab1_SpringBoot_SmartTourism.pdf
├── sesame_logo.jpeg
├── guide/                          # existing LaTeX hardening guide
├── docs/
│   ├── context.md                  # THIS FILE
│   ├── reference/                  # deep audits
│   └── security_tutorial/          # Spring Security complete guide
└── smartTourism/
    ├── pom.xml
    ├── docker-compose.yml
    ├── .env.example
    ├── README.md
    └── src/
        ├── main/java/tn/sesame/smartTourism/
        │   ├── Entities/
        │   ├── Repositories/
        │   ├── Services/           # only UserService (empty)
        │   ├── dto/                # 74 records
        │   ├── web/                # only UserController (empty)
        │   └── security/           # SecurityConfig, converter, ownership
        ├── main/resources/application*.properties
        └── test/java/...           # app + security tests
```

---

## 6. Application architecture

- Single Maven module.
- Layered style: web → service → repository → JPA → PostgreSQL.
- Security cross-cuts via Spring Security filter chain + planned method security.
- Keycloak issues RS256 JWTs; app verifies with `NimbusJwtDecoder` + custom converter.

Diagrams: `docs/reference/project_architecture.md`.

---

## 7. Main classes and responsibilities

| Class | Responsibility | Status |
|---|---|---|
| `SmartTourismApplication` | Boot entry | Done |
| `SecurityConfig` | Filter chain, JWT decoder, role hierarchy | Done |
| `KeycloakJwtAuthenticationConverter` | Claims → authorities | Done |
| `OwnershipGuardService` | BOLA checks (`ownershipGuard`) | Done, unwired to HTTP |
| `User` (+ subclasses) | Domain identity | Done |
| `Role` / `Permission` / join entities | Local RBAC tables | Done, unused by Security |
| `UserController` | `/api/v1/users` | Implemented (`/me`, admin list/update) |
| `DestinationController` | `/api/v1/destinations` | Implemented |
| `AccommodationController` | `/api/v1/hotels` | Implemented + BOLA on PUT |
| `BookingController` | `/api/v1/bookings` | Implemented (tourist create; ownership read/cancel) |
| `AdminController` | `/api/v1/admin` | Operator approve |
| `UserService` / domain services | Business use cases | Destinations, hotels, bookings, users |
| `GlobalExceptionHandler` | ProblemDetail errors | Implemented |
| `CorsConfig` | CORS | Implemented |
| Domain entities/DTOs/repos | Tourism model | Present + keycloakSub on User |

---

## 8. Entity relationships (short)

- `User` JOINED → Tourist / Administrator / TourGuide.
- `TourismPlace` JOINED → Accommodation (has `managerSub`) / Attraction / Restaurant.
- `TourismProvider` SINGLE_TABLE → TourOperator / TransportOperator.
- `BookableOffering` JOINED → Room/Dining/Tour/Transport offers.
- `Trip`→`Itinerary`→`ItineraryItem`; `Booking`→`BookingItem`/`Payment`.
- RBAC: User↔Role↔Permission via `UserRole` / `RolePermission`.

---

## 9. Database structure

- DB name default: `smart_tourism_db`.
- User default (dev): `smart_tourism_user`.
- Dev: `ddl-auto=update`.
- Prod: `ddl-auto=validate` + TLS `verify-full`.
- Keycloak uses separate DB `keycloak_db` (compose init).

---

## 10. REST API inventory (facts only)

| Method | Path | Notes |
|---|---|---|
| — | `/users` | Controller exists; **no methods** |
| GET | `/actuator/health` | permitAll |
| GET | `/actuator/info` | permitAll (dev exposure) |

Security matchers also mention `/api/v1/admin/**`, `GET /api/v1/destinations/**`, `PUT /api/v1/hotels/**`, `POST /api/v1/bookings/**` — **no controllers implemented**.

Details: `docs/reference/project_api_reference.md`.

---

## 11. Existing implementation status

| Area | Status |
|---|---|
| Domain model & DTOs | Largely implemented |
| Repositories | Present (mostly empty interfaces) |
| Services / Controllers | Core `/api/v1` verticals implemented |
| OAuth2 Resource Server | Implemented |
| Method security annotations | Wired on controllers + ownershipGuard |
| GraphQL / MCP HTTP | Not implemented |
| Exception advice | `GlobalExceptionHandler` (ProblemDetail) |

---

## 12. Current security posture

**Strengths:** JWKS JWT validation, iss/aud checks, stateless sessions, agent role isolation, ownership helper + tests, prod lockdown properties.

**Gaps:** Missing business controllers; `@PreAuthorize` unused; CORS not configured; lab secrets in compose; dual RBAC model unresolved; Login/Register DTOs ambiguous.

Full audit: `docs/reference/project_security_audit.md`.

---

## 13. Architectural conventions

- Prefer Keycloak as credential/token authority.
- Prefer `/api/v1/...` for new REST resources to match `SecurityConfig`.
- Use Java `record` DTOs with Jakarta Validation.
- Keep passwords/`@JsonIgnore` secrets out of responses.
- Preserve package naming (`Entities`, `Repositories`, `Services`, `dto`, `web`, `security`).

---

## 14. Coding conventions

- Lombok common on entities (`@Getter/@Setter/@Builder/@SuperBuilder`).
- UUID primary keys (`GenerationType.UUID`).
- Constructor injection preferred in newer security classes; older user layer uses field `@Autowired`.
- Comments in security/config files are educational and detailed — preserve tone when extending teaching materials.

---

## 15. Build and execution instructions

```bash
cd smartTourism
cp .env.example .env   # chmod 600 .env; edit secrets
docker compose up -d   # postgres, keycloak, ollama
mvn spring-boot:run
```

Health: `curl -i http://localhost:8081/actuator/health`

---

## 16. Testing instructions

```bash
cd smartTourism
mvn test
```

Key security tests: `SecurityConfigurationTests` (hierarchy + BOLA).

---

## 17. Important technical constraints

1. **Do not** add a homemade JWT login issuer for Lab compliance.
2. Respect Spring Boot **4.1.2** APIs (Boot 4 starter artifact names differ from Boot 3).
3. Java **25** language level in pom.
4. Do not invent endpoints/classes that are not required.
5. Keycloak must remain source of access tokens.

---

## 18. Known issues and limitations

- Security rules ahead of controllers.
- Ownership guard not referenced by `@PreAuthorize`.
- No realm export in repo; Keycloak admin password in compose for lab.
- GraphQL/MCP described in PDF but absent in code.
- PDF example packages (`com.example.smarttourism`) ≠ project packages.

---

## 19. Recommended development practices

1. Implement one secured vertical slice first (`GET /api/v1/destinations`).
2. Add MockMvc security tests before expanding surface.
3. Wire ownership checks at method level.
4. Keep secrets in env / secret manager; never commit `.env`.
5. Document any intentional deviation from Lab policy.

---

## 20. References to detailed documentation

| File | Contents |
|---|---|
| `docs/reference/lab1_analysis.md` | Deep PDF analysis |
| `docs/reference/lab1_requirements.md` | Requirements + implementation status |
| `docs/reference/lab1_technical_reference.md` | Glossary / tech map |
| `docs/reference/project_analysis.md` | Code audit |
| `docs/reference/project_architecture.md` | Architecture + Mermaid |
| `docs/reference/project_api_reference.md` | Real endpoints only |
| `docs/reference/project_dependencies.md` | Dependencies |
| `docs/reference/project_security_audit.md` | Security posture |
| `docs/security_tutorial/` | Complete Spring Security LaTeX guide |

---

## Instructions for Future AI Agents

Future agents **must**:

1. Read `docs/context.md` before modifying the project.
2. Consult detailed reference files when necessary.
3. Inspect the **actual source code** before changing anything.
4. Preserve existing architecture and naming conventions unless a justified change is necessary.
5. Avoid introducing unnecessary dependencies.
6. **Never invent** classes, methods, endpoints, or requirements; if proposing new ones, label them as proposals.
7. Respect the actual **Java 25** and **Spring Boot 4.1.2** versions; verify compatibility before adding libraries.
8. Avoid overwriting existing implementations without justification.
9. Run relevant tests after modifications (`mvn test`).
10. Document architectural changes in `docs/` (and OpenWolf cerebrum/memory if `.wolf/` is in use).
11. Treat Lab policy as binding: **Keycloak issues tokens**; Spring Boot validates and authorizes.
12. Distinguish **verified facts** from **recommendations** in all outputs.

### Verified facts vs recommendations

- **Fact:** Resource Server security classes exist and match Keycloak-oriented design.
- **Fact:** Business REST API is largely unimplemented.
- **Recommendation:** Implement `/api/v1` controllers and method security next.
- **Recommendation:** Do not implement homemade JWT authentication for the graded Lab path.
