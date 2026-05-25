# Reviewed Implementation Plan: AI Source Retrieval Application

**Author**: AI Agent (Claude Opus 4.7) — post-review revision
**Date**: 2026-05-23
**Based On**: `docs/plans/2_detailed_plan.md` + principal developer review
**Status**: COMPLETE — All phases 1–10 delivered
**Last updated**: 2026-05-25
**Plan Reference**: `docs/design/MEMORY.md`

---

## Implementation Progress

| Phase | Status | Tests passing | Completed |
|-------|--------|--------------|-----------|
| 1. Project Foundation | ✅ COMPLETE | 3 unit, 3 IT | 2026-05-23 |
| 2. Database Schema (Flyway DDL) | ✅ COMPLETE | 3 IT | 2026-05-24 |
| 3. Domain/Entity Layer | ✅ COMPLETE | 9 unit | 2026-05-24 |
| 4. Repository Layer | ✅ COMPLETE | 13 IT | 2026-05-24 |
| 5. Service Layer | ✅ COMPLETE | 22 unit | 2026-05-24 |
| 6. Controller + DTOs | ✅ COMPLETE | 16 unit | 2026-05-24 |
| 7. Swagger / OpenAPI | ✅ COMPLETE | — | 2026-05-24 |
| 8. React Frontend | ✅ COMPLETE | 21 frontend | 2026-05-25 |
| 9. Frontend Tests | ✅ COMPLETE | 21 frontend | 2026-05-25 |
| 10. Documentation | ⏳ Next | — | — |

### Deviations from original plan

| # | Original | Actual |
|---|---------|--------|
| D1 | Spring AI `spring-ai-starter-model-openai` (GitHub Models) | `spring-ai-starter-model-ollama` v1.1.7 — GitHub Models had no API access |
| D2 | Spring AI version `1.0.0-M6` | `1.1.7` (latest GA on Maven Central at time of implementation) |
| D3 | `PGvector.addVectorType(conn.unwrap(PGConnection.class))` | Takes `java.sql.Connection` directly — no unwrap needed |
| D4 | PostgreSQL driver `runtime` scope | `compile` scope — required for `PGvector` compile-time reference |
| D5 | Native Windows PostgreSQL install | Docker Compose `pgvector/pgvector:pg18`, init via `docker/initdb/01_init.sql` |
| D6 | Flyway `clean-on-validation-error: true` | Set to `false` — property deprecated in current Flyway version |
| D7 | `search()` param `query` (nullable String → JPQL CONCAT) | Renamed to `queryPattern` (pre-formatted LIKE pattern, always non-null: `%` = all, `%term%` = filtered) — avoids Hibernate 6 null-String → bytea type inference error |
| D8 | `LOWER(s.title) LIKE :queryPattern` | `LOWER(COALESCE(s.title, '')) LIKE :queryPattern` — `NULL LIKE '%'` evaluates to NULL in SQL, excluding rows with null title/summary on match-all searches |

---

## Review Summary — Changes from v1

| # | Finding | Action |
|---|---------|--------|
| 1 | No HTML extraction library | Added **Jsoup** (primary) + **Playwright Java** (fallback for JS pages) |
| 2 | No content length guard before AI call | Added 8,000-char truncation gate |
| 3 | pgvector type mapping unresolved | Added `com.pgvector:pgvector` library + explicit wiring |
| 4 | `@EnableAsync` missing | Added to `AsyncConfig.java` |
| 5 | Transaction scope wrong on async ingestion | Per-URL `@Transactional` on a delegate method |
| 6 | Duplicate URL behaviour undefined | Skip silently (user decision) |
| 7 | `RestTemplate` deprecated | Replaced with `RestClient` (Spring 6.1+) |
| 8 | Wrong Spring AI dependency for GitHub AI | Replaced with `spring-ai-starter-model-ollama` + Ollama local config |
| 9 | HNSW + pg_trgm overkill at personal scale | Removed both; use simple ILIKE + IVFFlat only when needed |
| 10 | Spring Retry dependency for one use case | Replaced with a simple bounded retry loop |
| 11 | `BriefSummary` return type asymmetry | Both AI methods return `String` |
| 12 | `ClassificationResponse.sourceCount` adds hidden query | Moved count to Overview endpoint only |
| 13 | Dual input method (textarea + file upload) | Textarea only (newline-separated URLs) |
| 14 | Right-click context menus — complex for personal app | Action buttons in Actions column (user decision) |
| 15 | Tests after all implementation — violates TDD | Tests written within each phase (write test, then code) |
| 16 | Flyway test data — "consider placeholders" not a decision | `spring.flyway.locations` per profile — concrete solution |
| 17 | Missing User-Agent header on URL fetch | Added to `RestClient` configuration |
| 18 | Missing Content-Type check before processing | Added before Jsoup/Playwright step |
| 19 | AI suggestion behaviour undefined | Auto-apply (user decision) |
| 20 | Spring Boot 3.5.x unconfirmed version | Use **3.4.x** (latest confirmed stable) |
| 21 | JS-heavy pages — user chose Playwright fallback | Playwright Java added to dependency + extraction flow |
| 22 | Embedding target undefined | Embed `title + briefSummary` (not full content) |
| 23 | Phase ordering clarified | Documentation phase moved into each phase |

---

## Overview

A personal Spring Boot + React web application:
1. Ingests newline-separated lists of URLs (pasted into a textarea)
2. Fetches page content via `RestClient` → Jsoup (static HTML) → Playwright (JS fallback)
3. Uses **Ollama (llama3.2, local)** via Spring AI to produce brief + detailed summaries, and suggest tags/classification
4. Generates vector embeddings via **Ollama (mxbai-embed-large, 1024 dims)**
5. Stores everything in PostgreSQL + pgvector
6. Provides a React dashboard: Ingestion | View/Search/Edit | Overview

---

## Technology Stack

| Layer | Technology | Version / Notes                     |
|-------|-----------|-------------------------------------|
| Language | Java | 21 (Adoptium)                       |
| Framework | Spring Boot | **3.4.x** (latest confirmed stable) |
| Build | Maven | 3.9.x                               |
| Database | PostgreSQL + pgvector | 18                                  |
| Persistence | Spring Data JPA / Hibernate | via Spring Boot BOM                 |
| AI (chat) | Spring AI → Ollama `llama3.2` (local) | `spring-ai-starter-model-ollama`    |
| AI (embed) | Spring AI → Ollama `mxbai-embed-large` (1024 dims) | same starter                        |
| HTML parsing | Jsoup | 1.17.x                              |
| JS page fallback | Playwright Java | 1.44+                               |
| URL fetch | `RestClient` | Spring 6.1+, built-in               |
| pgvector JDBC | `com.pgvector:pgvector` | 0.1.6+                              |
| Frontend | React | 18.x LTS                            |
| Bundler | Vite | 5.x                                 |
| HTTP Client (FE) | Axios | latest                              |
| UI Library | React Bootstrap + Bootstrap | 5.x                                 |
| Routing | React Router | v6                                  |
| Icons | React Icons | latest                              |
| Logging | Log4j2 | via Spring Boot BOM                 |
| API Docs | Springdoc OpenAPI 3.0 | latest                              |
| Containerisation | Docker + Spring Boot Maven plugin | latest                              |

