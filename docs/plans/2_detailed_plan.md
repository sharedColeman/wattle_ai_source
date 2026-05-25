# Detailed Implementation Plan: AI Source Retrieval Application

**Author**: AI Agent (Claude Opus 4.7)
**Date**: 2026-05-23
**Based On**: `docs/plans/1_source_retrieval_basic_setup_plan.md`
**Status**: Pending Approval
**Plan Reference**: `docs/design/MEMORY.md`

---

## Overview

A personal Spring Boot + React web application that:
1. Ingests comma-delimited lists of web addresses
2. Uses Claude AI to summarise the content (brief 2-line + detailed 1-page)
3. Stores content (summaries, tags, classification, URL, full content, vector embeddings) in PostgreSQL with the pgvector extension
4. Provides a React dashboard UI to view, search, tag, classify and annotate sources

---

## Technology Stack

| Layer | Technology | Version |
|-------|-----------|---------|
| Language | Java | 21 (Adoptium) |
| Framework | Spring Boot | 3.5.x (latest) |
| Build | Maven | 3.9.x |
| Database | PostgreSQL + pgvector | 15+ |
| Persistence | Spring Data JPA / Hibernate | via Spring Boot BOM |
| AI | Spring AI (Claude Anthropic) | latest compatible |
| Frontend | React | 18.x LTS |
| Bundler | Vite | latest |
| HTTP Client | Axios | latest |
| UI Library | React Bootstrap | latest |
| Routing | React Router | v6 |
| Icons | React Icons | latest |
| Logging | Log4j2 | via Spring Boot BOM |
| API Docs | Springdoc OpenAPI 3.0 | latest |
| Containerization | Docker + Spring Boot Maven plugin | latest |

---

## Package & Directory Structure

```
ai-source/
├── pom.xml                          (root - Spring Boot parent)
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── coleman/demo/ai/source/retrieval/
│   │   │       ├── AiSourceApplication.java
│   │   │       ├── config/
│   │   │       │   ├── AiConfig.java
│   │   │       │   └── WebConfig.java              (CORS)
│   │   │       ├── controller/
│   │   │       │   ├── SourceController.java
│   │   │       │   ├── IngestionController.java
│   │   │       │   ├── TagController.java
│   │   │       │   └── ClassificationController.java
│   │   │       ├── dto/
│   │   │       │   ├── request/
│   │   │       │   │   ├── IngestionRequest.java
│   │   │       │   │   ├── SourceUpdateRequest.java
│   │   │       │   │   └── SearchRequest.java
│   │   │       │   ├── response/
│   │   │       │   │   ├── SourceResponse.java
│   │   │       │   │   ├── IngestionStatusResponse.java
│   │   │       │   │   ├── TagResponse.java
│   │   │       │   │   ├── ClassificationResponse.java
│   │   │       │   │   └── PagedResponse.java
│   │   │       │   └── mapper/
│   │   │       │       └── SourceMapper.java
│   │   │       ├── domain/
│   │   │       │   ├── Source.java
│   │   │       │   ├── Tag.java
│   │   │       │   ├── Classification.java
│   │   │       │   └── IngestionJob.java
│   │   │       ├── exception/
│   │   │       │   ├── GlobalExceptionHandler.java
│   │   │       │   ├── ErrorResponse.java
│   │   │       │   ├── IngestionException.java
│   │   │       │   ├── SourceNotFoundException.java
│   │   │       │   └── AiProcessingException.java
│   │   │       ├── repository/
│   │   │       │   ├── SourceRepository.java
│   │   │       │   ├── TagRepository.java
│   │   │       │   ├── ClassificationRepository.java
│   │   │       │   └── IngestionJobRepository.java
│   │   │       └── service/
│   │   │           ├── SourceService.java
│   │   │           ├── IngestionService.java
│   │   │           ├── AiSummaryService.java
│   │   │           ├── EmbeddingService.java
│   │   │           ├── TagService.java
│   │   │           └── ClassificationService.java
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       ├── application-test.yml
│   │       ├── log4j2.xml
│   │       └── db/
│   │           └── migration/
│   │               ├── V1__create_extensions.sql
│   │               ├── V2__create_classifications.sql
│   │               ├── V3__create_tags.sql
│   │               ├── V4__create_sources.sql
│   │               ├── V5__create_source_tags.sql
│   │               ├── V6__create_ingestion_jobs.sql
│   │               └── V7__test_data.sql
│   └── test/
│       └── java/
│           └── coleman/demo/ai/source/retrieval/
│               ├── controller/       (integration tests - MockMVC)
│               ├── service/          (unit tests - Mockito)
│               └── repository/       (data layer tests)
└── frontend/
    ├── package.json
    ├── vite.config.js
    ├── src/
    │   ├── main.jsx
    │   ├── App.jsx
    │   ├── theme.css
    │   ├── services/
    │   │   └── apiService.js
    │   ├── components/
    │   │   ├── layout/
    │   │   │   └── NavBar.jsx
    │   │   ├── shared/
    │   │   │   ├── ConfirmModal.jsx
    │   │   │   ├── ErrorAlert.jsx
    │   │   │   └── LoadingBar.jsx
    │   │   ├── ingestion/
    │   │   │   └── IngestionTab.jsx
    │   │   ├── sources/
    │   │   │   ├── SourcesTab.jsx
    │   │   │   ├── SourceCard.jsx
    │   │   │   ├── SourceEditModal.jsx
    │   │   │   ├── TagModal.jsx
    │   │   │   └── ClassificationModal.jsx
    │   │   └── overview/
    │   │       └── OverviewTab.jsx
    │   └── __tests__/
│           ├── IngestionTab.test.jsx
│           ├── SourcesTab.test.jsx
│           └── OverviewTab.test.jsx
    └── index.html
```

