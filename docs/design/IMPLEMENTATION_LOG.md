# Implementation Progress Log

**Status**: COMPLETE — All Phases 1–10 delivered (2026-05-25)
**Start Date**: 2026-05-23
**Completion Date**: —
**Plan**: `docs/plans/3_detailed_plan_reviewed.md`

---

## Phase 1: Project Foundation — COMPLETE (2026-05-23)

### Delivered
- `pom.xml` — Spring Boot 3.4.1 parent, Spring AI 1.1.7 (Ollama starter — llama3.2 + mxbai-embed-large), Jsoup 1.17.2, Playwright 1.44.0, pgvector 0.1.6, Flyway, Springdoc 2.6.0, Log4j2
- `AiSourceApplication.java` — `@SpringBootApplication` entry point
- `config/AsyncConfig.java` — `@EnableAsync` + `ThreadPoolTaskExecutor` (1 core, corePolicy=CallerRuns)
- `config/WebConfig.java` — CORS `http://localhost:3000` → `/api/**`
- `config/WebClientConfig.java` — `RestClient` with browser User-Agent header
- `config/PgVectorConfig.java` — `PGvector.addVectorType(Connection)` on `@PostConstruct`, graceful exception handling, `@ConditionalOnBean(DataSource.class)`
- `controller/HealthController.java` — `GET /api/source-retrieval/health` → `{ status: UP, service: ... }`
- `application.yml` — shared baseline (Flyway disabled until Phase 2, content-max-chars=8000)
- `application-dev.yml` — Ollama config (localhost:11434, llama3.2, mxbai-embed-large), DEBUG logging
- `application-test.yml` — test DB config, Flyway enabled (Phase 2), explicit Hibernate dialect
- `log4j2.xml` — console + rolling file appenders, 7-day retention
- `db/migration/` + `db/testdata/` — directory placeholders for Phase 2

### Tests
- `HealthControllerTest` (`@WebMvcTest`) — 3/3 PASS (no DB required)
  - `shouldReturnUp_whenHealthEndpointCalled` ✅
  - `shouldAllowCors_whenOriginIsLocalhost3000` ✅
  - `shouldDenyCors_whenOriginIsUnknown` ✅
- `AiSourceApplicationIT` (`@SpringBootTest`) — 3/3 PASS (run with `-Dit.enabled=true`; requires Docker Compose stack)

### Issues Resolved
1. Spring AI switched from `spring-ai-starter-model-openai` (GitHub Models — no API access) to `spring-ai-starter-model-ollama`
2. Spring AI version: confirmed `1.1.7` on Maven Central (not `1.0.0` as initially planned)
3. pgvector `PGvector.addVectorType()` takes `java.sql.Connection` directly (no `unwrap()` needed)
4. PostgreSQL driver must be `compile` scope (not `runtime`) — needed for `PGvector` at compile time
5. Vector dimension is 1024 (mxbai-embed-large output) — not 1536 as originally planned

---

## Phase 2: Database Schema (Flyway DDL) — COMPLETE (2026-05-24)

### Delivered
- `db/migration/V1__create_extensions.sql` — `CREATE EXTENSION IF NOT EXISTS vector`
- `db/migration/V2__create_classifications.sql` — `classifications` table
- `db/migration/V3__create_tags.sql` — `tags` table
- `db/migration/V4__create_sources.sql` — `sources` table with `VECTOR(1024)` embedding column + 3 B-tree indexes
- `db/migration/V5__create_source_tags.sql` — `source_tags` join table
- `db/migration/V6__create_ingestion_jobs.sql` — `ingestion_status` ENUM + `ingestion_jobs` table
- `db/testdata/V7__test_data.sql` — 3 classifications, 5 tags, 2 sample sources
- Flyway enabled in all profiles (`application.yml`, `application-dev.yml`, `application-test.yml`)
- Dev + test profiles: `locations: classpath:db/migration,classpath:db/testdata`
- Test profile: `clean-on-validation-error: false` (deprecated property retained as documentation), `ddl-auto: validate`
- Docker Compose stack confirmed as runtime environment: `pgvector/pgvector:pg18`, port `5432:5432`
- Init script `docker/initdb/01_init.sql` creates DBs and users automatically on first container start

