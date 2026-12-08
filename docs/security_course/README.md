# Smart Tourism Security Course — LaTeX Sources

**SESAME Institute | Academic Year 2026–2027**  
Package: `tn.sesame.smartTourism` | Spring Boot 4.1.2 | Keycloak 26 | Java 25

---

## Directory Structure

```
docs/security_course/
├── preamble.tex          # Shared preamble (theme, colors, packages, custom boxes)
├── main.tex              # Main presentation (11 chapters)
├── student_lab.tex       # Student lab (3 mandatory + 2 advanced)
├── references.bib        # BibTeX bibliography
├── README.md             # This file
├── VALIDATION_REPORT.md  # Compilation report
├── chapters/
│   ├── ch01_introduction.tex
│   ├── ch02_architecture.tex
│   ├── ch03_jwt_oauth2.tex
│   ├── ch04_keycloak.tex
│   ├── ch05_security_config.tex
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

## Prerequisites

- **TeX Live 2024+** (or MacTeX 2024+) with the following packages:
  - `beamer`, `tcolorbox`, `listings`, `tikz`, `xcolor`, `booktabs`
  - `lmodern`, `microtype`, `hyperref`, `url`, `multirow`
  - All included in a standard full TeX Live installation
- **latexmk** (included with TeX Live)

Verify: `latexmk --version` and `kpsewhich beamer.cls`

---

## Compile Instructions

### Quick compile (both PDFs)

```bash
cd docs/security_course

# Main course presentation
latexmk -pdf -interaction=nonstopmode main.tex

# Student lab
latexmk -pdf -interaction=nonstopmode student_lab.tex

# Copy to output directory
mkdir -p output
cp -f main.pdf output/Spring_Boot_Security_Course.pdf
cp -f student_lab.pdf output/Spring_Boot_Security_Student_Lab.pdf
```

### Full clean + rebuild

```bash
cd docs/security_course
latexmk -pdf -interaction=nonstopmode -C main.tex
latexmk -pdf -interaction=nonstopmode main.tex
latexmk -pdf -interaction=nonstopmode -C student_lab.tex
latexmk -pdf -interaction=nonstopmode student_lab.tex
```

### Single-pass pdflatex (for debugging)

```bash
pdflatex -interaction=nonstopmode main.tex
bibtex main
pdflatex -interaction=nonstopmode main.tex
pdflatex -interaction=nonstopmode main.tex
```

> **Note:** Three passes are needed for cross-references and bibliography.
> `latexmk` handles this automatically.

---

## Custom Box Environments

Defined in `preamble.tex` for use in all chapter files:

| Environment | Color | Usage |
|---|---|---|
| `\begin{KeyConcept}{title}` | Navy | Core conceptual definitions |
| `\begin{Important}{title}` | Orange | Critical information |
| `\begin{PracticalExample}{title}` | Green | Real-code examples |
| `\begin{CommonMistake}{title}` | Red | Common anti-patterns |
| `\begin{SecurityWarning}{title}` | Deep Red | Security vulnerabilities |
| `\begin{Remember}{title}` | Purple | Key takeaways |
| `\begin{LetsPractice}{title}` | Light Blue | Lab exercises |

---

## Listings Styles

Three predefined styles:

- `style=JavaStyle` — Java with Spring Boot keywords highlighted
- `style=YamlStyle` — YAML configuration files
- `style=JsonStyle` — JSON (JWT payloads, API responses)

Usage: `\begin{lstlisting}[style=JavaStyle,title={filename}]`

> **Note:** Frames containing `lstlisting` must use `\begin{frame}[fragile]`

---

## Chapter Contents

| Chapter | Topic | Key Classes |
|---|---|---|
| 1 | Introduction & Overview | — |
| 2 | Spring Security Architecture | Filter chain, SecurityContext |
| 3 | JWT & OAuth2 | NimbusJwtDecoder, RFC 7519 |
| 4 | Keycloak Integration | KeycloakJwtAuthenticationConverter |
| 5 | SecurityConfig Deep Dive | SecurityConfig |
| 6 | Method-Level Security | @PreAuthorize, controllers |
| 7 | Ownership Guard & BOLA | OwnershipGuardService |
| 8 | CORS & CSRF | CorsConfig |
| 9 | Exception Handling | GlobalExceptionHandler, ProblemDetail |
| 10 | Role Hierarchy | RoleHierarchyImpl |
| 11 | Security Testing | ApiSecurityIntegrationTests, SecurityConfigurationTests |

---

## Student Lab

`student_lab.tex` is a standalone beamer document with:

**Mandatory labs (all students):**
1. Keycloak Resource Server setup (`application.yml` + `SecurityConfig`)
2. JWT Role Extraction (`KeycloakJwtAuthenticationConverter`)
3. Ownership Guard (`OwnershipGuardService` + `@PreAuthorize` SpEL)

**Advanced labs (optional):**
4. Custom JWT Claim Validation (`OAuth2TokenValidator<Jwt>`)
5. AI Agent Isolation Pattern (role hierarchy tests)

> **FORBIDDEN in all labs:** Creating JWTs inside the Spring Boot app.
> Use Keycloak exclusively. Use `jwt()` MockMvc post-processor in tests.

---

## Troubleshooting

| Error | Solution |
|---|---|
| `! LaTeX Error: File 'beamer.cls' not found` | Install `texlive-latex-recommended` |
| `! LaTeX Error: File 'tcolorbox.sty' not found` | Install `texlive-latex-extra` |
| `! LaTeX Error: File 'tikz.sty' not found` | Install `texlive-pictures` |
| Listings in frame causes error | Add `[fragile]` to `\begin{frame}` |
| Bibliography not shown | Run `bibtex main` then compile twice |
| Font warnings | Install `texlive-fonts-recommended` |