---

## Implementation Phases

> **Token Management**: Each phase requires explicit user approval before starting.
> After implementing each phase, update `docs/design/MEMORY.md` and `docs/design/IMPLEMENTATION_LOG.md`.
> At 90% token usage — stop, update all relevant docs, and await restart.

---

### Phase 1: Project Foundation & Maven Setup

**Goal**: Establish a working, buildable Spring Boot skeleton with Docker support.

**Deliverables**:

#### 1.1 Update `pom.xml`
- Add `spring-boot-starter-parent` 3.5.x as parent
- Properties: Java 21, UTF-8 encoding
- Dependencies:
  - `spring-boot-starter-web`
  - `spring-boot-starter-data-jpa`
  - `spring-boot-starter-actuator` (health check)
  - `postgresql` (JDBC driver)
  - `lombok`
  - `spring-ai-anthropic-spring-boot-starter` (Spring AI for Claude)
  - `springdoc-openapi-starter-webmvc-ui` (Swagger)
  - `flywaydb/flyway-core` + `flyway-database-postgresql` (migrations)
  - `spring-boot-starter-test` (test scope)
  - `mockito-core` (test scope)
- Plugins:
  - `spring-boot-maven-plugin` (with Docker image build support)
  - Maven Surefire plugin for tests

> **Confirm with user before editing pom.xml** (per AGENTS.md §C.3.2)

#### 1.2 Application Entry Point
- `AiSourceApplication.java` — annotated `@SpringBootApplication`

#### 1.3 Configuration Files
- `application.yml` — shared config
  - Base path: `/api/source-retrieval/`
  - Springdoc path: `/api/swagger-ui.html`
  - Actuator health endpoint enabled
- `application-dev.yml` — dev profile
  - DataSource: localhost:5432, db `ai_source_dev`, user `ai_dev_user`, password `dev_pass_2024`
  - Flyway: enabled, baseline on migrate
  - Spring AI Anthropic API key: `${ANTHROPIC_API_KEY}` (from env var)
  - Logging: DEBUG for `coleman.demo`
- `application-test.yml` — test profile
  - DataSource: localhost:5432, db `ai_source_test`, user `ai_test_user`, password `test_pass_2024`
  - Flyway: enabled, clean-on-validate
  - Spring AI: mock client enabled
  - Logging: WARN (reduce noise)
- `log4j2.xml` — Log4j2 config
  - Console appender with pattern including timestamp, level, logger, message
  - File appender: `logs/ai-source.log` (rolling daily, keep 7 days)
  - INFO level for `coleman.demo`, WARN for Spring internals