### Notes
- No vector index in V4 — add IVFFlat manually if collection exceeds ~5,000 rows
- Flyway warns PG 18 is newer than tested ceiling (PG 17) — no functional issues observed
- Windows standalone PostgreSQL service must be stopped/disabled to avoid port 5432 conflict with Docker

---

## Phase 3: Domain/Entity Layer — COMPLETE (2026-05-24)

### Delivered
- `domain/IngestionStatus.java` — enum: PENDING, RUNNING, COMPLETED, FAILED, CANCELLED
- `domain/Classification.java` — `@Entity`, `@PrePersist`/`@PreUpdate` timestamps, manual equals/hashCode by id
- `domain/Tag.java` — `@Entity`, `@PrePersist` timestamp, manual equals/hashCode by id
- `domain/Source.java` — `@Entity`, `VECTOR(1024)` embedding, `@ManyToOne` classification, `@ManyToMany` tags with `@Builder.Default`, `@Column(name = "is_read")` explicit mapping, manual equals/hashCode by id
- `domain/IngestionJob.java` — `@Entity`, `@Enumerated(STRING)` on native PG enum, `incrementProcessed()` / `incrementFailed(String)` helpers

### Tests (written before entities — TDD)
- `SourceEntityTest` — 5/5 PASS
- `IngestionJobTest` — 4/4 PASS

### Design Notes
- `@Column(name = "is_read")` explicit on `Source.isRead` — avoids Hibernate ambiguity with JavaBeans `is`-prefix convention on boolean fields
- `@Builder.Default` on `Source.tags` — prevents Lombok builder from setting collection to null
- `@Column(columnDefinition = "ingestion_status")` on `IngestionJob.status` — tells Hibernate the native PG enum type name
- `@PrePersist` / `@PreUpdate` methods are package-private (accessible from same-package tests without reflection)

---

## Phase 4: Repository Layer — COMPLETE (2026-05-24)

### Delivered
- `repository/SourceRepository.java` — `search()` (JPQL, LIKE filter on title/summary, classification, isRead), `findSimilarByEmbedding()` (native pgvector `<=>` cosine distance), `findByClassificationId()`, `findByIsRead()`, `existsByUrl()`
- `repository/ClassificationRepository.java` — `findByNameIgnoreCase()`, `findAllWithSourceCount()` (LEFT JOIN count projection)
- `repository/TagRepository.java` — `findByNameIgnoreCase()`
- `repository/IngestionJobRepository.java` — `findFirstByStatusInOrderByCreatedAtDesc()`
- `converter/FloatArrayConverter.java` — `AttributeConverter<float[], String>` for pgvector round-trip; static `toVectorString()` helper
- `domain/Source.java` updated — `@ColumnTransformer(write = "CAST(? AS vector)")` added to `embedding` field; `@Enumerated(EnumType.STRING)` kept as VARCHAR(20) via V8 migration
- `db/migration/V8__alter_ingestion_status_to_varchar.sql` — drop DEFAULT → `ALTER TYPE` to `VARCHAR(20)` → restore DEFAULT → `DROP TYPE ingestion_status`

### Tests
- `SourceRepositoryIT` — 6/6 PASS (text search, no match, classification filter, embedding similarity, existsByUrl true/false)
- `ClassificationRepositoryIT` — 3/3 PASS
- `IngestionJobRepositoryIT` — 2/2 PASS
- `TagRepositoryIT` — 2/2 PASS
- Total new IT tests: 13 | Cumulative: 28/28 (12 unit + 16 IT)