---

## Key Decisions (pre-implementation)

| Decision | Choice | Rationale |
|----------|--------|-----------|
| AI provider | Ollama (local) | Runs locally — no API key, no network dependency, free |
| Spring AI dependency | `spring-ai-starter-model-ollama` | Direct Ollama integration in Spring AI 1.1+ |
| Chat model | `llama3.2` | Available via `ollama pull llama3.2`; capable general-purpose model |
| Embedding model | `mxbai-embed-large` (1024 dims) | Available via `ollama pull mxbai-embed-large`; matches vector column size |
| Embed target | `title + " " + briefSummary` | Captures semantic meaning cheaply; full content too large/expensive |
| Web fetch | `RestClient` | Replaces deprecated `RestTemplate`; synchronous, clean API |
| HTML parsing | Jsoup primary, Playwright fallback | Covers both static and JS-rendered pages |
| Content truncation | 8,000 chars before AI call | ~2,000 tokens for gpt-4o-mini; well within context window; configurable property |
| Duplicate URL | Skip silently | Logged at DEBUG; counted as processed in progress |
| AI suggestions | Auto-applied on save | No review workflow needed; user edits via View/Search tab |
| UI actions | Buttons in Actions column | KISS; accessible; no custom context menu library |
| Vector index | IVFFlat only if needed | Sequential scan is <5ms at personal scale; add index if collection grows past 5,000 |
| Text search | Simple ILIKE | No pg_trgm extension needed at personal scale |
| Test data | Flyway locations per profile | Concrete, no placeholder hacks |
| Async style | `@Async` + DB polling | Right size for 20–100 URL batches |
| Repository tests | Local PostgreSQL (ai_source_test DB) | No Testcontainers overhead |
| Security | None | Localhost-only personal app |
| Logging | Log4j2 | Mandated by AGENTS.md §D.7 |

---

## Package & Directory Structure

```
ai-source/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/coleman/demo/ai/source/retrieval/
│   │   │   ├── AiSourceApplication.java
│   │   │   ├── config/
│   │   │   │   ├── AsyncConfig.java          (@EnableAsync + ThreadPoolTaskExecutor)
│   │   │   │   ├── AiConfig.java             (Spring AI ChatClient + EmbeddingModel beans)
│   │   │   │   ├── WebClientConfig.java       (RestClient bean with User-Agent)
│   │   │   │   ├── PgVectorConfig.java        (pgvector JDBC type registration)
│   │   │   │   └── WebConfig.java             (CORS)
│   │   │   ├── controller/
│   │   │   │   ├── SourceController.java
│   │   │   │   ├── IngestionController.java
│   │   │   │   ├── TagController.java
│   │   │   │   └── ClassificationController.java
│   │   │   ├── dto/
│   │   │   │   ├── request/
│   │   │   │   │   ├── IngestionRequest.java
│   │   │   │   │   ├── SourceUpdateRequest.java
│   │   │   │   │   └── SearchRequest.java
│   │   │   │   ├── response/
│   │   │   │   │   ├── SourceResponse.java
│   │   │   │   │   ├── IngestionStatusResponse.java
│   │   │   │   │   ├── TagResponse.java
│   │   │   │   │   ├── ClassificationResponse.java
│   │   │   │   │   ├── OverviewCategoryResponse.java  (name + count + source list)
│   │   │   │   │   └── PagedResponse.java
│   │   │   │   └── mapper/
│   │   │   │       └── SourceMapper.java
│   │   │   ├── domain/
│   │   │   │   ├── Source.java
│   │   │   │   ├── Tag.java
│   │   │   │   ├── Classification.java
│   │   │   │   ├── IngestionJob.java
│   │   │   │   └── IngestionStatus.java        (enum)
│   │   │   ├── exception/
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── ErrorResponse.java
│   │   │   │   ├── IngestionException.java
│   │   │   │   ├── SourceNotFoundException.java
│   │   │   │   └── AiProcessingException.java
│   │   │   ├── repository/
│   │   │   │   ├── SourceRepository.java
│   │   │   │   ├── TagRepository.java
│   │   │   │   ├── ClassificationRepository.java
│   │   │   │   └── IngestionJobRepository.java
│   │   │   └── service/
│   │   │       ├── SourceService.java
│   │   │       ├── IngestionService.java
│   │   │       ├── ContentFetchService.java    (RestClient + Jsoup + Playwright)
│   │   │       ├── AiSummaryService.java       (GitHub AI chat)
│   │   │       ├── EmbeddingService.java       (GitHub AI embeddings)
│   │   │       ├── TagService.java
│   │   │       └── ClassificationService.java
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       ├── application-test.yml
│   │       ├── log4j2.xml
│   │       └── db/
│   │           ├── migration/
│   │           │   ├── V1__create_extensions.sql
│   │           │   ├── V2__create_classifications.sql
│   │           │   ├── V3__create_tags.sql
│   │           │   ├── V4__create_sources.sql
│   │           │   ├── V5__create_source_tags.sql
│   │           │   └── V6__create_ingestion_jobs.sql
│   │           └── testdata/
│   │               └── V7__test_data.sql       (only loaded in dev/test profiles)
│   └── test/
│       └── java/coleman/demo/ai/source/retrieval/
│           ├── controller/
│           ├── service/
│           └── repository/
└── frontend/
    ├── package.json
    ├── vite.config.js
    ├── index.html
    └── src/
        ├── main.jsx
        ├── App.jsx
        ├── theme.css
        ├── services/
        │   └── apiService.js
        ├── components/
        │   ├── layout/NavBar.jsx
        │   ├── shared/
        │   │   ├── ConfirmModal.jsx
        │   │   ├── ErrorAlert.jsx
        │   │   └── LoadingBar.jsx
        │   ├── ingestion/IngestionTab.jsx
        │   ├── sources/
        │   │   ├── SourcesTab.jsx
        │   │   ├── SourceDetailModal.jsx
        │   │   ├── SourceEditModal.jsx
        │   │   ├── TagModal.jsx
        │   │   └── ClassificationModal.jsx
        │   └── overview/OverviewTab.jsx
        └── __tests__/
            ├── apiService.test.js
            ├── IngestionTab.test.jsx
            ├── SourcesTab.test.jsx
            └── OverviewTab.test.jsx
```

