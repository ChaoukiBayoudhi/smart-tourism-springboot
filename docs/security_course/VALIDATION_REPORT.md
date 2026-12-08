# Validation Report — Smart Tourism Security Course LaTeX Sources

**Date:** 2026-12-08  
**Compiler:** pdfTeX-1.40.29 (TeX Live 2026)  
**LaTeX engine:** pdflatex via latexmk 4.87

---

## Compilation Results

### main.tex (Course Presentation)

| Attribute | Value |
|---|---|
| **Status** | ✅ SUCCESS — 0 fatal errors |
| **Output file** | `output/Spring_Boot_Security_Course.pdf` |
| **Pages** | **104** |
| **File size** | 537 758 bytes (~525 KB) |
| **Page size** | 453.5 × 255.1 pt (16:9, standard Beamer) |
| **Compile passes** | 4 (latexmk auto; 1× bibtex) |
| **PDF version** | 1.7 |

### student_lab.tex (Student Lab)

| Attribute | Value |
|---|---|
| **Status** | ✅ SUCCESS — 0 fatal errors |
| **Output file** | `output/Spring_Boot_Security_Student_Lab.pdf` |
| **Pages** | **19** |
| **File size** | 293 227 bytes (~286 KB) |
| **Page size** | 453.5 × 255.1 pt (16:9) |

---

## Errors Fixed During Compilation

| Error | File | Fix Applied |
|---|---|---|
| `/tikz/dash requires a value` | `ch04_keycloak.tex` | Renamed `dash/.style` → `dasharr/.style` (conflicted with TikZ pgfkeys `dash` key) |
| `Not allowed in LR mode` | `ch04_keycloak.tex` | Edge label with `\\` got `align=center, text width=1.5cm` added |
| `Paragraph ended before \next` | `ch09_exception_handling.tex` | Frame with `verbatim` lacked `[fragile]`; converted to `lstlisting[style=JsonStyle]` |
| `\end{frame>` typo | `ch03_jwt_oauth2.tex` | Fixed to `\end{frame}` |

---

## Remaining Warnings

| Count | Category | Note |
|---|---|---|
| ~20 | `Overfull \hbox` | Minor horizontal overflow in some code listings (long class names, URLs). Cosmetic only; content is still readable. |
| ~17 | `Underfull \hbox/\vbox` | Standard Beamer formatting warnings; not visible in output. |
| 0 | Fatal errors | None |
| 0 | Undefined references | None |
| 0 | Missing citations | All 23 bibliography entries included via `\nocite{*}` |

---

## Content Verification

### Chapter Coverage

| Chapter | Topic | Slides | Key Classes Shown |
|---|---|---|---|
| 01 | Introduction & Security Overview | 7 | — |
| 02 | Spring Security Architecture | 8 | Filter chain, SecurityContextHolder |
| 03 | JWT & OAuth2 | 10 | NimbusJwtDecoder, RFC 7519 |
| 04 | Keycloak Integration | 8 | KeycloakJwtAuthenticationConverter |
| 05 | SecurityConfig Deep Dive | 8 | SecurityConfig (complete) |
| 06 | Method-Level Security | 7 | DestinationController, AccommodationController, BookingController |
| 07 | Ownership Guard & BOLA | 8 | OwnershipGuardService |
| 08 | CORS & CSRF | 7 | CorsConfig |
| 09 | Exception Handling | 7 | GlobalExceptionHandler, ProblemDetail |
| 10 | Role Hierarchy | 7 | RoleHierarchyImpl, TOURISM_AGENT isolation |
| 11 | Security Testing | 9 | ApiSecurityIntegrationTests, SecurityConfigurationTests |
| — | Section overviews (auto) | 11 | — |
| — | Title + TOC | 2 | — |
| — | References (allowframebreaks) | 4 | 23 bibliography entries |
| **Total** | | **104** | |

### Project Facts Accuracy