### Issues Resolved
1. `column "embedding" is of type vector but expression is of type character varying` — `FloatArrayConverter` returns String; PostgreSQL won't auto-cast VARCHAR → vector. Fix: `@ColumnTransformer(write = "CAST(? AS vector)")`
2. `column "status" is of type ingestion_status but expression is of type character varying` — native PG ENUM type incompatible with Hibernate `@Enumerated(STRING)`. Fix: V8 migration converts to VARCHAR(20); V8 itself required dropping the column DEFAULT first (DEFAULT depended on the type)
3. `function lower(bytea) does not exist` — Hibernate 6 infers null String JPQL parameter as `bytea`. Fix: changed `search()` parameter from nullable `query` to always-non-null `queryPattern` pre-formatted by caller (`%` = all, `%term%` = filtered)
4. `NULL LIKE '%'` evaluates to NULL in SQL — rows with null title/summary excluded from match-all searches. Fix: `LOWER(COALESCE(s.title, '')) LIKE :queryPattern`

---

## Phase 5: Service Layer — COMPLETE (2026-05-24)

### Delivered
- `exception/ContentFetchException.java`, `AiProcessingException.java`, `IngestionException.java`, `SourceNotFoundException.java`
- `dto/response/SourceResponse.java`, `TagResponse.java`, `ClassificationResponse.java`, `OverviewCategoryResponse.java`, `PagedResponse.java`, `IngestionStatusResponse.java`
- `dto/request/SourceUpdateRequest.java`
- `dto/mapper/SourceMapper.java` — static `toResponse()`, `toPagedResponse()`, `toStatusResponse()`
- `config/PlaywrightConfig.java` — `@ConditionalOnProperty(name="app.playwright.enabled", havingValue="true")` so tests/CI don't need browser binaries
- `service/ExtractedContent.java` — record(title, text)
- `service/ContentFetchService.java` — RestClient GET → Jsoup → Playwright fallback (below min-content-chars threshold)
- `service/AiSummaryService.java` — ChatClient brief/detailed/tags/classification; bounded retry loop
- `service/EmbeddingService.java` — EmbeddingModel.embed(); returns null on persistent failure (source still saved)
- `service/TagService.java` — getAllTags, findOrCreate, deleteTag
- `service/ClassificationService.java` — getAllClassifications, getOverview (N+1 intentional at personal scale), findOrCreate, deleteClassification
- `service/SourceService.java` — search (queryPattern mapping), getById, update (partial — AI fields immutable), delete, findSimilar (empty if no embedding)
- `service/IngestionJobProcessor.java` — package-private `@Service`; owns `@Async runIngestion` + all `@Transactional` per-URL methods; extracted from IngestionService to avoid Spring AOP self-invocation limitation
- `service/IngestionService.java` — startIngestion (save-then-async), cancelIngestion, getStatus

### Tests (Mockito unit tests — no Spring context)
- `ContentFetchServiceTest` — 3/3 (non-HTML exception, truncation, Playwright fallback via spy)
- `AiSummaryServiceTest` — 2/2 (retry on failure, exception after all retries)
- `EmbeddingServiceTest` — 2/2 (successful embed, null return on failure)
- `TagServiceTest` — 3/3 (getAll, findOrCreate existing, findOrCreate new)
- `ClassificationServiceTest` — 3/3 (getAll, getOverview, findOrCreate new)
- `SourceServiceTest` — 4/4 (not found, no embedding for similar, blank-query pattern, keyword pattern)
- `IngestionServiceTest` — 5/5 (duplicate skip, fetch fail, AI fail, auto-apply AI suggestions, cancel job)
- Total new unit tests: 22 | Cumulative: 50/50 (34 unit + 16 IT)

### Design Decisions
- `IngestionJobProcessor` extracted as separate `@Service` so `@Async runIngestion` and `@Transactional processSingleUrl` are intercepted by Spring AOP proxies (self-invocation bypasses proxies)
- `PlaywrightConfig` is `@ConditionalOnProperty` so tests run without Playwright browser binaries installed; `ContentFetchService` takes `@Autowired(required=false) Playwright`
- `EmbeddingService` returns null on failure rather than throwing — embedding is optional; sources are still ingested and searchable by text
- `IngestionService.startIngestion` has no `@Transactional` — repository `save()` uses its own transaction so the commit completes before the async thread reads the job
- `SourceService.search()` converts null/blank query to `%` pattern at the service layer — LIKE pattern contract is explicit in the repository