#### 1.4 CORS Configuration
- `WebConfig.java` — allow `http://localhost:3000` for all `/api/**` endpoints

#### 1.5 Health Check
- Actuator `/actuator/health` endpoint
- Custom health indicator confirming DB connectivity

#### 1.6 Docker
- `Dockerfile` — multi-stage build (note: AI cannot create this; provide for manual application per AGENTS.md §4.1A)
- Provide Docker run instructions in `docs/design/DOCKER_CONFIG.md`

**Design Decisions to Record**:
- Spring Boot 3.5.x: latest stable LTS
- Flyway over Liquibase: simpler SQL-based migration fits team preference
- Log4j2 over Logback: explicitly required by AGENTS.md §D.7
- ANTHROPIC_API_KEY via environment variable: avoids hardcoding secrets

---

### Phase 2: Database Schema (Flyway DDL)

**Goal**: Full production-grade PostgreSQL schema with pgvector extension.

**All SQL must comply with AGENTS.md §D.4 naming conventions.**

#### 2.1 `V1__create_extensions.sql`
```sql
CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS pg_trgm; -- for trigram full-text search
```

#### 2.2 `V2__create_classifications.sql`
```sql
CREATE TABLE classifications (
  id           BIGSERIAL,
  name         VARCHAR(100) NOT NULL,
  description  TEXT,
  created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
  CONSTRAINT classifications_pk_id PRIMARY KEY (id),
  CONSTRAINT classifications_unq_name UNIQUE (name)
);
```

#### 2.3 `V3__create_tags.sql`
```sql
CREATE TABLE tags (
  id         BIGSERIAL,
  name       VARCHAR(100) NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  CONSTRAINT tags_pk_id PRIMARY KEY (id),
  CONSTRAINT tags_unq_name UNIQUE (name)
);
```

#### 2.4 `V4__create_sources.sql`
```sql
CREATE TABLE sources (
  id                 BIGSERIAL,
  url                TEXT NOT NULL,
  title              VARCHAR(500),
  brief_summary      TEXT,
  detailed_summary   TEXT,
  full_content       TEXT,
  classification_id  BIGINT,
  is_read            BOOLEAN NOT NULL DEFAULT FALSE,
  notes              TEXT,
  embedding          VECTOR(1536),      -- OpenAI/Claude embedding dimensions
  date_added         TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
  CONSTRAINT sources_pk_id          PRIMARY KEY (id),
  CONSTRAINT sources_unq_url        UNIQUE (url),
  CONSTRAINT sources_fk_classification
    FOREIGN KEY (classification_id) REFERENCES classifications(id)
    ON DELETE SET NULL
);

CREATE INDEX sources_idx_classification_id ON sources (classification_id);
CREATE INDEX sources_idx_date_added        ON sources (date_added DESC);
CREATE INDEX sources_idx_is_read           ON sources (is_read);
-- pgvector HNSW index for fast approximate nearest-neighbour search
CREATE INDEX sources_idx_embedding ON sources USING hnsw (embedding vector_cosine_ops);
-- trigram index for full-text substring search
CREATE INDEX sources_idx_title_trgm    ON sources USING gin (title gin_trgm_ops);
CREATE INDEX sources_idx_summary_trgm  ON sources USING gin (brief_summary gin_trgm_ops);
```

#### 2.5 `V5__create_source_tags.sql`
```sql
CREATE TABLE source_tags (
  source_id BIGINT NOT NULL,
  tag_id    BIGINT NOT NULL,
  CONSTRAINT source_tags_pk_source_id_tag_id PRIMARY KEY (source_id, tag_id),
  CONSTRAINT source_tags_fk_source FOREIGN KEY (source_id) REFERENCES sources(id) ON DELETE CASCADE,
  CONSTRAINT source_tags_fk_tag    FOREIGN KEY (tag_id)    REFERENCES tags(id)    ON DELETE CASCADE
);
```

