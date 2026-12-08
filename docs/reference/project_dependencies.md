# Project Dependencies

**Source of truth:** `smartTourism/pom.xml`  
**Parent:** `org.springframework.boot:spring-boot-starter-parent:4.1.2`  
**Java:** 25 (`java.version`)  
**Spring AI BOM:** `2.0.1`  
**Verified:** 8 Dec 2026

Versions of transitive libraries (Spring Security, Hibernate, Tomcat, etc.) are managed by the Spring Boot 4.1.2 BOM unless overridden. Exact resolved versions require `mvn dependency:tree` at build time.

---

## 1. Runtime / compile dependencies

| Dependency | Declared version | Purpose |
|---|---|---|
| `spring-boot-starter-actuator` | Boot BOM | Health/info/metrics endpoints |
| `spring-boot-starter-data-jpa` | Boot BOM | JPA repositories, Hibernate |
| `spring-boot-starter-restclient` | Boot BOM | HTTP client support (Boot 4 starter) |
| `spring-boot-starter-security` | Boot BOM | Spring Security core web integration |
| `spring-boot-starter-security-oauth2-resource-server` | Boot BOM | JWT Resource Server support |
| `spring-boot-starter-validation` | Boot BOM | Jakarta Bean Validation |
| `spring-boot-starter-webmvc` | Boot BOM | Spring MVC REST API (Boot 4 naming) |
| `spring-ai-starter-model-ollama` | AI BOM 2.0.1 | Local Ollama chat model integration |
| `spring-ai-starter-vector-store-pgvector` | AI BOM 2.0.1 | PgVector vector store |
| `spring-ai-vector-store-advisor` | AI BOM 2.0.1 | Vector-store advisor utilities |
| `spring-boot-devtools` | Boot BOM (optional, runtime) | Dev reload |
| `postgresql` | Boot BOM (runtime) | PostgreSQL JDBC driver |
| `lombok` | Boot BOM (optional) | Boilerplate reduction / builders |

---

## 2. Test dependencies

| Dependency | Scope | Purpose |
|---|---|---|
| `spring-boot-starter-actuator-test` | test | Actuator test support |
| `spring-boot-starter-data-jpa-test` | test | JPA test slice utilities |
| `spring-boot-starter-restclient-test` | test | Rest client testing |
| `spring-boot-starter-security-oauth2-resource-server-test` | test | OAuth2 RS test support |
| `spring-boot-starter-security-test` | test | `@WithMockUser`, security test annotations |
| `spring-boot-starter-validation-test` | test | Validation testing support |
| `spring-boot-starter-webmvc-test` | test | MockMvc / WebMvc tests |

---

## 3. Dependency management

```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>org.springframework.ai</groupId>
      <artifactId>spring-ai-bom</artifactId>
      <version>${spring-ai.version}</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>
```

---

## 4. Build plugins

| Plugin | Purpose |
|---|---|
| `spring-boot-maven-plugin` | Package/run executable Boot app |
| `maven-compiler-plugin` | Compiles main/test with Lombok annotation processor paths |

---

## 5. Notable absences (relevant to Lab/tutorial)

| Library / starter | Present? | Note |
|---|---|---|
| Homemade JWT minting library (e.g. jjwt as issuer) | **No** | Aligns with Lab prohibition on local token minting |
| `spring-boot-starter-oauth2-client` | **No** | Project is Resource Server, not OAuth2 Login client |
| `spring-boot-starter-oauth2-authorization-server` | **No** | Correctly absent for Keycloak-centralized model |
| Spring GraphQL starter | **No** | Lab discusses GraphQL; not in pom yet |
| Flyway / Liquibase | **No** | Prod comments mention migrator role; not configured |
| Explicit Redis / introspection client | **No** | Revocation denylist not implemented |

---

## 6. Infrastructure images (compose, not Maven)

| Image | Version / tag | Purpose |
|---|---|---|
| `pgvector/pgvector:pg17` | pg17 | PostgreSQL + pgvector |
| `quay.io/keycloak/keycloak:26.0.0` | 26.0.0 | IAM |
| `ollama/ollama:latest` | latest (floating) | LLM runtime |

**Risk note:** `ollama:latest` is a floating tag — pin for reproducibility (recommendation).

---

## 7. How to inspect resolved versions

```bash
cd smartTourism
mvn -q dependency:tree -Dverbose=false
```
