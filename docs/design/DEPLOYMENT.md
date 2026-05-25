# Deployment Instructions

**Last updated**: 2026-05-25
**Target environment**: Local development machine (personal app — not intended for production deployment)

---

## Pre-Deployment Checklist

Before running in any environment:

- [ ] Java 21 (Adoptium) installed
- [ ] Maven 3.9+ installed
- [ ] Docker Desktop running
- [ ] `docker compose up -d` — PostgreSQL container healthy
- [ ] Ollama running with `llama3.2` and `mxbai-embed-large` models pulled
- [ ] Node.js 20 LTS installed (frontend only)
- [ ] No native PostgreSQL service running on port 5432 (Windows conflict)
- [ ] `application-dev.yml` credentials match the database init script values
- [ ] Backend compiles: `./mvnw clean install` passes

---

## Local Development Deployment

### 1. Start infrastructure

```powershell
cd C:\dev\new\ai_source_retrieval
docker compose up -d
# Wait for ai-source-postgres to show (healthy)
docker compose ps
```

### 2. Start the backend

```powershell
cd C:\dev\new\ai_source_retrieval\ai-source
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Flyway migrations run automatically on startup. The backend is ready when you see:
```
Started AiSourceApplication in X.XXX seconds
```

### 3. Start the frontend

```powershell
cd C:\dev\new\ai_source_retrieval\ai-source\frontend
npm install   # first time only
npm run dev
```

Open `http://localhost:5173` in a browser.

---

## Local Docker Deployment (Application Container)

> **Note**: The Dockerfile must be created manually — see `docs/design/DOCKER_CONFIG.md`.

### Build the application image

```powershell
cd C:\dev\new\ai_source_retrieval\ai-source
docker build -t ai-source:latest .
```

### Run with Docker (PostgreSQL must already be running via Compose)

```powershell
docker run -d `
  --name ai-source-app `
  -e SPRING_PROFILES_ACTIVE=dev `
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/ai_source_dev `
  -e SPRING_DATASOURCE_USERNAME=ai_dev_user `
  -e SPRING_DATASOURCE_PASSWORD=dev_pass_2024 `
  -e SPRING_AI_OLLAMA_BASE_URL=http://host.docker.internal:11434 `
  -p 8080:8080 `
  ai-source:latest
```

> `host.docker.internal` resolves to the host machine from inside a Docker container (Docker Desktop on Windows/Mac).

---

## Post-Deployment Verification

After starting the application:

```powershell
# 1. Health check
curl http://localhost:8080/actuator/health
# Expected: {"status":"UP","components":{"db":{"status":"UP",...}}}

# 2. Swagger UI accessible
Start-Process "http://localhost:8080/api/swagger-ui.html"

# 3. API responds
curl http://localhost:8080/api/source-retrieval/sources
# Expected: {"content":[],"page":0,"size":20,"totalElements":0,"totalPages":0}

# 4. Classifications loaded (from V7 test data in dev profile)
curl http://localhost:8080/api/source-retrieval/classifications
# Expected: array with Technology, Science, Finance

# 5. Ingest a test URL
curl -X POST http://localhost:8080/api/source-retrieval/ingestion/start `
  -H "Content-Type: application/json" `
  -d '{"urls":["https://spring.io"]}'
# Expected: 202 Accepted with jobId
```

---

## Monitoring & Maintenance

| Endpoint | Purpose |
|---|---|
| `GET /actuator/health` | Application + database health |
| Application logs | `logs/ai-source.log` (daily rolling, 7-day retention) |
| Docker logs | `docker compose logs -f` |

### Log levels

- `coleman.demo` logger: `INFO` in production, `DEBUG` in dev profile
- Root logger: `WARN`

### Disk usage

| Item | Expected size |
|---|---|
| PostgreSQL data volume | ~50 MB for <1,000 sources |
| Application logs | ~10 MB/day at DEBUG, <1 MB/day at INFO |
| Ollama model files | ~4 GB (`llama3.2` ~2 GB, `mxbai-embed-large` ~700 MB) |

---

## Stopping the Application

```powershell
# Stop backend (Ctrl+C in the terminal running mvnw, or)
# If running in Docker:
docker stop ai-source-app

# Stop PostgreSQL (preserves data)
docker compose down

# Stop PostgreSQL and delete all data (full reset)
docker compose down -v
```

---

## Disaster Recovery

This is a personal local application. Data recovery options:

### Database backup

```powershell
# Dump the dev database
docker compose exec postgres pg_dump -U ai_dev_user ai_source_dev > backup.sql

# Restore
docker compose exec -T postgres psql -U ai_dev_user ai_source_dev < backup.sql
```

### Full reset (re-run Flyway from scratch)

```powershell
docker compose down -v        # delete data volume
docker compose up -d          # recreate with empty database
# Flyway will re-apply V1–V7 on next application start
```

---

## Production Considerations (if ever needed)

This application is designed for local personal use only. Before any external deployment:

1. Add Spring Security with authentication (form login or OAuth2)
2. Move all credentials to environment variables or a secrets manager
3. Restrict CORS origins to the actual deployment domain
4. Add `server.address=127.0.0.1` to bind only to loopback if serving via reverse proxy
5. Enable HTTPS (via reverse proxy — nginx or Caddy with Let's Encrypt)
6. Review `docs/design/SECURITY_HARDENING.md`

---

## See Also
- `docs/design/DATABASE_SETUP.md` — Database configuration detail
- `docs/design/DOCKER_CONFIG.md` — Dockerfile and Compose service
- `docs/design/RUN.md` — Build and run commands
- `docs/design/SECURITY.md` — Security policy
