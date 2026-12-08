# Anatomy — use_case_project (Smart Tourism + Security Teaching Pack)

| Path | Description | ~tokens |
|------|-------------|---------|
| `smartTourism/` | Spring Boot 4.1.2 / Java 25 Maven app; git branch `feature/secured-rest-api` | n/a |
| `smartTourism/src/main/java/tn/sesame/smartTourism/` | App root package | ~1k |
| `smartTourism/.../config/` | `SecurityConfig`, `CorsConfig`, beans | ~4k |
| `smartTourism/.../security/` | JWT converter, ownership guard, filters | ~5k |
| `smartTourism/.../web/` | REST controllers `/api/v1` | ~6k |
| `smartTourism/.../Services/` | Domain services | ~5k |
| `smartTourism/.../Entities/` | JPA entities (`User.keycloakSub`, etc.) | ~4k |
| `smartTourism/.../Repositories/` | Spring Data repos | ~2k |
| `smartTourism/.../dto/` + `mapper/` | API DTOs + mappers | ~3k |
| `smartTourism/.../exception/` | `GlobalExceptionHandler` / ProblemDetail | ~2k |
| `smartTourism/src/test/.../ApiSecurityIntegrationTests.java` | MockMvc JWT security tests | ~3k |
| `smartTourism/src/test/.../SecurityConfigurationTests.java` | Security config unit tests | ~2k |
| `docs/context.md` | Shared teaching/project context | ~2k |
| `docs/reference/` | Lab1 + project analysis/audit/API refs | ~15k |
| `docs/implementation/` | Target architecture, decisions, API/security reports | ~12k |
| `docs/security_course/` | Beamer course + student lab (104 + 19 pp) | ~40k |
| `docs/security_course/output/*.pdf` | Course + lab PDFs | n/a |
| `docs/security_course/VALIDATION_REPORT.md` | Beamer compile/validation report | ~2k |
| `docs/security_tutorial/` | A4 book tutorial (12 chapters) | ~80k |
| `docs/security_tutorial/preamble.tex` | Book class, boxes, listings, biblatex=bibtex | ~3k |
| `docs/security_tutorial/main.tex` | Book driver | ~1k |
| `docs/security_tutorial/chapters/ch01..ch12_*.tex` | Tutorial chapters | ~70k |
| `docs/security_tutorial/listings/` | External Java listings (e.g. OwnershipGuard) | ~2k |
| `docs/security_tutorial/references.bib` | 9 teaching references | ~1k |
| `docs/security_tutorial/output/Spring_Boot_Security_Complete_Guide.pdf` | Built tutorial PDF (98 pp) | n/a |
| `docs/security_tutorial/VALIDATION_REPORT.md` | Tutorial compile + visual QC | ~2k |
| `Lab1_SpringBoot_SmartTourism.pdf` | Source Lab1 PDF | n/a |
| `guide/` | Ancillary guide materials | ~2k |
| `.wolf/` | OpenWolf memory (this tree) | ~3k |
