# Security Test Report

**Date:** 8 Dec 2026  
**Command:** `mvn test` in `smartTourism/`  
**Result:** **12 tests, 0 failures, 0 errors**

---

## Test classes

### `ApiSecurityIntegrationTests` (8)

| Test | Expectation | Result |
|---|---|---|
| destinationsWithoutToken | 401 | PASS |
| destinationsWithTourist | 200 | PASS |
| destinationsWithAgent | 200 | PASS |
| adminApproveWithTourist | 403 | PASS |
| createBookingWithAgent | 403 | PASS |
| hotelUpdateByOwner | 200 | PASS |
| hotelUpdateByOtherManager | 403 | PASS |
| createDestinationAsOperator | 201 | PASS |

Uses MockMvc + `jwt()` post-processor (authorities injected). **Does not** exercise live JWKS cryptography against Keycloak.

### `SecurityConfigurationTests` (2)

| Test | Result |
|---|---|
| Role hierarchy isolates `TOURISM_AGENT` | PASS |
| Ownership guard BOLA for accommodations | PASS |

### `SmartTourismApplicationTests` (2)

| Test | Result |
|---|---|
| contextLoads | PASS |
| domainEntitiesAndRelationshipsPersistCleanly | PASS |

---

## Coverage gaps (honest)

- Expired / wrong-issuer / wrong-audience token crypto paths (need Keycloak or signed test keys).
- Full CSRF browser matrix.
- Live CORS preflight against a browser.
- Refresh-token / logout revocation behaviour.

---

## Environment notes

- PostgreSQL 17 available locally during tests.
- Docker daemon **not** available → Keycloak container not started for E2E.