---

## Implementation Phases

> **Approval gate**: Each phase requires user approval before starting.
> **TDD**: Within each phase, tests are written before the implementation code.
> **Token management**: At 90% context usage — stop, update `MEMORY.md` and `IMPLEMENTATION_LOG.md`, await restart.
> **Documentation**: `DESIGN.md` decisions recorded after each phase; full doc pass in Phase 11.

---

### Phase 1: Project Foundation

**Goal**: Compiling Spring Boot skeleton with Docker notes, Flyway, Log4j2, CORS, health check.

> Requires user approval to edit `pom.xml` (AGENTS.md §C.3.2)

#### 1.1 `pom.xml` — full dependency list

Parent:
```xml
<parent>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-parent</artifactId>
  <version>3.4.x</version>  <!-- confirm latest 3.4.x at time of implementation -->
</parent>
```

Properties:
```xml
<java.version>21</java.version>
<spring-ai.version>1.0.0-M6</spring-ai.version>  <!-- or latest GA compatible with SB 3.4 -->
```

Dependencies:
```
spring-boot-starter-web
spring-boot-starter-data-jpa
spring-boot-starter-actuator
org.postgresql:postgresql
org.projectlombok:lombok
com.pgvector:pgvector:0.1.6+          ← pgvector JDBC type support
io.github.wimdeblauwe:jsoup:1.17.x    ← (use org.jsoup:jsoup)
com.microsoft.playwright:playwright   ← JS page fallback
org.springframework.ai:spring-ai-openai-spring-boot-starter   ← GitHub AI
org.springdoc:springdoc-openapi-starter-webmvc-ui
org.flywaydb:flyway-core
org.flywaydb:flyway-database-postgresql
spring-boot-starter-test (test)
```

Plugins:
```
spring-boot-maven-plugin (with image build)
maven-surefire-plugin
```

#### 1.2 `AiSourceApplication.java`
`@SpringBootApplication` — entry point only, no additional annotations here.

#### 1.3 Configuration files

**`application.yml`** (shared baseline):
```yaml
server:
  port: 8080

spring:
  application:
    name: ai-source-retrieval
  flyway:
    locations: classpath:db/migration   # testdata added per-profile

management:
  endpoints:
    web:
      exposure:
        include: health
  endpoint:
    health:
      show-details: always

springdoc:
  swagger-ui:
    path: /api/swagger-ui.html
  api-docs:
    path: /v3/api-docs

app:
  ingestion:
    content-max-chars: 8000     # truncation gate before AI call
    max-retries: 2              # simple retry count for AI calls
    retry-delay-ms: 1000
```

**`application-dev.yml`**:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/ai_source_dev
    username: ai_dev_user
    password: dev_pass_2024
  flyway:
    locations: classpath:db/migration,classpath:db/testdata   # loads V7__test_data.sql
  ai:
    ollama:
      base-url: http://localhost:11434
      chat:
        options:
          model: llama3.2
          temperature: 0.3
      embedding:
        options:
          model: mxbai-embed-large

logging:
  level:
    coleman.demo: DEBUG
    org.springframework: WARN
```

**`application-test.yml`**:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/ai_source_test
    username: ai_test_user
    password: test_pass_2024
  flyway:
    locations: classpath:db/migration,classpath:db/testdata
    clean-on-validate: true
  ai:
    ollama:
      base-url: http://localhost:12345   # Points nowhere; AI calls are mocked in service tests

logging:
  level:
    root: WARN
    coleman.demo: INFO
```

**`log4j2.xml`**:
- Console appender: `%d{yyyy-MM-dd HH:mm:ss} [%t] %-5level %logger{36} - %msg%n`
- RollingFile appender: `logs/ai-source.log`, daily rollover, keep 7 days
- `coleman.demo` → INFO (dev: DEBUG via application-dev.yml override)
- Root → WARN

#### 1.4 Configuration classes

**`AsyncConfig.java`**:
```java
@Configuration
@EnableAsync   // ← REQUIRED — without this, @Async runs synchronously
public class AsyncConfig {
  @Bean
  public ThreadPoolTaskExecutor ingestionExecutor() {
    ThreadPoolTaskExecutor exec = new ThreadPoolTaskExecutor();
    exec.setCorePoolSize(1);        // personal app — one ingestion at a time
    exec.setMaxPoolSize(2);
    exec.setQueueCapacity(5);
    exec.setThreadNamePrefix("ingestion-");
    exec.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
    exec.initialize();
    return exec;
  }
}
```

**`WebConfig.java`** (CORS):
```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
  @Override
  public void addCorsMappings(CorsRegistry registry) {
    registry.addMapping("/api/**")
            .allowedOrigins("http://localhost:3000")
            .allowedMethods("GET","POST","PUT","DELETE","OPTIONS");
  }
}
```

**`WebClientConfig.java`** (RestClient for URL fetching):
```java
@Configuration
public class WebClientConfig {
  @Bean
  public RestClient contentFetchClient() {
    return RestClient.builder()
        .defaultHeader("User-Agent",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/124 Safari/537.36")
        .defaultHeader("Accept", "text/html,application/xhtml+xml")
        .build();
  }
}
```

**`PgVectorConfig.java`** (register pgvector JDBC type):
```java
@Configuration
public class PgVectorConfig {
  private final DataSource dataSource;

  public PgVectorConfig(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  @PostConstruct
  public void registerVectorType() throws SQLException {
    try (Connection conn = dataSource.getConnection()) {
      PGvector.addVectorType(conn.unwrap(org.postgresql.PGConnection.class));
    }
  }
}
```

**`AiConfig.java`** (Spring AI beans — Spring AI auto-configures from `application.yml`; only add here if custom bean config is needed):
- Document model + prompt templates as `String` constants (not `.st` files — KISS)

#### 1.5 Health check
- Spring Boot Actuator `/actuator/health` — enabled by default, shows DB connectivity

#### 1.6 Docker (provide for manual application — AGENTS.md §4.1A)
- Write a `Dockerfile` example in `docs/design/DOCKER_CONFIG.md` for the user to apply manually.
- Spring Boot Maven plugin image build also documented there.

