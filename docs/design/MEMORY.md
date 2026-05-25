# Project Memory

**Last updated**: 2026-05-25 (Phase 10)
**Current phase**: ALL PHASES COMPLETE (1–10)
**Plan location**: `docs/plans/3_detailed_plan_reviewed.md`

---

## Original Prompt Summary

Build a personal Spring Boot + React web application that:
- Ingests newline/comma-separated URLs
- Uses Ollama (llama3.2 via Spring AI) to generate brief + detailed summaries
- Stores content + vector embeddings (1024 dims, mxbai-embed-large) in PostgreSQL + pgvector
- Provides a React dashboard: Ingestion | View/Search/Edit | Overview

Full requirements: `docs/plans/1_source_retrieval_basic_setup_plan.md`

---

## Current Project State

Spring Boot 3.4.1 + React 19 frontend. Flyway migrations V1–V8 applied to Docker PostgreSQL.
66/66 backend tests (50 unit + 16 IT). 21/21 frontend tests. Full REST API + Swagger/OpenAPI at /api/swagger-ui.html.
React dashboard: IngestionTab | SourcesTab | OverviewTab; Vite dev server with proxy to :8080.

### Infrastructure (as of 2026-05-24)
- Docker Compose PostgreSQL 18 + pgvector on `localhost:5432` ✅ (see `docs/design/DATABASE_SETUP.md`)
- Flyway migrations V1–V8 applied to `ai_source_dev` and `ai_source_test` ✅
- Ollama running in Docker on `http://localhost:11434` ✅
- `llama3.2` (chat) and `mxbai-embed-large` (embeddings) models pulled ✅

### Key corrections vs original plan
- Spring AI artifact: `spring-ai-starter-model-ollama` (Ollama local — switched from GitHub Models)
- Spring AI version: `1.1.7` (not `1.0.0` as originally planned)
- pgvector `addVectorType()` takes `java.sql.Connection` directly (no `unwrap(PGConnection.class)`)
- PostgreSQL driver is `compile` scope (needed for `PGvector` compile-time reference)
- IT tests use `@EnabledIfSystemProperty(named = "it.enabled", matches = "true")` — skip gracefully without DB
- Vector column dimension is **1024** (matches mxbai-embed-large output)
- Docker PostgreSQL 18 used (Flyway warns about PG 17 support ceiling — no functional issues)

---

## Phase Status

| Phase | Status | Tests | Notes |
|-------|--------|-------|-------|
| 1. Project Foundation | ✅ COMPLETE | 3/3 unit, 3/3 IT | Spring Boot 3.4.1 skeleton, config, health endpoint |
| 2. Database Schema (Flyway DDL) | ✅ COMPLETE | 3/3 IT | V1–V7 applied to Docker PG 18 + pgvector |
| 3. Domain/Entity Layer | ✅ COMPLETE | 9/9 unit | 5 entities + enum, TDD, all lifecycle tests pass |
| 4. Repository Layer | ✅ COMPLETE | 13/13 IT | SourceRepository (search + similarity), Classification, Tag, IngestionJob repos |
| 5. Service Layer | ✅ COMPLETE | 22/22 unit | ContentFetchService, AiSummaryService, EmbeddingService, IngestionService/Processor, SourceService, TagService, ClassificationService |
| 6. Controller + DTOs | ✅ COMPLETE | 16/16 unit | IngestionController, SourceController, TagController, ClassificationController, GlobalExceptionHandler |
| 7. Swagger / OpenAPI | ✅ COMPLETE | — | OpenApiConfig + @Tag/@Operation/@Schema on all controllers/DTOs |
| 8. React Frontend | ✅ COMPLETE | 21/21 frontend | Vite + React Bootstrap; IngestionTab, SourcesTab, OverviewTab, NavBar, modals |
| 9. Frontend Tests | ✅ COMPLETE | 21/21 frontend | TDD; vi.mock per component; MSW for apiService; fake-timer fixes |
| 10. Documentation | ✅ COMPLETE | — | |
