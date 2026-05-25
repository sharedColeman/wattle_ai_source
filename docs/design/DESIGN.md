# Design Decisions

**Author**: AI Agent (all decisions confirmed by user or build verification)
**Reference**: `docs/design/IMPLEMENTATION_LOG.md` for phase-by-phase delivery detail

---

## Phase 1: Project Foundation

### DECISION: Spring AI 1.1.7 with `spring-ai-starter-model-ollama`
REASON: GitHub Models had no API access at time of implementation. Ollama runs locally (no API key, no network dependency). `spring-ai-starter-model-ollama` provides native Ollama integration in Spring AI 1.1+. Version 1.1.7 was the latest stable release on Maven Central.
TIMESTAMP: 2026-05-23
AUTHOR: User decision (switched from GitHub Models)

---

### DECISION: Log4j2 over Logback
REASON: Mandated by AGENTS.md §D.7. Configured via `spring-boot-starter-log4j2` with `spring-boot-starter-logging` excluded from all starters.
TIMESTAMP: 2026-05-23
AUTHOR: AGENTS.md policy

---

### DECISION: `RestClient` over `RestTemplate` for URL fetching
REASON: `RestTemplate` is deprecated in Spring 6.x / Spring Boot 3.x. `RestClient` (Spring 6.1+) is the modern synchronous HTTP client with a cleaner API.
TIMESTAMP: 2026-05-23
AUTHOR: Plan review finding

---

### DECISION: `PGvector.addVectorType(Connection)` — no unwrap needed
REASON: `com.pgvector:pgvector:0.1.6`'s `addVectorType()` takes `java.sql.Connection` directly; it handles unwrapping from HikariCP proxies internally. Original plan incorrectly used `unwrap(PGConnection.class)`.
TIMESTAMP: 2026-05-23
AUTHOR: AI Agent (JAR inspection)

---

### DECISION: PostgreSQL driver as `compile` scope (not `runtime`)
REASON: `PgVectorConfig` references `PGvector` at compile time via the `org.postgresql` package. Driver must be on the compile classpath.
TIMESTAMP: 2026-05-23
AUTHOR: Build error identification

---

### DECISION: `@EnableAsync` on dedicated `AsyncConfig` class
REASON: Separation of concerns; avoids risk of forgetting the annotation. Without `@EnableAsync`, `@Async` methods run synchronously on the calling thread — a silent failure mode.
TIMESTAMP: 2026-05-23
AUTHOR: Plan review finding

---

### DECISION: Flyway locations per profile (`classpath:db/migration,classpath:db/testdata` for dev/test)
REASON: Cleanest approach for profile-aware test data loading — no Flyway placeholder hacks, no conditional logic in migration scripts. Test data (V7) is simply not in the `migration` location and only gets loaded when the `testdata` location is active.
TIMESTAMP: 2026-05-23
AUTHOR: Plan review finding

---

## Phase 2: Database Schema

### DECISION: `VECTOR(1024)` column for embeddings
REASON: Matches `mxbai-embed-large` output dimension exactly. Changing the dimension later would require a schema migration.
TIMESTAMP: 2026-05-24
AUTHOR: Embedding model specification

---

### DECISION: No vector index at creation time
REASON: Sequential scan is <5 ms at personal scale (<5,000 rows). IVFFlat index only worth adding if the collection grows beyond ~5,000 rows. Premature indexing wastes storage and slows writes.
TIMESTAMP: 2026-05-24
AUTHOR: Performance analysis

---

### DECISION: `ingestion_status` ENUM converted to VARCHAR(20) in V8 migration
REASON: Hibernate `@Enumerated(STRING)` sends `character varying` to PostgreSQL. PostgreSQL native ENUM type rejects VARCHAR without an explicit cast. The simplest fix is `ALTER COLUMN status TYPE VARCHAR(20) USING status::text` — eliminates the type mismatch with no application code change needed.
TIMESTAMP: 2026-05-24
AUTHOR: Integration test failure identification

---

## Phase 3: Domain / Entity Layer

### DECISION: `@Column(name = "is_read")` explicit mapping on `Source.isRead`
REASON: Hibernate has ambiguous behaviour with JavaBeans `is`-prefix convention on boolean fields. Explicit `@Column` name avoids Hibernate inferring the wrong column name.
TIMESTAMP: 2026-05-24
AUTHOR: Test failure identification

---

### DECISION: `@Builder.Default` on `Source.tags` collection
REASON: Without `@Builder.Default`, Lombok's `@Builder` sets the collection to `null` when the field is not set in the builder call. `null` collections cause `NullPointerException` during JPA merge operations.
TIMESTAMP: 2026-05-24
AUTHOR: Test failure identification

---