**Design Decisions to record in DESIGN.md**:
- Spring Boot 3.4.x: latest confirmed stable at time of writing
- Log4j2 over Logback: mandated by AGENTS.md §D.7
- `RestClient` over `RestTemplate`: `RestTemplate` deprecated Spring 6.x
- Ollama via `spring-ai-starter-model-ollama`: local model, no API key or network dependency
- `@EnableAsync` on dedicated `AsyncConfig`: separation of concerns, avoids forgetting it
- Flyway locations per profile: simplest profile-aware test data strategy

---

### Phase 2: Database Schema (Flyway DDL)

**Goal**: Clean, correct PostgreSQL schema. AGENTS.md §D.4 naming conventions throughout.

> Review SQL before applying — requires user approval.

#### 2.1 `db/migration/V1__create_extensions.sql`
```sql
CREATE EXTENSION IF NOT EXISTS vector;
-- pg_trgm NOT added — ILIKE is sufficient at personal scale
```

#### 2.2 `db/migration/V2__create_classifications.sql`
```sql
CREATE TABLE classifications (
  id          BIGSERIAL,
  name        VARCHAR(100) NOT NULL,
  description TEXT,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
  CONSTRAINT classifications_pk_id   PRIMARY KEY (id),
  CONSTRAINT classifications_unq_name UNIQUE (name)
);
```

#### 2.3 `db/migration/V3__create_tags.sql`
```sql
CREATE TABLE tags (
  id         BIGSERIAL,
  name       VARCHAR(100) NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  CONSTRAINT tags_pk_id   PRIMARY KEY (id),
  CONSTRAINT tags_unq_name UNIQUE (name)
);
```

#### 2.4 `db/migration/V4__create_sources.sql`
```sql
CREATE TABLE sources (
  id                BIGSERIAL,
  url               TEXT        NOT NULL,
  title             VARCHAR(500),
  brief_summary     TEXT,
  detailed_summary  TEXT,
  full_content      TEXT,
  classification_id BIGINT,
  is_read           BOOLEAN     NOT NULL DEFAULT FALSE,
  notes             TEXT,
  embedding         VECTOR(1024),   -- title + brief_summary embedded
  date_added        TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
  CONSTRAINT sources_pk_id PRIMARY KEY (id),
  CONSTRAINT sources_unq_url UNIQUE (url),
  CONSTRAINT sources_fk_classification
    FOREIGN KEY (classification_id) REFERENCES classifications(id)
    ON DELETE SET NULL
);

-- Standard B-tree indexes (lightweight, always useful)
CREATE INDEX sources_idx_classification_id ON sources (classification_id);
CREATE INDEX sources_idx_date_added        ON sources (date_added DESC);
CREATE INDEX sources_idx_is_read           ON sources (is_read);

-- NOTE: No vector index added now. Sequential scan is <5ms at personal scale.
-- Add IVFFlat index later if collection grows past 5,000 rows:
--   CREATE INDEX sources_idx_embedding ON sources USING ivfflat (embedding vector_cosine_ops) WITH (lists = 100);
```

#### 2.5 `db/migration/V5__create_source_tags.sql`
```sql
CREATE TABLE source_tags (
  source_id BIGINT NOT NULL,
  tag_id    BIGINT NOT NULL,
  CONSTRAINT source_tags_pk_source_id_tag_id PRIMARY KEY (source_id, tag_id),
  CONSTRAINT source_tags_fk_source FOREIGN KEY (source_id) REFERENCES sources(id) ON DELETE CASCADE,
  CONSTRAINT source_tags_fk_tag    FOREIGN KEY (tag_id)    REFERENCES tags(id)    ON DELETE CASCADE
);
```

#### 2.6 `db/migration/V6__create_ingestion_jobs.sql`
```sql
CREATE TYPE ingestion_status AS ENUM ('PENDING','RUNNING','COMPLETED','FAILED','CANCELLED');

CREATE TABLE ingestion_jobs (
  id            BIGSERIAL,
  status        ingestion_status NOT NULL DEFAULT 'PENDING',
  total_urls    INT  NOT NULL DEFAULT 0,
  processed     INT  NOT NULL DEFAULT 0,
  failed_count  INT  NOT NULL DEFAULT 0,
  error_message TEXT,
  started_at    TIMESTAMPTZ,
  completed_at  TIMESTAMPTZ,
  created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
  CONSTRAINT ingestion_jobs_pk_id PRIMARY KEY (id)
);
```

#### 2.7 `db/testdata/V7__test_data.sql`
Location: `src/main/resources/db/testdata/` (only loaded when this Flyway location is active — i.e., dev and test profiles).
```sql
INSERT INTO classifications (name, description) VALUES
  ('Technology', 'Tech articles and product news'),
  ('Science',    'Scientific research and discoveries'),
  ('Finance',    'Markets, economics, investing');

INSERT INTO tags (name) VALUES
  ('AI'), ('Java'), ('Database'), ('Security'), ('Cloud');

-- Two minimal sample sources (no embeddings — null is valid)
INSERT INTO sources (url, title, brief_summary, is_read) VALUES
  ('https://example.com/article-1', 'Sample Article One', 'A short summary of article one.', false),
  ('https://example.com/article-2', 'Sample Article Two', 'A short summary of article two.', true);
```

**Design Decisions to record**:
- `VECTOR(1024)`: matches `mxbai-embed-large` output dimension
- No vector index at creation time: add later if performance warrants it
- `ingestion_status` as ENUM: self-documenting, prevents invalid states
- Testdata in separate Flyway location: cleaner than Flyway placeholders

---

### Phase 3: Domain (Entity) Layer

**Goal**: JPA entities matching the DDL exactly, with correct pgvector handling.

> **TDD**: Write entity validation tests (field constraints, lifecycle callbacks) before the entities.

#### 3.1 `IngestionStatus.java` (enum — separate file)
```java
public enum IngestionStatus { PENDING, RUNNING, COMPLETED, FAILED, CANCELLED }
```

#### 3.2 `Source.java`
- `@Entity @Table(name = "sources")`
- Lombok: `@Getter @Setter @NoArgsConstructor @Builder @AllArgsConstructor`
- `@Column(columnDefinition = "vector(1024)")` on `float[] embedding`
- `@ManyToOne(fetch = FetchType.LAZY)` for `classification`
- `@ManyToMany` via `@JoinTable(name = "source_tags")` for `tags`
- `@PrePersist` sets `dateAdded` and `updatedAt`; `@PreUpdate` sets `updatedAt`
- No `@EqualsAndHashCode` from Lombok — override manually using only `id`

#### 3.3 `Tag.java`
- `@Entity @Table(name = "tags")`
- Fields: `id`, `name`, `createdAt`
- `@PrePersist` sets `createdAt`

#### 3.4 `Classification.java`
- `@Entity @Table(name = "classifications")`
- Fields: `id`, `name`, `description`, `createdAt`, `updatedAt`