#### 2.6 `V6__create_ingestion_jobs.sql`
```sql
CREATE TYPE ingestion_status AS ENUM ('PENDING', 'RUNNING', 'COMPLETED', 'FAILED', 'CANCELLED');

CREATE TABLE ingestion_jobs (
  id            BIGSERIAL,
  status        ingestion_status NOT NULL DEFAULT 'PENDING',
  total_urls    INT NOT NULL DEFAULT 0,
  processed     INT NOT NULL DEFAULT 0,
  failed_count  INT NOT NULL DEFAULT 0,
  error_message TEXT,
  started_at    TIMESTAMPTZ,
  completed_at  TIMESTAMPTZ,
  created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
  CONSTRAINT ingestion_jobs_pk_id PRIMARY KEY (id)
);
```

#### 2.7 `V7__test_data.sql`
- Insert 3 sample classifications (Technology, Science, Finance)
- Insert 5 sample tags (AI, Java, Database, Security, Cloud)
- Insert 2 sample sources demonstrating the full data shape
- Only active in `dev` and `test` profiles (use Flyway placeholders or profile-aware script)

**Design Decisions to Record**:
- `VECTOR(1536)`: Claude/OpenAI embedding dimension; configurable via property if dimension changes
- HNSW index: best-in-class for high-dimensional approximate nearest-neighbour
- `pg_trgm` + GIN: enables fast `ILIKE` / `%pattern%` text search without full-text complexity
- `ingestion_status` as ENUM: type-safe, self-documenting, avoids magic strings

---

### Phase 3: Domain (Entity) Layer

**Goal**: JPA entities matching the DDL exactly.

> **Write tests first** (AGENTS.md §D.3 — TDD)

#### 3.1 Entities

**`Source.java`**
- `@Entity @Table(name = "sources")`
- Fields: id, url, title, briefSummary, detailedSummary, fullContent, classification (ManyToOne), isRead, notes, embedding (float[]), dateAdded, updatedAt, tags (ManyToMany via source_tags)
- `@PrePersist` / `@PreUpdate` for `updatedAt`
- No direct Lombok `@Data` on entities — use `@Getter @Setter @NoArgsConstructor @Builder`

**`Tag.java`**
- `@Entity @Table(name = "tags")`
- Fields: id, name, createdAt

**`Classification.java`**
- `@Entity @Table(name = "classifications")`
- Fields: id, name, description, createdAt, updatedAt

**`IngestionJob.java`**
- `@Entity @Table(name = "ingestion_jobs")`
- Fields: id, status (enum), totalUrls, processed, failedCount, errorMessage, startedAt, completedAt, createdAt
- `IngestionStatus` Java enum: PENDING, RUNNING, COMPLETED, FAILED, CANCELLED

**Vector Handling**:
- Store embedding as `float[]` in Java; map using `@Column(columnDefinition = "vector(1536)")`
- Consider a JPA `AttributeConverter` for `float[]` ↔ PostgreSQL `vector` type

**Design Decisions to Record**:
- Avoid `@Data` on JPA entities: prevents bidirectional `hashCode`/`equals` stack overflows
- `@Builder` for test data construction
- `AttributeConverter` for pgvector: allows clean Java types without custom SQL types

---

### Phase 4: Repository Layer

**Goal**: Spring Data JPA repositories with custom vector/text search queries.

#### 4.1 Repositories

**`SourceRepository.java`** — `JpaRepository<Source, Long>`
```java
// Trigram text search
Page<Source> findByBriefSummaryContainingIgnoreCaseOrTitleContainingIgnoreCase(
    String summary, String title, Pageable pageable);

// Filter by classification
Page<Source> findByClassificationId(Long classificationId, Pageable pageable);

// Filter by is_read
Page<Source> findByIsRead(boolean isRead, Pageable pageable);

// Vector similarity search (native query)
@Query(value = """
    SELECT * FROM sources
    ORDER BY embedding <=> CAST(:embedding AS vector)
    LIMIT :limit
    """, nativeQuery = true)
List<Source> findSimilarByEmbedding(float[] embedding, int limit);
```

**`TagRepository.java`** — `JpaRepository<Tag, Long>`
- `Optional<Tag> findByNameIgnoreCase(String name)`

**`ClassificationRepository.java`** — `JpaRepository<Classification, Long>`
- `Optional<Classification> findByNameIgnoreCase(String name)`

**`IngestionJobRepository.java`** — `JpaRepository<IngestionJob, Long>`
- `Optional<IngestionJob> findFirstByStatusOrderByCreatedAtDesc(IngestionStatus status)`

---

