# Build & Run Instructions

**Last updated**: 2026-05-25
**Java Version**: 21 (Adoptium)
**Build Tool**: Maven 3.9+
**Node.js**: 20 LTS (frontend)

---

## Prerequisites

| Prerequisite | Verify with | Notes |
|---|---|---|
| Java 21 (Adoptium) | `java -version` | Must be JDK 21 — not JRE |
| Maven 3.9+ | `mvn -v` | Or use the bundled `./mvnw` wrapper |
| Node.js 20 LTS | `node -v` | Required for frontend only |
| Docker Desktop | `docker info` | Must be running |
| PostgreSQL stack | `docker compose ps` | `ai-source-postgres` must show as healthy |
| Ollama running | `curl http://localhost:11434/api/tags` | Returns JSON |
| `llama3.2` model | `ollama list` | Must appear in list |
| `mxbai-embed-large` | `ollama list` | Must appear in list |

### Pull Ollama models (first time)

```powershell
ollama pull llama3.2
ollama pull mxbai-embed-large
```

### Start the Docker stack

```powershell
cd C:\dev\new\ai_source_retrieval
docker compose up -d
```

Wait ~10 seconds, then verify PostgreSQL is healthy:

```powershell
docker compose ps
# ai-source-postgres should show (healthy)
```

> **Windows note**: If you have a native PostgreSQL service installed, stop it first to free port 5432:
> `Stop-Service postgresql*; Set-Service postgresql* -StartupType Disabled`

---

## Backend

### Build (compile + unit tests, no DB needed)

```powershell
cd C:\dev\new\ai_source_retrieval\ai-source
./mvnw clean install
```

### Run unit tests only

```powershell
./mvnw test
# Expected: 50/50 unit tests PASS
```

### Run integration tests (requires Docker stack + databases)

```powershell
./mvnw verify -Dit.enabled=true
# Expected: 50 unit + 16 IT tests PASS
```

### Start the application (dev profile)

```powershell
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

PowerShell environment variable style:

```powershell
$env:SPRING_PROFILES_ACTIVE = "dev"
./mvnw spring-boot:run
```

The application starts on **`http://localhost:8080`**.

| URL | Purpose |
|---|---|
| `http://localhost:8080/actuator/health` | Health check |
| `http://localhost:8080/api/swagger-ui.html` | Swagger UI (interactive API docs) |
| `http://localhost:8080/v3/api-docs` | OpenAPI JSON spec |
| `http://localhost:8080/api/source-retrieval/sources` | Sources API |

---

## Frontend

### Install dependencies (first time)

```powershell
cd C:\dev\new\ai_source_retrieval\ai-source\frontend
npm install
```

### Start the Vite dev server

```powershell
npm run dev
# Starts on http://localhost:5173
```

Vite proxies all `/api/**` requests to `http://localhost:8080`. The backend must be running.

Open **`http://localhost:5173`** in a browser to use the dashboard.

### Run frontend tests

```powershell
npm test -- --run      # one-shot (CI / verify)
npm test               # watch mode (development)
```

Expected: **21/21 frontend tests PASS**

### Build frontend for production

```powershell
npm run build
# Output in frontend/dist/
```

---

## IDE Setup

### IntelliJ IDEA

1. Open `C:\dev\new\ai_source_retrieval\ai-source` as a Maven project
2. Create a **Spring Boot** run configuration:
   - Main class: `coleman.demo.ai.source.retrieval.AiSourceApplication`
   - VM options: `-Dspring.profiles.active=dev`
3. Or use the Maven run configuration: `spring-boot:run` with parameter `-Dspring-boot.run.profiles=dev`

### VS Code

1. Install **Extension Pack for Java** + **Spring Boot Dashboard** extensions
2. Add a `launch.json` entry:
   ```json
   {
     "type": "java",
     "request": "launch",
     "mainClass": "coleman.demo.ai.source.retrieval.AiSourceApplication",
     "vmArgs": "-Dspring.profiles.active=dev"
   }
   ```
3. Run the Vite dev server from the integrated terminal: `cd frontend && npm run dev`

---

## Full Development Workflow

1. `docker compose up -d` — start PostgreSQL container
2. Ensure Ollama is running (`ollama serve` if not running as a service)
3. `./mvnw spring-boot:run -Dspring-boot.run.profiles=dev` — start backend on `:8080`
4. `cd frontend && npm run dev` — start Vite on `:5173`
5. Open `http://localhost:5173` in browser

---

## Troubleshooting

| Symptom | Cause | Fix |
|---|---|---|
| `HikariPool-1 - Connection is not available` | PostgreSQL not running | `docker compose up -d` |
| `Connection refused` on port 5432 | Windows native PostgreSQL claiming the port | `Stop-Service postgresql*` |
| `Ollama connection refused` on port 11434 | Ollama not running | `ollama serve` |
| `model not found: llama3.2` | Model not pulled | `ollama pull llama3.2` |
| Frontend `ECONNREFUSED` on API calls | Backend not running | Start the Spring Boot app |
| `jsdom not found` in tests | Vitest 4 peer dep | `npm install jsdom --save-dev` |
| Flyway `FlywayException: Validate failed` | Schema drift | Only occurs if migration scripts were edited; use `docker compose down -v && docker compose up -d` to reset |