#### 3.5 `IngestionJob.java`
- `@Entity @Table(name = "ingestion_jobs")`
- `status` field: `@Enumerated(EnumType.STRING)` mapped to the PostgreSQL ENUM
- Atomic increment helpers: `incrementProcessed()`, `incrementFailed()` — used in async loop to avoid read-modify-write races (single-threaded executor, so safe)

#### 3.6 pgvector mapping detail
The `PgVectorConfig.@PostConstruct` bean (Phase 1) registers the `PGvector` JDBC type with the connection. After registration, Hibernate can send `float[]` values for `vector` columns. The `@Column(columnDefinition = "vector(1024)")` tells Hibernate the DDL type (1024 = `mxbai-embed-large` output dimension). For the native similarity query, cast with `CAST(:embedding AS vector)`.

**Tests to write first** (`src/test/java/.../domain/`):
- `SourceEntityTest` — verify `@PrePersist` sets timestamps; verify equals/hashCode uses only id
- `IngestionJobTest` — verify status transitions

---

### Phase 4: Repository Layer

**Goal**: Spring Data JPA repositories with custom search and vector similarity queries.

> **TDD**: Write repository tests against local `ai_source_test` DB before the repository interfaces.

#### 4.1 `SourceRepository.java`
```java
public interface SourceRepository extends JpaRepository<Source, Long> {

  // Text search — ILIKE is fast enough at personal scale
  Page<Source> findByTitleContainingIgnoreCaseOrBriefSummaryContainingIgnoreCase(
      String title, String summary, Pageable pageable);

  Page<Source> findByClassificationId(Long classificationId, Pageable pageable);

  Page<Source> findByIsRead(boolean isRead, Pageable pageable);

  List<Source> findByClassificationId(Long classificationId);   // for Overview tab

  // Combined search + filter
  @Query("""
      SELECT s FROM Source s
      WHERE (:query IS NULL OR
             LOWER(s.title) LIKE LOWER(CONCAT('%', :query, '%')) OR
             LOWER(s.briefSummary) LIKE LOWER(CONCAT('%', :query, '%')))
        AND (:classificationId IS NULL OR s.classification.id = :classificationId)
        AND (:isRead IS NULL OR s.isRead = :isRead)
      """)
  Page<Source> search(
      @Param("query") String query,
      @Param("classificationId") Long classificationId,
      @Param("isRead") Boolean isRead,
      Pageable pageable);

  // Vector similarity (native — pgvector operator)
  @Query(value = """
      SELECT * FROM sources
      WHERE id != :excludeId AND embedding IS NOT NULL
      ORDER BY embedding <=> CAST(:embedding AS vector)
      LIMIT :limit
      """, nativeQuery = true)
  List<Source> findSimilarByEmbedding(
      @Param("excludeId") Long excludeId,
      @Param("embedding") float[] embedding,
      @Param("limit") int limit);

  boolean existsByUrl(String url);   // for duplicate check
}
```

#### 4.2 `TagRepository.java`
```java
Optional<Tag> findByNameIgnoreCase(String name);
```

#### 4.3 `ClassificationRepository.java`
```java
Optional<Classification> findByNameIgnoreCase(String name);

@Query("SELECT c, COUNT(s) FROM Classification c LEFT JOIN Source s ON s.classification = c GROUP BY c")
List<Object[]> findAllWithSourceCount();   // used by OverviewController only
```

#### 4.4 `IngestionJobRepository.java`
```java
Optional<IngestionJob> findFirstByStatusInOrderByCreatedAtDesc(List<IngestionStatus> statuses);
```

**Repository tests** (`@SpringBootTest` with `application-test.yml`, local DB):
- `shouldFindSourcesByTextSearch_whenQueryMatches`
- `shouldReturnEmpty_whenSearchQueryMatchesNothing`
- `shouldFindSimilarSources_whenEmbeddingProvided`
- `shouldReturnTrue_whenUrlAlreadyExists`

---

### Phase 5: Service Layer

**Goal**: Business logic, AI integration, content extraction, transaction management.

> **TDD**: Write service unit tests with Mockito before each service class.

#### 5.1 `ContentFetchService.java`

Extraction flow per URL:
```
1. RestClient GET url
   → if response status != 200 → throw ContentFetchException
   → if Content-Type does not contain "text/html" → throw ContentFetchException("non-HTML content")
2. Jsoup.parse(responseBody)
   → extract: title (document.title()), body text (document.body().text())
3. if extracted text length < 200 chars → attempt Playwright fallback
   3a. Playwright.create() → Browser → Page → navigate(url) → waitForLoadState(NETWORKIDLE)
   3b. Extract page.title() + page.innerText("body")
   3c. On Playwright failure → log WARN, throw ContentFetchException("JS rendering failed")
4. Truncate extracted text to app.ingestion.content-max-chars (default 8,000)
5. Return ExtractedContent(title, text)
```

`ExtractedContent` is a simple record: `record ExtractedContent(String title, String text) {}`

Note on Playwright: `Playwright.create()` is expensive (launches a browser process). Use a single `@Bean Playwright` instance (configured in `AiConfig.java` or a dedicated `PlaywrightConfig.java`) and create browsers/pages from it. Close on application shutdown via `@PreDestroy`.

#### 5.2 `AiSummaryService.java`

Uses Spring AI `ChatClient`:
```java
String generateBriefSummary(String content, String url)     // returns String (2-line summary)
String generateDetailedSummary(String content, String url)  // returns String (1-page summary)
List<String> suggestTags(String content)                    // returns up to 5 tag names
String suggestClassification(String content)                // returns single classification name
```

Prompts as `String` constants (not template files — KISS):
```java
private static final String BRIEF_SUMMARY_PROMPT = """
    Summarise the following web page content in exactly 2 sentences.
    URL: %s
    Content: %s
    """;
```

Simple retry (no Spring Retry dependency):
```java
private String callWithRetry(Supplier<String> aiCall) {
  for (int attempt = 1; attempt <= maxRetries; attempt++) {
    try {
      return aiCall.get();
    } catch (Exception e) {
      if (attempt == maxRetries) throw new AiProcessingException("AI call failed after " + maxRetries + " retries", e);
      Thread.sleep(retryDelayMs);
    }
  }
}
```

#### 5.3 `EmbeddingService.java`

Uses Spring AI `EmbeddingModel`:
```java
float[] embed(String text)  // embeds "title + briefSummary" (not full content)
```

Same retry wrapper as `AiSummaryService`. Returns `null` on persistent failure (embedding is optional — source still saved without it).

#### 5.4 `IngestionService.java`

