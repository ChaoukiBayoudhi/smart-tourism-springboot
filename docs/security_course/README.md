# Smart Tourism Security Course — LaTeX Beamer Sources

**SESAME Institute | Academic Year 2026–2027**  
Package: `tn.sesame.smartTourism` | Spring Boot 4.1.2 | Keycloak 26 | Java 25

Pedagogical focus: **progressive, code-commented teaching** of the live **OAuth2 Resource Server** implementation (Lab **Approach B**). Homemade JWT minting is forbidden.

---

## Directory Structure

```
docs/security_course/
├── preamble.tex                 # Theme, boxes, listing styles (JavaTeach, Anti, …)
├── main.tex                     # Course driver
├── student_lab.tex              # Student lab deck
├── references.bib
├── README.md
├── VALIDATION_REPORT.md         # Prior compile report
├── ENHANCEMENT_REPORT.md        # Enrichment summary (after rebuild)
├── INSTRUCTOR_SOLUTIONS.md      # Exercise answers (instructors only)
├── listings/                            # Commented classroom copies of live config
│   ├── SecurityConfig.java
│   ├── CorsConfig.java
│   ├── KeycloakJwtAuthenticationConverter.java
│   └── application-security.properties
├── chapters/
│   ├── ch01_introduction.tex
│   ├── ch02_architecture.tex
│   ├── ch02b_classic_auth_contrast.tex   # Contrast only — not Lab path
│   ├── ch03_jwt_oauth2.tex
│   ├── ch04_keycloak.tex                 # Progressive converter teaching
│   ├── ch05_security_config.tex          # Progressive + full annotated configs
│   ├── ch06_method_security.tex
│   ├── ch07_ownership_guard.tex
│   ├── ch08_cors_csrf.tex
│   ├── ch09_exception_handling.tex
│   ├── ch10_role_hierarchy.tex
│   └── ch11_testing.tex
└── output/
    ├── Spring_Boot_Security_Course.pdf
    └── Spring_Boot_Security_Student_Lab.pdf
```

---

## Teaching Notes

- Primary path: JWKS → `NimbusJwtDecoder` (iss/aud) → `KeycloakJwtAuthenticationConverter` → URL rules → `@PreAuthorize` → `OwnershipGuardService`.
- Chapter **2b** shows classic `UserDetailsService` / BCrypt / local JWT only as **contrast**; clearly labeled non-Lab.
- Each major chapter ends with comprehension / code-reading / practical / challenge questions.
- Solutions: `INSTRUCTOR_SOLUTIONS.md`.

---

## Prerequisites

TeX Live / MacTeX with `beamer`, `tcolorbox`, `listings`, `tikz`, `booktabs`, `tabularx`, `latexmk`.

```bash
latexmk --version
kpsewhich beamer.cls
```

---

## Compile

```bash
cd docs/security_course
latexmk -pdf -interaction=nonstopmode main.tex
latexmk -pdf -interaction=nonstopmode student_lab.tex
mkdir -p output
cp -f main.pdf output/Spring_Boot_Security_Course.pdf
cp -f student_lab.pdf output/Spring_Boot_Security_Student_Lab.pdf
```

Clean rebuild:

```bash
latexmk -C main.tex
latexmk -pdf -interaction=nonstopmode main.tex
```

---

## Accuracy

Code excerpts must match live classes under `smartTourism/src/main/java/tn/sesame/smartTourism/security/` (and related web/config/exception/test sources). Do not invent Lab APIs.