### Phase 5: Service Layer

**Goal**: Business logic, AI integration, transaction management.

#### 5.1 `AiSummaryService.java`
Wraps Spring AI `ChatClient` (Anthropic Claude):
- `BriefSummary generateBriefSummary(String content, String url)` — 2-line summary
- `String generateDetailedSummary(String content, String url)` — 1-page summary
- `List<String> suggestTags(String content)` — suggests relevant tags
- `String suggestClassification(String content)` — suggests classification

Prompt templates stored as resource files (`classpath:prompts/*.st`) using Spring AI `PromptTemplate`.

#### 5.2 `EmbeddingService.java`
- `float[] embed(String text)` — calls Spring AI `EmbeddingModel` (Anthropic/OpenAI)
- Handles retry on rate limit (Spring Retry with exponential backoff)

#### 5.3 `IngestionService.java`
- `IngestionJob startIngestion(List<String> urls)` — creates an `IngestionJob`, launches async processing
- `void cancelIngestion(Long jobId)` — marks job CANCELLED, interrupts async thread
- `IngestionStatusResponse getStatus(Long jobId)` — returns current job progress
- Async processing (via `@Async` + `ThreadPoolTaskExecutor`):
  1. For each URL: fetch page content (HTTP GET via `RestTemplate`)
  2. Sanitise/trim content
  3. Call `AiSummaryService` for brief + detailed summaries
  4. Call `EmbeddingService` for vector embedding
  5. Auto-suggest tags and classification from AI
  6. Save `Source` entity
  7. Update `IngestionJob.processed` counter
  8. On error: increment `failedCount`, log, continue with next URL

**Design Decision**: Async with progress tracking chosen over reactive streams — simpler for single-user personal app, progress visible via polling.

#### 5.4 `SourceService.java`
- `Page<SourceResponse> search(SearchRequest request, Pageable pageable)`
- `SourceResponse getById(Long id)`
- `SourceResponse update(Long id, SourceUpdateRequest request)` — edit notes, tags, classification, isRead
- `void delete(Long id)`
- `List<SourceResponse> findSimilar(Long sourceId, int limit)` — vector similarity

#### 5.5 `TagService.java`
- `List<TagResponse> getAllTags()`
- `TagResponse createTag(String name)`
- `void deleteTag(Long id)`

#### 5.6 `ClassificationService.java`
- `List<ClassificationResponse> getAllClassifications()`
- `ClassificationResponse createClassification(String name, String description)`
- `void deleteClassification(Long id)`

---

### Phase 6: Controller Layer & DTOs

**Goal**: REST API following `controller → service` rule; no entity exposure.

#### 6.1 Base URL: `/api/source-retrieval/`

#### 6.2 DTOs

**Request DTOs**:
- `IngestionRequest` — `List<String> urls` (validated: `@NotEmpty`, each URL `@URL`)
- `SourceUpdateRequest` — notes, tagIds, classificationId, isRead
- `SearchRequest` — query string, classificationId, isRead filter, page, size, sort

**Response DTOs**:
- `SourceResponse` — all source fields (no entity-internal data)
- `IngestionStatusResponse` — jobId, status, totalUrls, processed, failedCount, errorMessage
- `TagResponse` — id, name
- `ClassificationResponse` — id, name, description, sourceCount
- `PagedResponse<T>` — content list, page, size, totalElements, totalPages
- `ErrorResponse` — timestamp, status, error, message, path

**Mapper** (`SourceMapper.java`):
- Manual mappers (no MapStruct to avoid additional framework dependency per AGENTS.md §D.2)

#### 6.3 Controllers

**`IngestionController`** — `/api/source-retrieval/ingestion`
| Method | Path | Description |
|--------|------|-------------|
| POST | `/start` | Start ingestion job |
| POST | `/{jobId}/cancel` | Cancel running job |
| GET | `/{jobId}/status` | Get job progress |

**`SourceController`** — `/api/source-retrieval/sources`
| Method | Path | Description |
|--------|------|-------------|
| GET | `/` | Search/list sources (paginated) |
| GET | `/{id}` | Get source by ID |
| PUT | `/{id}` | Update source (notes, tags, classification, read status) |
| DELETE | `/{id}` | Delete source |
| GET | `/{id}/similar` | Find semantically similar sources |