```java
IngestionJob startIngestion(List<String> urls)   // creates job, submits async task
void cancelIngestion(Long jobId)                  // sets status CANCELLED
IngestionStatusResponse getStatus(Long jobId)     // reads current job state
```

Async method (runs in `ingestionExecutor` thread pool):
```java
@Async("ingestionExecutor")
public void processIngestion(Long jobId, List<String> urls) {
  IngestionJob job = ... fetch and set RUNNING ...
  for (String url : urls) {
    if (job.getStatus() == CANCELLED) break;
    processSingleUrl(jobId, url);   // ← @Transactional on this method
  }
  ... set COMPLETED/FAILED based on failedCount ...
}

@Transactional                     // ← per-URL transaction: failure on one URL doesn't roll back others
void processSingleUrl(Long jobId, String url) {
  if (sourceRepository.existsByUrl(url)) {
    log.debug("Skipping duplicate URL: {}", url);
    incrementProcessed(jobId);
    return;
  }
  try {
    ExtractedContent content = contentFetchService.fetch(url);
    String brief    = aiSummaryService.generateBriefSummary(content.text(), url);
    String detailed = aiSummaryService.generateDetailedSummary(content.text(), url);
    List<String> suggestedTags     = aiSummaryService.suggestTags(content.text());
    String suggestedClassification = aiSummaryService.suggestClassification(content.text());
    float[] embedding = embeddingService.embed(content.title() + " " + brief);

    // resolve/create tags and classification
    Set<Tag> tags = resolveOrCreateTags(suggestedTags);
    Classification classification = resolveOrCreateClassification(suggestedClassification);

    Source source = Source.builder()
        .url(url).title(content.title())
        .briefSummary(brief).detailedSummary(detailed)
        .fullContent(content.text())   // already truncated by ContentFetchService
        .tags(tags).classification(classification)
        .embedding(embedding)
        .build();
    sourceRepository.save(source);
    incrementProcessed(jobId);
  } catch (Exception e) {
    log.warn("Failed to process URL {}: {}", url, e.getMessage());
    incrementFailed(jobId, e.getMessage());
  }
}
```

#### 5.5 `SourceService.java`

```java
PagedResponse<SourceResponse> search(String query, Long classificationId, Boolean isRead, Pageable pageable)
SourceResponse getById(Long id)                          // throws SourceNotFoundException if absent
SourceResponse update(Long id, SourceUpdateRequest req)  // updates notes, tags, classification, isRead
void delete(Long id)
List<SourceResponse> findSimilar(Long sourceId, int limit)  // uses embedding; returns empty if no embedding
```

#### 5.6 `TagService.java`
```java
List<TagResponse> getAllTags()
TagResponse findOrCreate(String name)   // used by IngestionService too
void deleteTag(Long id)
```

#### 5.7 `ClassificationService.java`
```java
List<ClassificationResponse> getAllClassifications()           // no sourceCount — keep simple
List<OverviewCategoryResponse> getOverview()                   // includes sourceCount + source list (for Overview tab)
ClassificationResponse findOrCreate(String name)
void deleteClassification(Long id)
```

**Service unit tests** (Mockito — write before each service class):
- `IngestionServiceTest`:
  - `shouldSkipDuplicateUrl_whenUrlAlreadyExists`
  - `shouldIncrementFailedCount_whenContentFetchFails`
  - `shouldIncrementFailedCount_whenAiCallFails`
  - `shouldCancelJob_whenCancelRequested`
  - `shouldAutoApplyAiSuggestedTagsAndClassification`
- `SourceServiceTest`:
  - `shouldThrowNotFoundException_whenSourceIdNotFound`
  - `shouldReturnEmpty_whenNoEmbeddingForSimilarSearch`
- `AiSummaryServiceTest`:
  - `shouldRetryOnce_whenFirstAiCallFails`
  - `shouldThrowAiProcessingException_whenAllRetriesExhausted`
- `ContentFetchServiceTest`:
  - `shouldThrowException_whenResponseIsNotHtml`
  - `shouldTruncateContent_whenExceedsMaxChars`
  - `shouldUseFallbackPlaywright_whenJsoupExtractsTooLittleText`

---

### Phase 6: Controller Layer & DTOs

**Goal**: REST API; controllers call services only; no entity leakage.

> **TDD**: Write MockMVC controller tests before each controller class.

#### 6.1 Request DTOs

**`IngestionRequest.java`**
```java
public record IngestionRequest(
    @NotEmpty(message = "URL list must not be empty")
    List<@NotBlank @org.hibernate.validator.constraints.URL String> urls
) {}
```

**`SourceUpdateRequest.java`**
```java
public record SourceUpdateRequest(
    String notes,
    List<Long> tagIds,
    Long classificationId,
    Boolean isRead
) {}
```

**`SearchRequest.java`** (query parameters — not a request body)
```java
// Used as @ModelAttribute in controller
public record SearchRequest(
    String query,
    Long classificationId,
    Boolean isRead,
    @Min(0) int page,
    @Min(1) @Max(100) int size,
    String sortBy,    // "dateAdded" (default) or "title"
    String sortDir    // "desc" (default) or "asc"
) {}
```

#### 6.2 Response DTOs

**`SourceResponse.java`** — all user-visible fields; no internal JPA relations
**`IngestionStatusResponse.java`** — jobId, status, totalUrls, processed, failedCount, errorMessage, percentComplete
**`TagResponse.java`** — id, name
**`ClassificationResponse.java`** — id, name, description (no sourceCount)
**`OverviewCategoryResponse.java`** — id, name, sourceCount, sources (list of brief SourceResponse)
**`PagedResponse<T>`** — content, page, size, totalElements, totalPages
**`ErrorResponse.java`** — timestamp, status, error, message, path

#### 6.3 `SourceMapper.java`
Manual static methods — no MapStruct:
```java
public static SourceResponse toResponse(Source source) { ... }
public static PagedResponse<SourceResponse> toPagedResponse(Page<Source> page) { ... }
```

#### 6.4 REST Controllers

**`IngestionController`** — `/api/source-retrieval/ingestion`
| Method | Path | Request | Response | Status |
|--------|------|---------|----------|--------|
| POST | `/start` | `IngestionRequest` | `IngestionStatusResponse` | 202 Accepted |
| POST | `/{jobId}/cancel` | — | `IngestionStatusResponse` | 200 |
| GET | `/{jobId}/status` | — | `IngestionStatusResponse` | 200 |