### DECISION: Manual `equals`/`hashCode` using only `id` on all entities
REASON: Lombok `@EqualsAndHashCode` uses all fields by default, which causes issues with JPA lazy-loaded proxies and bidirectional associations. ID-only equality is the standard JPA pattern and avoids `StackOverflowError` from circular references.
TIMESTAMP: 2026-05-24
AUTHOR: JPA best practice

---

## Phase 4: Repository Layer

### DECISION: `FloatArrayConverter` (`AttributeConverter<float[], String>`) for pgvector
REASON: Hibernate does not have a built-in type handler for `float[]` → `vector`. Converting to/from pgvector string format (`[0.1,0.2,...]`) allows standard JPA attribute converters to handle the mapping.
TIMESTAMP: 2026-05-24
AUTHOR: Integration test failure identification (`column "embedding" is of type vector but expression is of type character varying`)

---

### DECISION: `@ColumnTransformer(write = "CAST(? AS vector)")` on `Source.embedding`
REASON: Even with `FloatArrayConverter`, PostgreSQL rejects the string-typed parameter for a `vector` column without an explicit cast. `@ColumnTransformer` injects the cast at the SQL level for INSERT/UPDATE operations.
TIMESTAMP: 2026-05-24
AUTHOR: Integration test failure identification

---

### DECISION: `queryPattern` pre-formatted LIKE parameter (always non-null)
REASON: Hibernate 6 infers a null `String` JPQL parameter as `bytea` type, causing `function lower(bytea) does not exist`. Pre-formatting to a LIKE pattern at the service layer (`%` = all, `%term%` = filtered) ensures the parameter is always a non-null `String`.
TIMESTAMP: 2026-05-24
AUTHOR: Integration test failure identification

---

### DECISION: `LOWER(COALESCE(s.title, '')) LIKE :queryPattern`
REASON: `NULL LIKE '%'` evaluates to `NULL` in SQL (not `TRUE`), which excludes rows with null `title` or `briefSummary` from match-all searches. `COALESCE` converts nulls to empty string, making the LIKE comparison always return a boolean.
TIMESTAMP: 2026-05-24
AUTHOR: Test failure identification

---

## Phase 5: Service Layer

### DECISION: `IngestionJobProcessor` extracted as a separate `@Service`
REASON: Spring AOP proxies only intercept calls from outside the bean. If `processIngestion` (`@Async`) and `processSingleUrl` (`@Transactional`) both live in `IngestionService`, the `@Async` → `@Transactional` self-invocation bypasses the transaction proxy entirely. Extracting `IngestionJobProcessor` forces all calls through the Spring proxy.
TIMESTAMP: 2026-05-24
AUTHOR: Design analysis (Spring AOP self-invocation limitation)

---

### DECISION: `PlaywrightConfig` uses `@ConditionalOnProperty(name="app.playwright.enabled", havingValue="true")`
REASON: Playwright requires downloading ~100 MB of browser binaries at runtime (`playwright.create()`). Tests and CI environments should not require this. The property defaults to `false`; `ContentFetchService` accepts `@Autowired(required=false) Playwright` and skips the Playwright fallback when the bean is absent.
TIMESTAMP: 2026-05-24
AUTHOR: Design decision

---

### DECISION: `EmbeddingService` returns `null` on persistent failure
REASON: Embedding is optional metadata. A source that fails to embed is still useful for text search. Throwing an exception on embedding failure would abort ingestion of an otherwise successfully processed source — bad trade-off for a personal app.
TIMESTAMP: 2026-05-24
AUTHOR: Design decision

---

### DECISION: `IngestionService.startIngestion` has no `@Transactional`
REASON: The `IngestionJob` must be committed to the database before the async thread reads it. If `startIngestion` had `@Transactional`, the transaction would not commit until the method returns — but the async thread is already running and may read a non-existent row.
TIMESTAMP: 2026-05-24
AUTHOR: Design analysis

---

### DECISION: Per-URL `@Transactional` on `processSingleUrl` (not the whole batch)
REASON: A failure on one URL should not roll back successfully processed URLs. Per-URL transactions ensure partial progress is committed to the database on each success.
TIMESTAMP: 2026-05-24
AUTHOR: Design decision

---

## Phase 6: Controller Layer

### DECISION: `SourceController.PUT /{id}` does NOT use `@Valid`
REASON: `SourceUpdateRequest` uses all-nullable fields by design (partial update semantics). Bean validation requires at least one field to be non-null, but that constraint does not apply here — a valid request can contain only `notes`, only `isRead`, or any combination.
TIMESTAMP: 2026-05-24
AUTHOR: Design decision

---

### DECISION: `TagController.POST /` delegates to `TagService.findOrCreate()` (idempotent)
REASON: For a personal app, creating the same tag twice should be a no-op rather than an error. Idempotent tag creation simplifies both the API and client code.
TIMESTAMP: 2026-05-24
AUTHOR: Design decision

