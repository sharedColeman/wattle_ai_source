# Security Policy

**Author**: AI Agent
**Last updated**: 2026-05-25
**Status**: Localhost-only personal application — no authentication layer

---

## Security Posture

This is a personal, single-user application running on `localhost`. No external exposure is intended.

**Threat model**: The primary risk is accidental exposure if the application is run on a shared machine or bound to a non-loopback interface.

---

## Authentication & Authorisation

**Decision**: No authentication layer.

**Rationale**: Localhost-only personal app. Adding Spring Security / JWT would add complexity with no practical security benefit for a single-user tool running on a local machine. If this ever needs to be exposed externally, Spring Security with form login or OAuth2 should be added before deployment.

---

## CORS Configuration

Managed by `WebConfig.java`:

```java
registry.addMapping("/api/**")
        .allowedOrigins("http://localhost:3000", "http://localhost:5173")
        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS");
```

- Only `localhost:3000` and `localhost:5173` (Vite dev server) are allowed origins.
- No wildcard (`*`) origins are permitted.
- Credentials are not allowed (no session cookies or auth headers involved).

---

## Secrets & Credentials

- No API keys, tokens, or secrets are stored in source code.
- Database credentials are in `application-dev.yml` and `application-test.yml` (dev/test only, not production values).
- Ollama runs locally — no external AI API key required.
- `.env` files are not used; all config is in Spring `application-*.yml` profile files.

**If this application is ever deployed to a shared environment**:
- Move all credentials to environment variables or a secrets manager.
- Never commit credentials to version control.

---

## Input Validation

- All controller endpoints validate input using Bean Validation (`@Valid`, `@NotBlank`, `@URL`, `@NotEmpty`).
- Validation errors return HTTP 400 with field-level error details via `GlobalExceptionHandler`.
- URL inputs are validated with `@org.hibernate.validator.constraints.URL` before being fetched.
- Content fetched from URLs is truncated to 8,000 characters before being sent to the AI model.

---

## SQL Injection

- All database queries use Spring Data JPA JPQL or `@Query` with named `@Param` parameters — no string concatenation in SQL.
- The native vector similarity query (`findSimilarByEmbedding`) uses parameterised `@Param` values.
- Flyway migration scripts are static SQL — no user input reaches migration SQL.

---

## Dependency Security

- Dependencies are managed via Spring Boot parent BOM (version alignment).
- No known critical CVEs in the declared dependency versions at time of writing.
- Run `./mvnw dependency:check` (OWASP plugin, if configured) for ongoing vulnerability scanning.

---

## Logging

- Log4j2 is configured via `log4j2.xml` — no Log4Shell risk (Log4j 2.17+ bundled via Spring Boot BOM).
- PII (personally identifiable information) is not logged — URLs are logged at DEBUG level only.
- No stack traces are exposed in API error responses (only the message field from `ErrorResponse`).

---

## Content Fetching Security

- `RestClient` is configured with a browser-like `User-Agent` header to avoid bot detection, not to impersonate users.
- No authentication headers are sent to fetched URLs.
- Playwright (JS fallback) is disabled by default (`app.playwright.enabled=false`) — only enabled in dev when needed.

---

## Network Exposure

- The application binds to `0.0.0.0:8080` by default (Spring Boot standard). For localhost-only access, add `server.address=127.0.0.1` to `application.yml`.
- The Vite dev server (`npm run dev`) binds to `localhost:5173` by default.

---

## See Also
- `docs/design/SECURITY_HARDENING.md` — hardening checklist
- `docs/design/DEPLOYMENT.md` — pre-deployment security checklist