**`SourceController`** — `/api/source-retrieval/sources`
| Method | Path | Notes |
|--------|------|-------|
| GET | `/` | `SearchRequest` as query params; returns `PagedResponse<SourceResponse>` |
| GET | `/{id}` | Returns `SourceResponse` |
| PUT | `/{id}` | `SourceUpdateRequest` body; returns `SourceResponse` |
| DELETE | `/{id}` | Returns 204 No Content |
| GET | `/{id}/similar` | Returns `List<SourceResponse>` (up to 5 by default) |

**`TagController`** — `/api/source-retrieval/tags`
| Method | Path |
|--------|------|
| GET | `/` |
| POST | `/` (body: `{ "name": "..." }`) |
| DELETE | `/{id}` |

**`ClassificationController`** — `/api/source-retrieval/classifications`
| Method | Path |
|--------|------|
| GET | `/` |
| GET | `/overview` — returns `List<OverviewCategoryResponse>` (used by Overview tab) |
| POST | `/` |
| DELETE | `/{id}` |

#### 6.5 `GlobalExceptionHandler.java`
| Exception | HTTP Status |
|-----------|------------|
| `MethodArgumentNotValidException` | 400 — with per-field error details |
| `SourceNotFoundException` | 404 |
| `ContentFetchException` | 422 |
| `IngestionException` | 422 |
| `AiProcessingException` | 502 |
| `Exception` (catch-all) | 500 |

**Controller tests** (MockMVC + Mockito — write before controllers):
- `IngestionControllerTest`:
  - `shouldReturn202_whenIngestionStarted`
  - `shouldReturn400_whenUrlListIsEmpty`
  - `shouldReturn400_whenUrlIsInvalid`
  - `shouldReturn200_whenCancelRequested`
- `SourceControllerTest`:
  - `shouldReturnPagedSources_whenSearchCalled`
  - `shouldReturn404_whenSourceNotFound`
  - `shouldReturn204_whenSourceDeleted`
  - `shouldReturn400_whenInvalidUpdateRequest`
- `GlobalExceptionHandlerTest`:
  - `shouldReturn400WithFieldErrors_whenValidationFails`
  - `shouldReturn502_whenAiProcessingFails`

---

### Phase 7: Swagger / OpenAPI Documentation

**Goal**: Self-documenting API at `/api/swagger-ui.html`.

- `OpenApiConfig.java` — `@OpenAPIDefinition`: title "AI Source Retrieval API", version "1.0", description
- All controllers: `@Tag(name = "...", description = "...")`
- All endpoints: `@Operation`, `@ApiResponse` (success + 400/404/500 where applicable)
- All DTOs: `@Schema` on fields with description + example
- `@RequestBody(description = "...", content = @Content(schema = @Schema(implementation = ...)))`
- `/v3/api-docs` exposed automatically via Springdoc

---

### Phase 8: React Frontend

> Frontend in `frontend/` folder. Tests written before each component.

#### 8.1 Project setup

```bash
npm create vite@latest frontend -- --template react
cd frontend
npm install axios react-router-dom react-bootstrap bootstrap react-icons
npm install -D vitest @testing-library/react @testing-library/jest-dom @testing-library/user-event msw
```

**`vite.config.js`**:
```js
export default {
  server: {
    proxy: {
      '/api': 'http://localhost:8080'
    }
  },
  test: {
    environment: 'jsdom',
    setupFiles: ['./src/test-setup.js']
  }
}
```

#### 8.2 `apiService.js`

Axios instance:
- `baseURL: '/api/source-retrieval'`
- Response error interceptor: extracts `error.response.data.message` for user display

Exported functions:
```js
// Ingestion
startIngestion(urls: string[])               // POST /ingestion/start — urls as JSON array
cancelIngestion(jobId: number)               // POST /ingestion/{jobId}/cancel
getIngestionStatus(jobId: number)            // GET  /ingestion/{jobId}/status

// Sources
searchSources({ query, classificationId, isRead, page, size, sortBy, sortDir })
getSource(id)
updateSource(id, { notes, tagIds, classificationId, isRead })
deleteSource(id)
getSimilarSources(id)

// Tags
getTags()
createTag(name)
deleteTag(id)

// Classifications
getClassifications()
getOverview()                                // GET /classifications/overview
createClassification({ name, description })
deleteClassification(id)
```

#### 8.3 `App.jsx`
```jsx
<BrowserRouter>
  <NavBar />
  <Routes>
    <Route path="/" element={<Navigate to="/dashboard" />} />
    <Route path="/dashboard" element={<DashboardPage />} />
  </Routes>
</BrowserRouter>
```

`DashboardPage` renders `<Tabs>` with three tabs controlled by URL hash or tab state.

#### 8.4 `theme.css`
Single file — dark Bootstrap dashboard:
```css
:root { --bs-body-bg: #1a1d21; --bs-body-color: #e9ecef; /* ... */ }
.navbar { background: #212529 !important; }
.nav-tabs .nav-link.active { border-bottom: 3px solid #0d6efd; }
/* card, table, button, progress theming */
```

#### 8.5 `NavBar.jsx`
- Bootstrap `Navbar` with app title on left
- `Nav.Link` items: **Source Ingestion** | **View/Search Sources** | **Overview** (navigate via React Router or tab state callback)

#### 8.6 `IngestionTab.jsx`

State: `{ urlInput, jobId, jobStatus, processed, totalUrls, failedCount, error, success }`

UI:
- `<Form.Control as="textarea" rows={8}>` — paste one URL per line (or comma-separated)
- Helper text: "One URL per line, or comma-separated"
- Parse on submit: split on newlines and commas, trim, filter empty
- **Start Ingestion** `<Button>` → `startIngestion(urls)` → store `jobId`, start polling
- **Cancel** `<Button variant="warning">` (visible while RUNNING/PENDING)
- `<ProgressBar>` showing `(processed / totalUrls * 100)%` with label
- `<Alert variant="danger">` on error
- `<Alert variant="success">` on COMPLETED: "Processed X / Y URLs (Z failed)"
- Polling: `setInterval` 3s (not 2s — reduce load) while status RUNNING/PENDING; `clearInterval` on COMPLETED/FAILED/CANCELLED or component unmount

#### 8.7 `SourcesTab.jsx`

State: `{ sources, page, totalPages, totalElements, searchQuery, classificationFilter, isReadFilter, loading, error, selectedSource, showEditModal, showTagModal, showClassModal, showConfirmDelete, sourceToDelete }`

UI:
- Search + filter row: `<Form.Control>` (debounced 300ms) + Classification `<Form.Select>` + Read Status `<Form.Select>` + `<Button>` Clear Filters
- `<Table striped hover responsive>`:
  - Columns: Title | Brief Summary | Classification | Tags | Date Added | Read | **Actions**
  - Actions column: `<Button size="sm" variant="outline-*">` icons for:
    - Toggle Read (eye/eye-slash icon)
    - Edit notes (pencil icon) → `SourceEditModal`
    - Tags (tag icon) → `TagModal`
    - Classify (folder icon) → `ClassificationModal`
    - Delete (trash icon) → `ConfirmModal`
  - Expandable row (click row body): shows `detailedSummary` + `notes`