---

---

## Phase 6: Controller Layer & DTOs — COMPLETE (2026-05-24)

### Delivered
- `dto/request/IngestionRequest.java` — `@NotEmpty List<@NotBlank @URL String> urls`
- `dto/request/TagRequest.java` — `@NotBlank String name`
- `dto/request/ClassificationRequest.java` — `@NotBlank String name, String description`
- `exception/ErrorResponse.java` — record: timestamp, status, error, message, path
- `exception/GlobalExceptionHandler.java` — `@RestControllerAdvice`: 400 (validation), 404 (SourceNotFound), 422 (ContentFetch/Ingestion), 502 (AiProcessing), 500 (catch-all)
- `controller/IngestionController.java` — `POST /start` (202), `POST /{id}/cancel` (200), `GET /{id}/status` (200)
- `controller/SourceController.java` — `GET /` (search + pagination), `GET /{id}`, `PUT /{id}`, `DELETE /{id}` (204), `GET /{id}/similar`
- `controller/TagController.java` — `GET /`, `POST /` (201), `DELETE /{id}` (204)
- `controller/ClassificationController.java` — `GET /`, `GET /overview`, `POST /` (201), `DELETE /{id}` (204)
- `service/ClassificationService.java` updated — added `createClassification(String name, String description)` to support the POST endpoint (distinct from `findOrCreate` used by ingestion)

### Tests (TDD — written before controllers)
- `IngestionControllerTest` — 4/4 PASS (202 start, 400 empty list, 400 invalid URL, 200 cancel)
- `SourceControllerTest` — 4/4 PASS (paged search, 404 not found, 204 delete, 200 update)
- `TagControllerTest` — 3/3 PASS (list all, 201 create, 204 delete)
- `ClassificationControllerTest` — 3/3 PASS (list all, 201 create, 204 delete)
- `GlobalExceptionHandlerTest` — 2/2 PASS (400 with field errors, 502 AI processing)
- Total new unit tests: 16 | Cumulative: 50/50 unit + 16 IT

### Design Decisions
- `SourceController.GET /` uses Spring's `Pageable` with `@PageableDefault(size=20, sort="dateAdded", direction=DESC)` — cleaner than manual `SearchRequest` binding
- `TagController.POST /` delegates to `TagService.findOrCreate()` — idempotent tag creation is correct for a personal app
- `ClassificationService.createClassification()` added as a distinct method from `findOrCreate()` so the user-facing API can set both name and description
- `GlobalExceptionHandler` uses `getAllErrors()` (not `getFieldErrors()`) for the 400 message to capture class-level constraint violations too

---

---

## Phase 7: Swagger / OpenAPI — COMPLETE (2026-05-24)

### Delivered
- `config/OpenApiConfig.java` — `@OpenAPIDefinition`: title "AI Source Retrieval API", version "1.0", description; Springdoc exposes `/v3/api-docs` and `/api/swagger-ui.html` automatically
- All 4 controllers annotated: `@Tag` at class level + `@Operation`/`@ApiResponse`/`@ApiResponses` per endpoint
- All request DTOs annotated with `@Schema` on record components: `IngestionRequest`, `TagRequest`, `ClassificationRequest`, `SourceUpdateRequest`
- All response DTOs annotated with `@Schema`: `SourceResponse`, `TagResponse`, `ClassificationResponse`, `OverviewCategoryResponse`, `PagedResponse`, `IngestionStatusResponse`
- `exception/ErrorResponse.java` annotated with `@Schema` — appears as the error schema in all 4xx/5xx `@ApiResponse` content specs
- Error response content documented on all non-2xx `@ApiResponse` annotations using `content = @Content(schema = @Schema(implementation = ErrorResponse.class))`
- Class-level Javadoc added to all 4 controllers (AGENTS.md §D.2 requirement)

