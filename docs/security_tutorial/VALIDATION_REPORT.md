# Validation Report — Spring Boot Security Complete Guide (Tutorial Book)

**Date:** 2026-12-08  
**Compiler:** pdfTeX-1.40.29 (TeX Live 2026 / Homebrew)  
**LaTeX engine:** pdflatex + bibtex via latexmk 4.87  
**Bibliography backend:** `biblatex` with `backend=bibtex` (system `biber` fails on this host: `lipo` arm64 extract)

---

## Compilation Results

| Attribute | Value |
|---|---|
| **Status** | SUCCESS — 0 fatal errors |
| **Output file** | `output/Spring_Boot_Security_Complete_Guide.pdf` |
| **Source PDF** | `main.pdf` (identical copy) |
| **Pages (PDF)** | **98** |
| **File size** | 913 884 bytes (~892 KB) |
| **Page size** | 595.276 × 841.89 pt (A4) |
| **PDF version** | 1.7 |
| **Compile cycle** | pdflatex → bibtex → pdflatex ×2 (clean after backend switch) |

### Compile command

```bash
cd docs/security_tutorial
latexmk -C
latexmk -pdf -bibtex -interaction=nonstopmode -file-line-error main.tex
mkdir -p output
cp -f main.pdf output/Spring_Boot_Security_Complete_Guide.pdf
```

---

## Errors Fixed During Compilation

| Error | File / area | Fix applied |
|---|---|---|
| `biber: extracting arm64 binary with lipo failed` | TeX Live `biber` | Switched `preamble.tex` to `backend=bibtex`; use latexmk `-bibtex` |
| `Paragraph ended before …` / fragile boxes | `preamble.tex`, chapters | Body macros + `*BoxEnv` environments (listings cannot live in macro args) |
| UTF-8 / listings fragility (`§`, emdash, box-drawing, `≠`) | chapters + listings | ASCII / LaTeX equivalents; scrub Unicode in listings |
| TikZ reserved key `step` | TikZ diagrams | Renamed to `jwstep` |
| `\begin{warnBox}` misuse | chapters | Use `warnBoxEnv` environment form |
| Java pattern `instanceof Jwt jwt` in listings | listings | Classic cast form for listings compatibility |
| Float/`[H]` + paragraph macros | chapters | `\par`-safe macros / env wrappers |

---

## Remaining Warnings (non-fatal)

| Count | Category | Note |
|---|---|---|
| 31 | `Overfull \hbox` | Mostly long `\texttt{...}` identifiers and listing lines; worst ~219 pt. Cosmetic; readable. |
| 11 | `Underfull \vbox` | Normal book pagination noise. |
| 16 | `Underfull \hbox` | Cosmetic. |
| 1 | biblatex “Please (re)run BibTeX” / “undefined references” | Spurious with bibtex fallback after a full cycle; **no `??` in PDF text**; bibliography resolves to `[1]`–`[9]`. |
| 0 | Fatal TeX errors | None |

---

## Visual Page Inspection

Sample pages rendered with `pdftoppm -png -r 120` and inspected:

| PDF page | Doc content | Verdict |
|---|---|---|
| 1 | Title / cover (SESAME, Spring Boot 4.1.2 · Java 25 · Keycloak 26) | Clean, centered, correct branding |
| 2 | Blank verso after title (`\cleardoublepage`) | Expected duplex blank; header/footer only |
| 3 | Contents (roman front matter) | TOC hierarchy correct through Ch. 3 |
| ~20 | Ch. 2 — Method security + tip boxes + summary | Callouts, listings, headers OK |
| ~45 | Ch. 6 — Filter order table + BearerToken detail | Table readable; tip box OK |
| ~47 | Ch. 6 — `AuditCorrelationFilter` listing | Syntax highlighting + line numbers OK |
| ~71 | Ch. 9 — `.env` / `.gitignore` / issuer URIs | Listings and tip box OK |
| ~97 | Bibliography | All 9 entries present with URLs |
| 98 | Compilation notes | Paths and latexmk command documented |

**No blank content chapters, no missing figures on sampled pages, no unresolved `??` citations.**

---

## Chapter Coverage

| Ch | Topic | Source |
|---|---|---|
| 1 | Introduction, threat model, Keycloak / Resource Server | `chapters/ch01_introduction.tex` |
| 2 | Spring Security architecture, JWT lifecycle, filter chain | `ch02_spring_security_architecture.tex` |
| 3 | `SecurityConfig`, role hierarchy, JwtDecoder | `ch03_security_configuration.tex` |
| 4 | User management / Keycloak dual identity | `ch04_user_management.tex` |
| 5 | Roles, permissions, `@PreAuthorize`, ownership | `ch05_roles_permissions.tex` |
| 6 | Filters, BearerToken, custom audit/correlation filter | `ch06_security_filters.tex` |
| 7 | JWT authentication details | `ch07_jwt_authentication.tex` |
| 8 | OAuth2 / OIDC | `ch08_oauth2_oidc.tex` |
| 9 | Sensitive configuration / secrets | `ch09_sensitive_configuration.tex` |
| 10 | Web security (CORS/CSRF/BOLA mapping) | `ch10_web_security.tex` |
| 11 | Complete architecture | `ch11_complete_architecture.tex` |
| 12 | Testing and validation | `ch12_testing_validation.tex` |
| — | Bibliography (9 keys) | `references.bib` |

---

## Bibliography Keys Present

`owasptop10`, `keycloakdocs`, `rfc7519`, `rfc7662`, `rfc6749`, `oidccore`, `rfc7636`, `rfc9700`, `owaspapi`

---

## Consistency Checks (vs Smart Tourism project)

| Fact | Status |
|---|---|
| Keycloak Resource Server only (no homemade JWT minting) | Documented throughout |
| Spring Boot 4.1.2 / Java 25 / Keycloak 26 | Title page + body |
| `OwnershipGuardService` via `\lstinputlisting` | `listings/OwnershipGuardService.java` |
| Stateless sessions + CSRF disabled for API | Covered in config chapters |
| BOLA / ownership checks | Ch. 5 / 10 |
| MockMvc `jwt()` testing patterns | Ch. 12 |

---

## Deliverables

| Path | Status |
|---|---|
| `docs/security_tutorial/main.pdf` | Built |
| `docs/security_tutorial/output/Spring_Boot_Security_Complete_Guide.pdf` | Copied |
| `docs/security_tutorial/VALIDATION_REPORT.md` | This file |

---

## Known Host Limitation

Homebrew TeX Live `biber` on this machine fails (`lipo` cannot extract arm64 slice). The tutorial is intentionally configured for **bibtex** backend until `biber` is reinstalled/fixed. Do not switch back to `backend=biber` without verifying `biber --version` works.