- `<Pagination>` at bottom

`SourceEditModal`: `<Modal>` with `<Form.Control as="textarea">` for notes. Save calls `updateSource()`.

`TagModal`: `<Modal>` with checkboxes for existing tags + inline text input to create new tag. Save calls `updateSource()` with new tagIds.

`ClassificationModal`: `<Modal>` with `<Form.Select>` for existing classifications. Save calls `updateSource()`.

`ConfirmModal` (shared): "Are you sure you want to delete this source?"

#### 8.8 `OverviewTab.jsx`

State: `{ categories, loading, error, selectedSource, showDetailModal }`

Loads from `getOverview()` on mount.

UI:
- For each category: `<Card>` with `<Card.Header>` showing name + source count `<Badge>`
- Inside `<Card.Body>`: `<Table>` with columns Title | Brief Summary | Tags
  - Tags as `<Badge pill variant="info">` per tag
  - Click title → opens `<Modal>` with `<Modal.Title>` (title), `<Modal.Body>` (detailedSummary)
- Empty state: "No sources in this category yet"

---

### Phase 9: Frontend Tests

> Write tests before or alongside each component.

#### 9.1 `apiService.test.js` (MSW handlers)

MSW server setup in `src/mocks/handlers.js` and `src/mocks/server.js`. Tests:
- `shouldCallCorrectEndpoint_whenStartIngestionCalled`
- `shouldExtractErrorMessage_whenServerReturns400`
- `shouldReturnPagedSources_whenSearchCalled`

#### 9.2 `IngestionTab.test.jsx`
- `shouldShowProgressBar_whenIngestionStarts`
- `shouldUpdateProgressBar_whenStatusPolled`
- `shouldShowSuccessAlert_whenCompleted`
- `shouldShowErrorAlert_whenIngestionFails`
- `shouldHideCancelButton_whenNotRunning`

#### 9.3 `SourcesTab.test.jsx`
- `shouldLoadSources_onMount`
- `shouldFilterSources_whenSearchQueryChanges`
- `shouldOpenEditModal_whenEditButtonClicked`
- `shouldDeleteSource_whenConfirmModalAccepted`
- `shouldNotDeleteSource_whenConfirmModalCancelled`
- `shouldToggleReadStatus_whenReadButtonClicked`

#### 9.4 `OverviewTab.test.jsx`
- `shouldDisplayCategoryCards_withCorrectSourceCount`
- `shouldOpenDetailModal_whenTitleClicked`
- `shouldDisplayTagBadges_forEachSource`
- `shouldShowEmptyState_whenCategoryHasNoSources`

---

### Phase 10: Documentation (update throughout, finalise here)

Update after all phases complete:

1. **`docs/design/DESIGN.md`** — all decisions (DECISION / REASON / TIMESTAMP / AUTHOR format)
2. **`docs/design/IMPLEMENTATION_LOG.md`** — phase-by-phase completion log
3. **`docs/design/MEMORY.md`** — current project state; original prompt preserved until all phases done
4. **`docs/design/DATABASE_SETUP.md`** — PostgreSQL 15 install, pgvector install, Flyway, `ai_source_dev` and `ai_source_test` DB creation, `PgVectorConfig` wiring
5. **`docs/design/RUN.md`** — Maven build, dev run (`SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run`), frontend run (`npm run dev`); ensure Ollama is running first
6. **`docs/design/DOCKER_CONFIG.md`** — Dockerfile content for user to apply manually; `docker run` command with env vars
7. **`docs/design/API_EXAMPLES.md`** — JSON examples for all endpoints: success + top 3 error cases
8. **`docs/design/SECURITY.md`** — no auth rationale (localhost only); CORS config; `GITHUB_TOKEN` env var handling
9. **`docs/design/DEPLOYMENT.md`** — pre-deploy checklist, local run, Docker run

---

## Pre-Implementation Checklist

- [x] PostgreSQL 18 + pgvector via Docker Compose (`pgvector/pgvector:pg18`) ✅
- [x] `ai_source_dev` database created with user `ai_dev_user` (superuser) ✅
- [x] `ai_source_test` database created with user `ai_test_user` (superuser) ✅
- [x] Java 21 (Adoptium) installed ✅
- [x] Maven 3.9+ installed ✅
- [x] Ollama running in Docker on `http://localhost:11434` ✅
- [x] Chat model pulled: `llama3.2` ✅
- [x] Embedding model pulled: `mxbai-embed-large` ✅
- [ ] Node.js 20 LTS + npm installed *(required for Phase 8)*
- [x] Docker Desktop installed ✅

---

## Approval Checkpoints

- [x] **Phase 1** — pom.xml edit + Docker notes ✅ 2026-05-23
- [x] **Phase 2** — DDL review before Flyway applies ✅ 2026-05-24 (migrations applied to Docker PG 18)
- [x] **Phase 3** — Entity layer ✅ 2026-05-24 (9/9 unit tests pass)
- [x] **Phase 4** — Repository layer ✅ 2026-05-24 (13/13 IT tests pass)
- [x] **Phase 5** — Service layer ✅ 2026-05-24 (22/22 unit tests pass)
- [x] **Phase 6** — Controller + DTO layer ✅ 2026-05-24 (16/16 unit tests pass)
- [x] **Phase 7** — Swagger annotations ✅ 2026-05-24
- [x] **Phase 8** — React frontend ✅ 2026-05-25
- [x] **Phase 9** — Frontend tests ✅ 2026-05-25 (integrated into Phase 8 via TDD)
- [x] **Phase 10** — Documentation pass ✅ 2026-05-25

---

## Remaining Open Questions (optional to decide before Phase 1)

| # | Question | Impact |
|---|---------|--------|
| Q1 | Should the full extracted page content be stored in `sources.full_content`? Large pages can be 500KB of text. | Storage. Could store truncated version only (8,000 chars). |
| Q2 | Should the Playwright browser instance be kept alive between ingestion runs? | Startup time. Cold Playwright launch is ~2s. Keeping it alive uses ~100MB RAM. |
| Q3 | Should the "similar sources" feature require an embedding to exist, or show a "no embedding" state? | Already handled — returns empty list if no embedding. |

---

*Plan reviewed and revised: 2026-05-23 | Supersedes: `docs/plans/2_detailed_plan.md` | Next action: User approval for Phase 1*