### Design Decisions
- `ErrorResponse` referenced explicitly in `content = @Content(...)` on error `@ApiResponse` annotations — makes Swagger UI show the error schema rather than an empty body
- Spring's `@RequestBody` and Springdoc's `@io.swagger.v3.oas.annotations.parameters.RequestBody` have the same simple name; avoided the naming conflict by relying on Springdoc's automatic request body schema inference from `@Schema`-annotated DTO records (same result, no import clash)
- No new tests required — Swagger annotations are documentation metadata only; existing 50/50 tests continue to pass

---

## Phase 8 + 9: React Frontend + Frontend Tests — COMPLETE (2026-05-25)

### Delivered

**Project setup**
- `frontend/package.json` — Vite 8, React 19, React Bootstrap 2, Axios, React Router DOM 7, React Icons 5; Vitest 4, @testing-library/react 16, msw 2, jsdom (installed as peer dep for Vitest 4)
- `frontend/vite.config.js` — Vite proxy `/api` → `http://localhost:8080`; Vitest jsdom + globals + setupFiles
- `frontend/index.html` — title updated to "AI Source Retrieval"

**Test infrastructure (TDD)**
- `src/test-setup.js` — `@testing-library/jest-dom` import; MSW server lifecycle (beforeAll/afterEach/afterAll)
- `src/mocks/handlers.js` — MSW v2 handlers for all API endpoints (ingestion, sources, tags, classifications, overview)
- `src/mocks/server.js` — `setupServer(...handlers)` export

**API service**
- `src/api/apiService.js` — Axios instance (`baseURL: '/api/source-retrieval'`); error interceptor extracts `error.response?.data?.message`; exports: `startIngestion`, `cancelIngestion`, `getIngestionStatus`, `searchSources`, `getSource`, `updateSource`, `deleteSource`, `getSimilarSources`, `getTags`, `createTag`, `deleteTag`, `getClassifications`, `getOverview`, `createClassification`, `deleteClassification`
- `src/api/apiService.test.js` — 3 MSW-based tests (correct endpoint, 400 error extraction, paged sources)

**Layout**
- `src/NavBar.jsx` — Bootstrap Navbar; `activeTab`/`onTabChange` props; three Nav.Links
- `src/NavBar.test.jsx` — 2 tests (renders all links, calls onTabChange on click)
- `src/theme.css` — dark Bootstrap theme (CSS custom properties override)
- `src/App.jsx` — manages `activeTab` state; renders NavBar + DashboardPage
- `src/main.jsx` — Bootstrap CSS import, theme.css import, StrictMode render
- `src/DashboardPage.jsx` — conditional render of IngestionTab | SourcesTab | OverviewTab based on `activeTab` prop

**Ingestion tab**
- `src/IngestionTab.jsx` — textarea input; parse URLs (split on `\n` or `,`); `startIngestion` → `setInterval` 3s polling → `getIngestionStatus`; TERMINAL set stops polling; ProgressBar + Cancel button while PENDING/RUNNING; success Alert on COMPLETED; danger Alert on error
- `src/IngestionTab.test.jsx` — 6 tests (hide cancel, show progressbar, show cancel, update progressbar, success alert, error alert)

**Sources tab + modals**
- `src/ConfirmModal.jsx` — "Delete"/"Cancel" buttons; accessible `role="button" name=/^delete$/i`
- `src/SourceEditModal.jsx` — textarea for notes; `aria-label="Notes"`
- `src/TagModal.jsx` — checkboxes for existing tags + new tag text input; `aria-label="New tag name"`
- `src/ClassificationModal.jsx` — Form.Select; `aria-label="Classification"`
- `src/SourcesTab.jsx` — search + filter row (debounced 300ms); Table with expandable rows; action buttons (toggle read, edit notes, edit tags, set classification, delete); Pagination; all 4 modals
- `src/SourcesTab.test.jsx` — 6 tests (load on mount, filter with debounce, open edit modal, delete confirmed, delete cancelled, toggle read)

