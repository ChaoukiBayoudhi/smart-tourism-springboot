# Project API Reference

**Rule:** Only endpoints that exist in source controllers, plus framework endpoints implied by configuration, are listed.  
**No invented business endpoints.**  
**Verified:** 8 Dec 2026

---

## 1. Application controllers

### `UserController` — `tn.sesame.smartTourism.web.UserController`

| Method | Endpoint | Controller | Description | Authentication Status |
|---|---|---|---|---|
| *(none declared)* | `/users` (class-level mapping only) | `UserController` | Scaffold controller; **no handler methods**, so no callable business operations | Class falls under `anyRequest().authenticated()` in `SecurityConfig` — Bearer JWT required for any future methods; currently no mappings to invoke |

**Notes:**

- No `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`, or `@PatchMapping` present.
- `UserService` is injected but unused.
- `RegisterRequest` / `LoginRequest` are **not** exposed by any endpoint.

---

## 2. Actuator endpoints (Spring Boot)

Configured exposure differs by profile.

### Dev (`application-dev.properties`)

`management.endpoints.web.exposure.include=health,info`

| Method | Endpoint | Controller | Description | Authentication Status |
|---|---|---|---|---|
| GET | `/actuator/health` | Spring Boot Actuator | Health probe | **Public** (`permitAll` in `SecurityConfig`) |
| GET | `/actuator/info` | Spring Boot Actuator | Info endpoint | **Public** (`permitAll` in `SecurityConfig`) |

`management.endpoint.health.show-details=when-authorized` (details may require auth depending on Boot behavior).

### Prod (`application-prod.properties`)

- Management port: `${MANAGEMENT_PORT:9090}`
- Exposure: `health` only
- Health details: `never`

| Method | Endpoint | Controller | Description | Authentication Status |
|---|---|---|---|---|
| GET | `http://host:9090/actuator/health` | Actuator (management port) | Health probe on isolated port | Not explicitly listed in `SecurityConfig` matchers (those target default server); treat as **ops-sensitive** — verify in deployment |

---

## 3. SecurityFilterChain matchers without controllers

These paths are **authorized in configuration** but have **no implementing controller** in the current project. They are **not** live business APIs yet.

| Method | Endpoint pattern | Configured rule | Implementation status |
|---|---|---|---|
| * | `/api/v1/admin/**` | `hasRole("ADMIN")` | **No controller** |
| GET | `/api/v1/destinations/**` | `hasAnyRole("TOURIST","TOURISM_AGENT")` | **No controller** |
| PUT | `/api/v1/hotels/**` | `hasRole("HOTEL_MANAGER")` | **No controller** |
| POST | `/api/v1/bookings/**` | `hasRole("TOURIST")` | **No controller** |

Any other path: `authenticated()`.

---

## 4. Explicitly absent APIs (often assumed, not present)

| Hypothetical endpoint | Status |
|---|---|
| `/login`, `/register`, `/auth/**` | **Not implemented** |
| `/graphql` | **Not implemented** |
| `/mcp/**` | **Not implemented** |
| CRUD for destinations/hotels/bookings/users | **Not implemented** |

Lab PDF lists several of these as teaching targets; they must not be documented as existing project endpoints until coded.

---

## 5. Expected status codes (when APIs exist)

| Code | Meaning in this project’s security model |
|---|---|
| 200 | Successful authenticated authorized read/action |
| 201 | Successful create (not observed yet) |
| 400 | Validation failure (DTO constraints; no advice layer yet) |
| 401 | Missing/invalid JWT (signature, iss, aud, exp) |
| 403 | Valid JWT but insufficient role/ownership |
| 404 | No handler / missing resource |
| 500 | Unhandled server error |

**Verified today:** README claims `GET /users` → 401 without token (consistent with `anyRequest().authenticated()` even though no handler method exists — Spring may still authenticate before 404 depending on filter order; treat exact status for empty mapping as **runtime-sensitive**).