**`TagController`** — `/api/source-retrieval/tags`
| Method | Path | Description |
|--------|------|-------------|
| GET | `/` | List all tags |
| POST | `/` | Create tag |
| DELETE | `/{id}` | Delete tag |

**`ClassificationController`** — `/api/source-retrieval/classifications`
| Method | Path | Description |
|--------|------|-------------|
| GET | `/` | List all classifications |
| POST | `/` | Create classification |
| DELETE | `/{id}` | Delete classification |

#### 6.4 Global Exception Handler
`GlobalExceptionHandler.java` (`@RestControllerAdvice`):
- `MethodArgumentNotValidException` → 400 with field-level validation errors
- `SourceNotFoundException` → 404
- `IngestionException` → 422
- `AiProcessingException` → 502
- `Exception` (catch-all) → 500

---

### Phase 7: Swagger / OpenAPI Documentation

**Goal**: Complete API docs at `/api/swagger-ui.html`.

- `springdoc-openapi-starter-webmvc-ui` dependency
- `OpenApiConfig.java` — `@OpenAPIDefinition` with title, version, description
- All controllers annotated with:
  - `@Tag` (controller level)
  - `@Operation` + `@ApiResponse` (method level)
  - `@Parameter` (query/path params)
  - `@Schema` (DTO fields)
  - `@RequestBody` (request DTOs)
- Examples for all HTTP methods: success path + top 3 error scenarios
- Expose `/v3/api-docs` automatically

---

### Phase 8: Backend Tests (TDD — Write Before Code)

> Tests written **before** implementation per AGENTS.md §D.3

#### 8.1 Unit Tests (Mockito)
Location: `src/test/java/.../service/`

- `AiSummaryServiceTest` — mock `ChatClient`, verify prompt structure and response parsing
- `IngestionServiceTest` — mock `AiSummaryService`, `EmbeddingService`, `SourceRepository`, `IngestionJobRepository`; verify happy path, cancellation, error-per-URL resilience
- `SourceServiceTest` — mock repository; test search, update, delete, similar-by-vector
- `TagServiceTest` / `ClassificationServiceTest` — basic CRUD

#### 8.2 Controller Integration Tests (MockMVC)
Location: `src/test/java/.../controller/`

- `IngestionControllerTest` — test start/cancel/status endpoints; mock `IngestionService`
- `SourceControllerTest` — test all CRUD + search; mock `SourceService`
- `TagControllerTest` / `ClassificationControllerTest`
- `GlobalExceptionHandlerTest` — verify correct HTTP status codes for each exception

Naming convention per AGENTS.md §D.3: `shouldX_whenY`

#### 8.3 Repository Tests
- `@DataJpaTest` with embedded PG or Testcontainers
- Test vector search native query
- Test pagination

---

### Phase 9: React Frontend

> Frontend placed in `frontend/` folder.

#### 9.1 Bootstrap React App

```bash
npm create vite@latest frontend -- --template react
cd frontend
npm install axios react-router-dom react-bootstrap bootstrap react-icons
```

**`vite.config.js`** — proxy `/api` → `http://localhost:8080`

#### 9.2 `apiService.js`
Central Axios instance:
- baseURL: `/api/source-retrieval/`
- `Content-Type: application/json`
- Response interceptor: extract `message` from `ErrorResponse`
- Exports:
  ```js
  startIngestion(urls)          // POST /ingestion/start
  cancelIngestion(jobId)        // POST /ingestion/{jobId}/cancel
  getIngestionStatus(jobId)     // GET  /ingestion/{jobId}/status
  searchSources(params)         // GET  /sources/
  getSource(id)                 // GET  /sources/{id}
  updateSource(id, data)        // PUT  /sources/{id}
  deleteSource(id)              // DELETE /sources/{id}
  getSimilarSources(id)         // GET  /sources/{id}/similar
  getTags()                     // GET  /tags/
  createTag(name)               // POST /tags/
  deleteTag(id)                 // DELETE /tags/{id}
  getClassifications()          // GET  /classifications/
  createClassification(data)    // POST /classifications/
  deleteClassification(id)      // DELETE /classifications/{id}
  ```