**Overview tab**
- `src/OverviewTab.jsx` — `getOverview()` on mount; Card per category (name + sourceCount Badge); Table with title (clickable) + briefSummary + tag Badges; empty state text; detail Modal on title click
- `src/OverviewTab.test.jsx` — 4 tests (category cards with counts, detail modal on click, tag badges, empty state)

### Tests
- `NavBar.test.jsx` — 2/2 PASS
- `apiService.test.js` — 3/3 PASS
- `IngestionTab.test.jsx` — 6/6 PASS
- `SourcesTab.test.jsx` — 6/6 PASS
- `OverviewTab.test.jsx` — 4/4 PASS
- **Total: 21/21 frontend tests PASS**

### Issues Resolved
1. `jsdom` missing — became a peer dependency in Vitest 4.x; installed explicitly (`npm install jsdom --save-dev`)
2. Fake timer leakage in SourcesTab tests — `vi.useFakeTimers()` at start of test ran before initial `waitFor`, causing `waitFor` internal `setTimeout` retries to freeze. Fix: activate fake timers AFTER initial async load; add `afterEach(() => vi.useRealTimers())`
3. `waitFor` with fake timers hanging in IngestionTab tests — `waitFor` polls via `setTimeout` which is frozen with fake timers. Fix: replaced `await waitFor(...)` with `await act(async () => {})` (flush Promise microtasks) + synchronous assertion

### Design Decisions
- `App.jsx` manages `activeTab` state (no BrowserRouter) — NavBar's onClick-callback approach (not React Router Links) means a Router is not needed
- `DashboardPage` uses conditional rendering instead of `<Tab.Container>` — simpler given tab state is in the parent
- `vi.mock('./api/apiService')` per test file (not MSW) for component tests — isolates components from network; MSW kept for apiService unit tests only

---

## Phase 10: Documentation — COMPLETE (2026-05-25)

### Delivered
- `docs/design/DESIGN.md` — All architectural decisions from all phases in DECISION/REASON/TIMESTAMP/AUTHOR format (30 decisions across Phases 1–9)
- `docs/design/RUN.md` — Complete build, test, and run instructions for backend and frontend; prerequisites table; IDE setup; troubleshooting guide
- `docs/design/DOCKER_CONFIG.md` — Multi-stage Dockerfile template (manual apply per AGENTS §4.1A); Docker run command; Compose app service snippet; environment variable reference
- `docs/design/API_EXAMPLES.md` — JSON examples for all 14 endpoints; success paths + top 3 error scenarios per endpoint; cURL commands
- `docs/design/SECURITY.md` — Security policy: no-auth rationale, CORS config, input validation, SQL injection prevention, logging PII policy, network exposure notes
- `docs/design/SECURITY_HARDENING.md` — Implemented hardening measures table
- `docs/design/DEPLOYMENT.md` — Pre-deployment checklist, local dev deployment, Docker deployment, post-deployment verification, monitoring, backup/restore, production considerations
- `docs/design/MEMORY.md` — Updated to reflect all phases complete
- `docs/plans/3_detailed_plan_reviewed.md` — Updated status to COMPLETE; all approval checkpoints marked

---

## Project Complete

All 10 phases of the AI Source Retrieval application are delivered.

| Metric | Value |
|---|---|
| Backend unit tests | 50 |
| Backend integration tests | 16 |
| Frontend tests | 21 |
| **Total tests** | **87** |
| Backend | Spring Boot 3.4.1 + Java 21 |
| Frontend | React 19 + Vite 8 |
| AI | Ollama (llama3.2 + mxbai-embed-large) |
| Database | PostgreSQL 18 + pgvector |
| API docs | Springdoc OpenAPI 2.6.0 at `/api/swagger-ui.html` |
