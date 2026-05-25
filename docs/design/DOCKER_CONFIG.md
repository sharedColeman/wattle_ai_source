# Docker Configuration

**Last updated**: 2026-05-25

> **AGENTS.md §4.1A**: Dockerfile is in the hard blacklist — the agent cannot create or modify it.
> The content below is provided for the user to apply manually.

---

## Spring Boot Application — Dockerfile

Multi-stage build: compile with Maven, run with a minimal JRE image.

```dockerfile
# Stage 1: build
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN ./mvnw dependency:go-offline -q
COPY src/ src/
RUN ./mvnw clean package -DskipTests -q

# Stage 2: runtime
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

Save this as `Dockerfile` in the project root (`ai-source/Dockerfile`) and apply manually.

---

## Docker Run — Application

```powershell
docker build -t ai-source:latest .

docker run -d \
  --name ai-source-app \
  --network host \
  -e SPRING_PROFILES_ACTIVE=dev \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/ai_source_dev \
  -e SPRING_DATASOURCE_USERNAME=ai_dev_user \
  -e SPRING_DATASOURCE_PASSWORD=dev_pass_2024 \
  -e SPRING_AI_OLLAMA_BASE_URL=http://localhost:11434 \
  -p 8080:8080 \
  ai-source:latest
```

> On Windows, replace `--network host` with explicit `-p 8080:8080` and adjust the datasource URL
> to use the host IP (`host.docker.internal`) instead of `localhost`.

---

## Spring Boot Maven Plugin — OCI Image Build

Alternatively, build an OCI image without a Dockerfile using the Spring Boot Maven plugin:

```powershell
./mvnw spring-boot:build-image -DskipTests
docker run -p 8080:8080 ai-source-retrieval:0.0.1-SNAPSHOT
```

The resulting image name is derived from `pom.xml` `artifactId` and `version`.

---

## Docker Compose — Full Stack (PostgreSQL + Application)

To run the full stack with Docker Compose, add an `app` service to the existing `docker-compose.yml`:

```yaml
  app:
    image: ai-source:latest
    container_name: ai-source-app
    depends_on:
      postgres:
        condition: service_healthy
    environment:
      SPRING_PROFILES_ACTIVE: dev
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/ai_source_dev
      SPRING_DATASOURCE_USERNAME: ai_dev_user
      SPRING_DATASOURCE_PASSWORD: dev_pass_2024
      SPRING_AI_OLLAMA_BASE_URL: http://host.docker.internal:11434
    ports:
      - "8080:8080"
```

> **Note**: The user must add this service to `docker-compose.yml` manually (AGENTS.md §4.1A blacklist).

---

## Environment Variables Reference

| Variable | Example | Description |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | `dev` | Active Spring profile |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/ai_source_dev` | PostgreSQL JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | `ai_dev_user` | DB user |
| `SPRING_DATASOURCE_PASSWORD` | `dev_pass_2024` | DB password |
| `SPRING_AI_OLLAMA_BASE_URL` | `http://localhost:11434` | Ollama API base URL |
| `APP_INGESTION_CONTENT_MAX_CHARS` | `8000` | Truncation gate before AI call |
| `APP_INGESTION_MAX_RETRIES` | `2` | AI call retry count |

---

## See Also
- `docs/design/RUN.md` — Build and run instructions
- `docs/design/DATABASE_SETUP.md` — PostgreSQL setup
- `docs/design/DEPLOYMENT.md` — Deployment guide