#### 9.3 `App.jsx`
- `BrowserRouter` with routes:
  - `/` → redirect to `/dashboard`
  - `/dashboard` → `DashboardPage` with 3 tabs
- Global Bootstrap theme import

#### 9.4 `theme.css`
Single CSS file — dark dashboard theme using Bootstrap CSS variables:
- Sidebar nav links styled with active indicator
- Card shadows and hover effects
- Progress bar theming
- Responsive breakpoints

#### 9.5 `NavBar.jsx`
- Top navbar with app title
- Left-side menu links to each tab: Source Ingestion | View/Search Sources | Overview

#### 9.6 Tab: Source Ingestion (`IngestionTab.jsx`)
State: `{ csvInput, jobId, status, progress, error }`

UI Elements:
- `<Form.Control as="textarea">` — paste CSV URLs
- OR file upload `<Form.Control type="file" accept=".csv">`
- **Start Ingestion** button → calls `startIngestion()`, sets `jobId`, begins polling
- **Cancel Ingestion** button (visible when running) → calls `cancelIngestion(jobId)`
- `<ProgressBar>` showing `processed/totalUrls * 100`
- `<Alert variant="danger">` for errors
- `<Alert variant="success">` on completion with count

Polling: `setInterval` every 2s while status is RUNNING/PENDING; clear on COMPLETED/FAILED/CANCELLED.

#### 9.7 Tab: View/Search Sources (`SourcesTab.jsx`)
State: `{ sources, page, totalPages, searchQuery, classificationFilter, isReadFilter, selectedSource }`

UI Elements:
- Search bar (`<Form.Control>`) — debounced 300ms → triggers `searchSources()`
- Filter dropdowns: Classification, Read Status
- `<Table>` displaying: Title, Brief Summary, Classification, Tags, Date Added, Read status, Actions
- Right-click context menu on each row:
  - **Read** — toggles isRead
  - **Edit** — opens `SourceEditModal`
  - **Add Tags** — opens `TagModal`
  - **Classify** — opens `ClassificationModal`
  - **Delete** — opens `ConfirmModal`
- `<SourceEditModal>` — edit notes; save via `updateSource()`
- `<TagModal>` — multi-select from existing tags, create new inline
- `<ClassificationModal>` — single-select classification
- `<ConfirmModal>` — "Are you sure?" before delete
- `<Pagination>` component at bottom

Each source row expandable to show: detailed summary, all tags, notes.

#### 9.8 Tab: Overview of Sources (`OverviewTab.jsx`)
State: `{ classifications, tags }`

UI Elements:
- For each classification: `<Card>` with classification name + source count badge
- Inside each card: table of article titles + brief summaries
- Clickable title → opens a `<Modal>` with detailed summary
- Tags displayed as `<Badge>` pills under each article

#### 9.9 Shared Components
- `ConfirmModal.jsx` — generic confirmation dialog
- `ErrorAlert.jsx` — dismissible alert for API errors
- `LoadingBar.jsx` — spinner + progress bar wrapper

---

### Phase 10: Frontend Tests

#### 10.1 Unit Tests (Vitest + React Testing Library)
Location: `frontend/src/__tests__/`

- `IngestionTab.test.jsx`:
  - `shouldDisplayProgressBar_whenIngestionStarts`
  - `shouldShowError_whenIngestionFails`
  - `shouldCancelIngestion_whenCancelButtonClicked`
- `SourcesTab.test.jsx`:
  - `shouldLoadSources_onMount`
  - `shouldFilterSources_whenSearchQueryChanges`
  - `shouldDeleteSource_whenConfirmed`
  - `shouldUpdateTags_whenTagModalSaved`
- `OverviewTab.test.jsx`:
  - `shouldDisplayCategoryCards_withSourceCount`
  - `shouldShowDetailedSummary_whenTitleClicked`

#### 10.2 Integration Tests (Mock Service Worker)
- `apiService.test.js` — test all API methods with MSW handlers
- Error handling: 400, 404, 500, network timeout

---

### Phase 11: Documentation Updates

After all phases complete, update:

1. **`docs/design/DESIGN.md`** — all architectural decisions in the prescribed format
2. **`docs/design/IMPLEMENTATION_LOG.md`** — phase-by-phase progress log
3. **`docs/design/MEMORY.md`** — concise current project state + original prompt reference
4. **`docs/design/DATABASE_SETUP.md`** — PostgreSQL + pgvector setup, Flyway migration guide
5. **`docs/design/RUN.md`** — build and run instructions (Maven, Docker, env vars)
6. **`docs/design/DOCKER_CONFIG.md`** — Docker image build and run configuration
7. **`docs/design/API_EXAMPLES.md`** — complete examples for all endpoints (success + top 3 errors)
8. **`docs/design/SECURITY.md`** — localhost-only policy, CORS config, no auth rationale
9. **`docs/design/DEPLOYMENT.md`** — pre-deployment checklist, local Docker, env setup

---

## Key Design Decisions Summary

| Decision | Choice | Rationale |
|----------|--------|-----------|
| AI Framework | Spring AI (Anthropic Claude) | Native Spring integration, per plan requirements |
| Embedding Dimensions | 1536 | Claude/OpenAI compatible; configurable via property |
| Vector Index | HNSW | Best performance for cosine similarity at scale |
| Text Search | `pg_trgm` + GIN | Faster than `LIKE` scan; no need for Elasticsearch at personal-app scale |
| Async Ingestion | `@Async` + polling | Simple, sufficient for single-user; avoids SSE/WebSocket complexity |
| Web Content Fetch | `RestTemplate` | Available in Spring Boot; sufficient for personal use |
| DTO Mapping | Manual mappers | No additional framework (MapStruct) needed per §D.2 |
| Logging | Log4j2 | Explicitly required by AGENTS.md §D.7 |
| Migration | Flyway | SQL-first; simpler than Liquibase for this project size |
| Security | None | Personal localhost app per requirements §5 |
| Frontend State | `useState` + `useEffect` | Per plan requirements; no Redux overhead needed |

---

## Approval Checkpoints

The following require explicit user approval before starting:

- [ ] **Phase 1** — pom.xml edit (AGENTS.md §C.3.2) + Docker file (AGENTS.md §4.1A: user must apply manually)
- [ ] **Phase 2** — DDL schema (review before Flyway applies)
- [ ] **Phase 3** — Entity layer implementation
- [ ] **Phase 4** — Repository layer implementation
- [ ] **Phase 5** — Service layer implementation
- [ ] **Phase 6** — Controller + DTO implementation
- [ ] **Phase 7** — Swagger documentation
- [ ] **Phase 8** — Backend tests
- [ ] **Phase 9** — Frontend implementation
- [ ] **Phase 10** — Frontend tests
- [ ] **Phase 11** — Documentation updates

---

## Risk Register & Devil's Advocate Considerations

| Risk | Likelihood | Mitigation |
|------|-----------|------------|
| pgvector HNSW index build time on large datasets | Low (personal app) | Acceptable; can tune `m` and `ef_construction` later |
| Spring AI Anthropic rate limits during bulk ingestion | Medium | Add retry with exponential backoff + configurable delay between URLs |
| Web page fetch failures (JS-rendered pages) | High | Log and skip; note in job failure count. JS rendering (Playwright) out of scope |
| Embedding API cost | Low (personal use) | Add token estimation before sending; log costs |
| Async thread pool exhaustion | Low | Configure `ThreadPoolTaskExecutor` with bounded queue + rejection handler |
| `float[]` ↔ pgvector type mapping issues | Medium | Thoroughly test `AttributeConverter`; fall back to native SQL string casting |
| React + Spring Boot CORS on Windows dev machine | Low | Covered by `WebConfig.java` + Vite proxy; document port requirements |

---

## Pre-Implementation Checklist

Before Phase 1 begins:
- [ ] PostgreSQL 15+ installed locally with `pgvector` extension available
- [ ] Anthropic API key obtained and set as `ANTHROPIC_API_KEY` environment variable
- [ ] Java 21 (Adoptium) installed and `JAVA_HOME` set
- [ ] Maven 3.9+ installed
- [ ] Node.js 20 LTS + npm installed (for frontend)
- [ ] Docker Desktop installed (for containerised run)
- [ ] User has confirmed acceptance of this plan

---

*Plan created: 2026-05-23 | Next action: User approval to proceed with Phase 1*