---

### DECISION: `GlobalExceptionHandler` uses `getAllErrors()` (not `getFieldErrors()`)
REASON: `getFieldErrors()` only captures field-level constraint violations. Class-level constraint violations (e.g., `@AtLeastOne`) appear only in `getAllErrors()`. Using `getAllErrors()` is strictly more correct.
TIMESTAMP: 2026-05-24
AUTHOR: Design decision

---

### DECISION: `@PageableDefault(size=20, sort="dateAdded", direction=DESC)` in `SourceController.GET /`
REASON: Spring's `Pageable` with `@PageableDefault` is cleaner than manual `SearchRequest` binding — page/size/sort are handled automatically from query parameters, and defaults are declared declaratively.
TIMESTAMP: 2026-05-24
AUTHOR: Design decision

---

## Phase 7: Swagger / OpenAPI

### DECISION: Springdoc upgraded from 2.6.0 to 2.7.0
REASON: Springdoc 2.6.0 calls `ControllerAdviceBean(Object)` — a constructor removed in Spring Framework 6.2 (used by Spring Boot 3.4.x). Runtime symptom: `GET /v3/api-docs` returns HTTP 500 `NoSuchMethodError`. Springdoc 2.7.0 is the first release compatible with Spring Framework 6.2 / Spring Boot 3.4.x.
TIMESTAMP: 2026-05-25
AUTHOR: Runtime error identification

---

### DECISION: Rely on Springdoc auto-inference for request body schema (no `@RequestBody` annotation)
REASON: Spring's `@RequestBody` and Springdoc's `@io.swagger.v3.oas.annotations.parameters.RequestBody` have the same simple name — importing both causes an unresolvable name conflict. Springdoc auto-infers the request body schema from `@Schema`-annotated DTO records, producing identical Swagger UI output without the import clash.
TIMESTAMP: 2026-05-24
AUTHOR: Implementation finding

---

## Phase 8 + 9: React Frontend

### DECISION: `App.jsx` manages tab state without BrowserRouter
REASON: `NavBar` uses `onClick` prop callbacks (`onTabChange`) rather than React Router `<Link>` components. No route-based navigation is needed — a simple `useState('ingestion')` in `App.jsx` is sufficient and eliminates routing complexity.
TIMESTAMP: 2026-05-25
AUTHOR: Design decision

---

### DECISION: `DashboardPage` uses conditional rendering (not `<Tab.Container>`)
REASON: Tab state is managed in `App.jsx` (parent of both `NavBar` and `DashboardPage`). Passing `activeTab` as a prop and rendering conditionally is simpler than lifting state into React Bootstrap's `<Tab.Container>` controlled mode, which requires both the tabs and nav to be inside the same container.
TIMESTAMP: 2026-05-25
AUTHOR: Design decision

---

### DECISION: `vi.mock('./api/apiService')` per component test file (not MSW)
REASON: Component tests need fine-grained control over return values per test case (e.g., `mockResolvedValue(pagedOne)` vs. `mockResolvedValue(pagedEmpty)`). MSW handler overrides are more verbose and require `server.use()` calls. MSW is reserved for `apiService.test.js` where the actual HTTP layer is being tested.
TIMESTAMP: 2026-05-25
AUTHOR: Design decision

---

### DECISION: `jsdom` installed explicitly as a dev dependency
REASON: Vitest 4.x moved `jsdom` to a peer dependency (no longer bundled). Tests fail with `Cannot find package 'jsdom'` without explicit installation.
TIMESTAMP: 2026-05-25
AUTHOR: Build error identification

---

### DECISION: Fake timer activation after initial async load in tests
REASON: `waitFor` (from `@testing-library/react`) polls via `setTimeout` internally. If `vi.useFakeTimers()` is called before any `waitFor`, the polling timeouts are frozen and `waitFor` hangs indefinitely. Activating fake timers only after the initial `await waitFor(...)` completes avoids this.
TIMESTAMP: 2026-05-25
AUTHOR: Test failure identification

---

### DECISION: Replace `await waitFor(...)` with `await act(async () => {})` + synchronous assertion in fake-timer tests
REASON: Same root cause as above — `waitFor` hangs with fake timers active. `await act(async () => {})` flushes the Promise microtask queue without relying on `setTimeout`, allowing state updates from resolved mocks to be applied synchronously before the assertion.
TIMESTAMP: 2026-05-25
AUTHOR: Test failure identification

---

## References
- Security decisions: `docs/design/SECURITY.md`
- Implementation log: `docs/design/IMPLEMENTATION_LOG.md`
- Build/run instructions: `docs/design/RUN.md`
