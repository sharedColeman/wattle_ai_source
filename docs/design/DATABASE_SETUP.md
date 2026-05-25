# Database Setup & Configuration

**Last updated**: 2026-05-24
**Status**: Docker Compose PostgreSQL 18 + pgvector running ✅ — all Flyway migrations applied, IT tests passing

---

## 1. PostgreSQL — Docker Compose

**Environment**: Docker Compose with `pgvector/pgvector:pg18` image, port-mapped to `localhost:5432`.

The Compose service is defined in the project's `docker-compose.yml`:

```yaml
services:
  postgres:
    image: pgvector/pgvector:pg18
    container_name: ai-source-postgres
    restart: unless-stopped
    environment:
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
      POSTGRES_DB: postgres
    ports:
      - "5432:5432"
    volumes:
      - "C:/dev/new/ai_source_retrieval/postgres_data:/var/lib/postgresql"
      - ./docker/initdb:/docker-entrypoint-initdb.d
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U postgres -d postgres"]
      interval: 5s
      timeout: 5s
      retries: 20

volumes:
  postgres_data:
```

### Start / stop

```powershell
cd C:\dev\new\ai_source_retrieval
docker compose up -d       # start in background
docker compose down        # stop (data volume preserved)
docker compose down -v     # stop and delete data volume (full reset)
```

### Verify running

```powershell
docker compose ps
docker compose exec postgres psql -U postgres -d postgres -c "\l"
docker compose exec postgres psql -U postgres -d postgres -c "\du"
```
---

## 2. Database and User Setup — COMPLETE (2026-05-24)

Databases and users are created automatically on first container start via the init script
`docker/initdb/01_init.sql`, which is mounted into `/docker-entrypoint-initdb.d/`.

PostgreSQL executes all `*.sql` files in that directory once on first startup (when the data
volume is empty). The init script contains:

```sql
CREATE DATABASE ai_source_dev;
CREATE DATABASE ai_source_test;

CREATE USER ai_dev_user  WITH PASSWORD 'dev_pass_2024';
CREATE USER ai_test_user WITH PASSWORD 'test_pass_2024';

GRANT ALL PRIVILEGES ON DATABASE ai_source_dev  TO ai_dev_user;
GRANT ALL PRIVILEGES ON DATABASE ai_source_test TO ai_test_user;

-- Superuser required for Flyway to run CREATE EXTENSION vector (V1 migration)
ALTER USER ai_dev_user  SUPERUSER;
ALTER USER ai_test_user SUPERUSER;
```

> **Note**: If you delete and recreate the data volume (`docker compose down -v`),
> the init script will re-run automatically on next `docker compose up`.


### Connect as User

```powershell
psql "postgresql://ai_dev_user:dev_pass_2024@localhost:5432/ai_source_dev"
psql "postgresql://ai_test_user:test_pass_2024@localhost:5432/ai_source_test"
```


---

## 3. pgvector Extension

pgvector is pre-installed in the `pgvector/pgvector` Docker image — no separate install step needed.

The Flyway migration `V1__create_extensions.sql` runs `CREATE EXTENSION IF NOT EXISTS vector;`
which enables the extension inside each application database on first Flyway run.

To verify manually:
```powershell
docker compose exec postgres psql -U postgres -d ai_source_dev -c "SELECT extname, extversion FROM pg_extension WHERE extname = 'vector';"
# Expected: one row — extname = vector
```

---

## 4. Flyway Migration Strategy

| Profile | Flyway locations | Purpose |
|---------|-----------------|---------|
| dev | `classpath:db/migration`, `classpath:db/testdata` | Includes V7 test data |
| test | `classpath:db/migration`, `classpath:db/testdata` | Includes V7 test data |
| (default) | `classpath:db/migration` | Production — no test data |

Flyway is enabled in all profiles (`spring.flyway.enabled=true`).
Migrations run automatically on application startup.

Migration scripts: `src/main/resources/db/migration/`
Test data script: `src/main/resources/db/testdata/`

### Applied migrations

| Script | Purpose |
|--------|---------|
| `V1__create_extensions.sql` | `CREATE EXTENSION IF NOT EXISTS vector` |
| `V2__create_classifications.sql` | `classifications` table |
| `V3__create_tags.sql` | `tags` table |
| `V4__create_sources.sql` | `sources` table with `VECTOR(1024)` embedding column |
| `V5__create_source_tags.sql` | `source_tags` join table |
| `V6__create_ingestion_jobs.sql` | `ingestion_jobs` table + `ingestion_status` enum |
| `V7__test_data.sql` | Sample classifications, tags, and sources (dev/test only) |

---

## 5. Running Integration Tests

Integration tests (`*IT.java`) require the Compose stack to be running:

```powershell
docker compose up -d
mvn verify -Dit.enabled=true
```

The test profile uses `ai_source_test`. Flyway applies all migrations (including test data) on
first run. Re-running is safe — Flyway skips already-applied scripts.

---

## 6. Access via pgAdmin
- Make sure the Postgres container exposes port 5432.
- Open pgAdmin.
- Create a new server connection.
- Use these values:
  - Host: localhost if pgAdmin is running on your machine
  - Port: 5432 or whatever host port you mapped
  - Username: postgres
  - Password: postgres
  - Maintenance DB: postgres

---
## 7. Known Notes

- **PostgreSQL 18** — Flyway logs a warning that PG 18 is newer than its tested support ceiling
  (PG 17). No functional issues observed; monitor if Flyway is upgraded.
- **Windows port conflict** — if the native Windows PostgreSQL service is installed, ensure it is
  stopped and set to `Disabled` startup before running the Compose stack, otherwise it will
  claim port 5432 first and the application will connect to the wrong instance.