| Fact | Verified |
|---|---|
| Package `tn.sesame.smartTourism` | ✅ Shown in title page and ch05 |
| Spring Boot 4.1.2, Java 25 | ✅ Title page and ch01 |
| Keycloak 26 as Resource Server | ✅ Ch04, ch05 |
| `SecurityConfig` with `@EnableWebSecurity @EnableMethodSecurity` | ✅ Ch05 (exact code) |
| `KeycloakJwtAuthenticationConverter` (exact implementation) | ✅ Ch04 |
| `OwnershipGuardService` with `canModifyAccommodation`, `ownsBooking` | ✅ Ch07 (exact code) |
| `CorsConfig` with `app.security.cors.allowed-origins` | ✅ Ch08 (exact code) |
| `GlobalExceptionHandler` with `ProblemDetail` (RFC 9457) | ✅ Ch09 (exact code) |
| Roles: ADMIN, HOTEL_MANAGER, TOURISM_OPERATOR, TOURIST, TOURISM_AGENT | ✅ Ch01, ch10 |
| TOURISM_AGENT isolated from role hierarchy | ✅ Ch10 (SecurityConfig code shown) |
| `NimbusJwtDecoder` with iss + aud validators | ✅ Ch04, ch05 |
| CSRF disabled, STATELESS sessions | ✅ Ch05 (explained + justified) |
| `AccommodationController` at `/api/v1/hotels` | ✅ Ch06 |
| `BookingController` at `/api/v1/bookings` | ✅ Ch06 |
| `User.keycloakSub`, `Accommodation.managerSub` | ✅ Ch07 |
| `ApiSecurityIntegrationTests`, `SecurityConfigurationTests` | ✅ Ch11 (exact test code) |
| JWT via Keycloak only — homemade minting FORBIDDEN | ✅ Ch03 (dedicated FORBIDDEN slide) |

### Student Lab Coverage

| Lab | Type | Topic | Key Requirement |
|---|---|---|---|
| Lab 1 | Mandatory | Keycloak Resource Server | `application.yml` + `SecurityConfig` |
| Lab 2 | Mandatory | JWT Role Extraction | `KeycloakJwtAuthenticationConverter` |
| Lab 3 | Mandatory | Ownership Guard | `OwnershipGuardService` + SpEL |
| Lab 4 | Advanced | Custom JWT Claim Validation | `OAuth2TokenValidator<Jwt>` |
| Lab 5 | Advanced | AI Agent Isolation | Role hierarchy tests |
| — | — | **FORBIDDEN notice** | Local token minting prohibited (prominent warning) |

### Custom Box Environments

All 7 custom boxes defined and used:

| Box | Used in Chapters |
|---|---|
| `KeyConcept` | 1, 2, 3, 4, 5, 6, 7, 8, 10 |
| `Important` | 2, 3, 4, 5, 10 |
| `PracticalExample` | 3, 4, 6, 7, 9 |
| `CommonMistake` | 5, 8 |
| `SecurityWarning` | 1, 3, 7, 8, 10, 11 |
| `Remember` | 2, 3, 5, 6, 7, 10, 11 |
| `LetsPractice` | 1, 11 |

### TikZ Diagrams

| Diagram | Location | Description |
|---|---|---|
| DelegatingFilterProxy stack | ch02 | Vertical node chain |
| Security filter chain flow | ch02 | Horizontal filters + 401/403 reject branches |
| OAuth2 flow | ch03 | 3-actor arc diagram |
| Authentication flow | ch04 | Horizontal nodes + JWKS dashed arc |
| Role hierarchy | ch10 | Tree with TOURISM_AGENT isolated node |

---

## Compile Command

```bash
cd docs/security_course
latexmk -pdf -interaction=nonstopmode main.tex
latexmk -pdf -interaction=nonstopmode student_lab.tex
mkdir -p output
cp -f main.pdf output/Spring_Boot_Security_Course.pdf
cp -f student_lab.pdf output/Spring_Boot_Security_Student_Lab.pdf
```

---

## Bibliography

23 entries included via `\nocite{*}`:

- RFC 6749 (OAuth2), RFC 7517 (JWK), RFC 7518 (JWA), RFC 7519 (JWT), RFC 7523, RFC 9457 (ProblemDetail)
- OpenID Connect Core 1.0
- Spring Security Reference 6.5.x
- Spring Boot Reference 4.1.x
- Spring OAuth2 Resource Server docs
- Spring Method Security docs
- Spring Role Hierarchy docs
- Keycloak 26 Server Admin + Securing Apps guides
- OWASP API Security Top 10 2023 (BOLA, Broken Auth, Broken Function Level AuthZ, CORS)
- Nimbus JOSE+JWT library
- Spring Security in Action (Spilca, 2nd ed. 2024)
- Spring Security in Action (Mularien, Simons, Spilca, 2020)
