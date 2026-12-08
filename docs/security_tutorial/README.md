# Spring Boot Security Complete Guide — Smart Tourism

Professional teaching resource for securing the existing **Smart Tourism** Spring Boot project (SESAME University, 2026–2027).

## Outputs (validated 2026-12-08)

| Artifact | Path |
|---|---|
| LaTeX main file | `main.tex` |
| Compiled PDF | `output/Spring_Boot_Security_Complete_Guide.pdf` (**98** A4 pages) |
| Validation report | `VALIDATION_REPORT.md` |
| Project context for AI agents | `../context.md` |
| Deep reference audits | `../reference/` |

## Prerequisites

- TeX Live (or MacTeX) with `pdflatex`, `bibtex`, `latexmk`
- Packages: `tcolorbox`, `listings`, `tikz`, `biblatex`, `hyperref`, `cleveref`, `booktabs`, …

> **Note:** This project uses `biblatex` with **`backend=bibtex`**. On some macOS arm64 Homebrew TeX Live installs, `biber` fails (`lipo` extract). Prefer bibtex unless `biber --version` works.

Verify:

```bash
which pdflatex bibtex latexmk
kpsewhich tcolorbox.sty listings.sty tikz.sty
```

## Compile

```bash
cd docs/security_tutorial
latexmk -C
latexmk -pdf -bibtex -interaction=nonstopmode -file-line-error main.tex
mkdir -p output
cp -f main.pdf output/Spring_Boot_Security_Complete_Guide.pdf
```

Clean auxiliaries:

```bash
latexmk -C
```

## Chapter map

1. Introduction to Application Security  
2. Spring Security Architecture  
3. Adding / Configuring Security in the Existing Project  
4. User Management and Password Security  
5. Roles and Permissions (RBAC)  
6. Security Filters and Custom Filters  
7. JWT Authentication (Keycloak-issued; homemade minting forbidden for Lab)  
8. OAuth 2.0 and OpenID Connect (Keycloak)  
9. Securing Sensitive Configuration  
10. CORS, CSRF, Sessions and Additional Protection  
11. Complete Smart Tourism Security Architecture  
12. Testing, Debugging and Validation  

## Navigation of sibling documentation

1. Read `../context.md` first.  
2. Use `../reference/lab1_*.md` for Lab PDF analysis.  
3. Use `../reference/project_*.md` for the live codebase audit.  
4. Follow this tutorial for progressive Spring Security learning aligned with the project.

## Lab policy reminder

Keycloak 26 is the Authorization Server. Spring Boot 4.1.2 is the OAuth2 Resource Server. Do **not** submit homemade access-token issuers for Lab 1.
