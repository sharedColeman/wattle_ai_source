# AI Configuration — Ollama Local Model Setup

**Last updated**: 2026-05-24
**Models**: `llama3.2` (chat) · `mxbai-embed-large` (embeddings, 1024 dims)
**Spring AI starter**: `spring-ai-starter-model-ollama` (v1.1.7)

> Ollama runs entirely locally — no API key, no network egress, no usage costs.
> The application connects to it at `http://localhost:11434` (or a configured alternative).

---

## Contents

1. [Prerequisites](#1-prerequisites)
2. [Option A — Ollama via Docker (recommended)](#2-option-a--ollama-via-docker-recommended)
3. [Option B — Ollama native install](#3-option-b--ollama-native-install)
4. [Pull required models](#4-pull-required-models)
5. [Environment variables](#5-environment-variables)
6. [Verify the setup](#6-verify-the-setup)
7. [GPU acceleration (optional)](#7-gpu-acceleration-optional)
8. [Docker Compose reference snippet](#8-docker-compose-reference-snippet)
9. [Networking — Spring Boot also in Docker](#9-networking--spring-boot-also-in-docker)
10. [Troubleshooting](#10-troubleshooting)

---

## 1. Prerequisites

| Requirement | Check |
|-------------|-------|
| Docker Desktop 4.x+ (Windows/Mac) or Docker Engine 24+ (Linux) | `docker --version` |
| At least **8 GB RAM** available to Docker | Docker Desktop → Settings → Resources |
| At least **6 GB free disk** for model storage | — |
| (Optional) NVIDIA GPU with CUDA 12+ for acceleration | `nvidia-smi` |

---

## 2. Option A — Ollama via Docker (recommended)

This is the recommended approach — no system-level install, easy to upgrade or remove.

### 2.1 Pull the Ollama image

```bash
docker pull ollama/ollama:latest
```

### 2.2 Create a named volume for model persistence

Models are large (2–10 GB each). Using a named volume means they survive container restarts and are only downloaded once.

```bash
docker volume create ollama-models
```

### 2.3 Run the container (CPU only)

```bash
docker run -d \
  --name ollama \
  --restart unless-stopped \
  -p 11434:11434 \
  -v ollama-models:/root/.ollama \
  ollama/ollama:latest
```

| Flag | Purpose |
|------|---------|
| `-d` | Run in background (detached) |
| `--name ollama` | Named container — easier to reference in subsequent commands |
| `--restart unless-stopped` | Auto-restart on Docker/machine reboot |
| `-p 11434:11434` | Expose Ollama API on the standard port |
| `-v ollama-models:/root/.ollama` | Persist downloaded models to named volume |

### 2.4 Verify the container is running

```bash
docker ps --filter name=ollama
# Expected: STATUS = Up ...
```

```bash
curl http://localhost:11434
# Expected: Ollama is running
```

---

## 3. Option B — Ollama native install

If you prefer a system-level install instead of Docker:

**Windows**: Download the installer from https://ollama.com/download  
**macOS**: `brew install ollama` or download from https://ollama.com/download  
**Linux**: `curl -fsSL https://ollama.com/install.sh | sh`

After install, Ollama starts automatically as a background service on port `11434`.

```bash
ollama --version   # verify install
```

---

## 4. Pull required models

Run these commands **after** the Ollama container (or native service) is running.

### 4.1 Chat model — `llama3.2`

Used for generating brief summaries, detailed summaries, tag suggestions, and classification suggestions.

**Via Docker container:**
```bash
docker exec ollama ollama pull llama3.2
```

**Via native install:**
```bash
ollama pull llama3.2
```

Download size: ~2.0 GB. Stored in the `ollama-models` volume.

### 4.2 Embedding model — `mxbai-embed-large`

Used for generating 1024-dimensional vector embeddings (stored in the `sources.embedding` column).

**Via Docker container:**
```bash
docker exec ollama ollama pull mxbai-embed-large
```

**Via native install:**
```bash
ollama pull mxbai-embed-large
```

Download size: ~670 MB.

### 4.3 Confirm both models are available

```bash
# Docker
docker exec ollama ollama list

# Native
ollama list
```

Expected output:
```
NAME                        ID              SIZE    MODIFIED
llama3.2:latest             ...             2.0 GB  ...
mxbai-embed-large:latest    ...             669 MB  ...
```

---

## 5. Environment variables

Spring Boot reads Ollama configuration from `application-dev.yml` / `application-test.yml`. Any of these values can be overridden at runtime using Spring Boot's environment variable convention (dots and hyphens become underscores, all uppercase).

### 5.1 Default values (from `application-dev.yml`)

```yaml
spring:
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
```

### 5.2 Override via environment variable

| Spring property | Environment variable | Default |
|-----------------|----------------------|---------|
| `spring.ai.ollama.base-url` | `SPRING_AI_OLLAMA_BASE_URL` | `http://localhost:11434` |
| `spring.ai.ollama.chat.options.model` | `SPRING_AI_OLLAMA_CHAT_OPTIONS_MODEL` | `llama3.2` |
| `spring.ai.ollama.embedding.options.model` | `SPRING_AI_OLLAMA_EMBEDDING_OPTIONS_MODEL` | `mxbai-embed-large` |
| `spring.ai.ollama.chat.options.temperature` | `SPRING_AI_OLLAMA_CHAT_OPTIONS_TEMPERATURE` | `0.3` |

### 5.3 Setting variables for a local dev run

**Windows (PowerShell) — session only:**
```powershell
$env:SPRING_AI_OLLAMA_BASE_URL = "http://localhost:11434"
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

**Windows (PowerShell) — persistent (user scope):**
```powershell
[System.Environment]::SetEnvironmentVariable("SPRING_AI_OLLAMA_BASE_URL", "http://localhost:11434", "User")
```

**Linux / macOS — session only:**
```bash
export SPRING_AI_OLLAMA_BASE_URL=http://localhost:11434
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

**Linux / macOS — persistent (add to `~/.bashrc` or `~/.zshrc`):**
```bash
export SPRING_AI_OLLAMA_BASE_URL=http://localhost:11434
```

> You only need to set `SPRING_AI_OLLAMA_BASE_URL` if Ollama is not on the default `localhost:11434` — for example, if it's running on a different host or a non-standard port.

---

## 6. Verify the setup

### 6.1 Check the Ollama API directly

```bash
# List loaded models
curl http://localhost:11434/api/tags

# Quick chat test
curl http://localhost:11434/api/generate \
  -d '{"model":"llama3.2","prompt":"Say hello in one sentence.","stream":false}'

# Quick embedding test (returns a 1024-element float array)
curl http://localhost:11434/api/embeddings \
  -d '{"model":"mxbai-embed-large","prompt":"Hello world"}'
```

### 6.2 Check via the Spring Boot health endpoint

After starting the application with `dev` profile:

```bash
curl http://localhost:8080/actuator/health
# Expected: {"status":"UP",...}

curl http://localhost:8080/api/source-retrieval/health
# Expected: {"status":"UP","service":"ai-source-retrieval"}
```

---

## 7. GPU acceleration (optional)

GPU acceleration dramatically speeds up inference. Llama3.2 runs at ~10 tokens/s on CPU vs ~80+ tokens/s on a mid-range GPU.

### 7.1 NVIDIA GPU (CUDA)

Requires: NVIDIA driver 525+, CUDA 12+, and the [NVIDIA Container Toolkit](https://docs.nvidia.com/datacenter/cloud-native/container-toolkit/install-guide.html).

```bash
# Verify GPU is visible to Docker
docker run --rm --gpus all nvidia/cuda:12.0-base nvidia-smi

# Run Ollama with GPU access
docker run -d \
  --name ollama \
  --restart unless-stopped \
  --gpus all \
  -p 11434:11434 \
  -v ollama-models:/root/.ollama \
  ollama/ollama:latest
```

### 7.2 AMD GPU (ROCm)

```bash
docker run -d \
  --name ollama \
  --restart unless-stopped \
  --device /dev/kfd \
  --device /dev/dri \
  -p 11434:11434 \
  -v ollama-models:/root/.ollama \
  ollama/ollama:rocm
```

### 7.3 Apple Silicon (Metal)

Native install only — the Ollama macOS app uses Metal automatically. Docker on Apple Silicon uses CPU.

---

## 8. Docker Compose reference snippet

> **Note (AGENTS.md §4.1A)**: `docker-compose*.yml` files are in the hard blacklist — the AI agent cannot create or modify them. The snippet below is for **manual implementation** by the user.

Copy the relevant section into your `docker-compose.yml` (or `docker-compose.override.yml`):

```yaml
# ── Paste into your docker-compose.yml manually ──────────────────────────────
services:

  ollama:
    image: ollama/ollama:latest
    container_name: ollama
    restart: unless-stopped
    ports:
      - "11434:11434"
    volumes:
      - ollama-models:/root/.ollama
    # Uncomment for NVIDIA GPU:
    # deploy:
    #   resources:
    #     reservations:
    #       devices:
    #         - driver: nvidia
    #           count: all
    #           capabilities: [gpu]
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:11434"]
      interval: 30s
      timeout: 10s
      retries: 3

volumes:
  ollama-models:
    driver: local
# ─────────────────────────────────────────────────────────────────────────────
```

---

## 9. Networking — Spring Boot also in Docker

If you run the Spring Boot application inside Docker alongside Ollama, `localhost` inside the Spring Boot container refers to itself — not the Ollama container.

Set the base URL to the Ollama service name instead:

```bash
# If both containers are on the same Docker network named "ai-network"
SPRING_AI_OLLAMA_BASE_URL=http://ollama:11434
```

Or in the compose snippet above, add a shared network and set the environment variable on the Spring Boot service:

```yaml
# Add to the spring-boot service in docker-compose.yml:
environment:
  SPRING_AI_OLLAMA_BASE_URL: http://ollama:11434
  SPRING_PROFILES_ACTIVE: dev
networks:
  - ai-network
```

See `docs/design/DOCKER_CONFIG.md` for the full Docker configuration for the Spring Boot application.

---

## 10. Troubleshooting

### `Connection refused` on `http://localhost:11434`

- Confirm the container is running: `docker ps --filter name=ollama`
- Check container logs for startup errors: `docker logs ollama`
- Confirm port mapping: `docker port ollama`
- If using native install on Windows, check the system tray — Ollama may have failed to start

### Model not found (`model "llama3.2" not found`)

- Run the pull command again: `docker exec ollama ollama pull llama3.2`
- Confirm the volume is attached: `docker inspect ollama | grep -A5 Mounts`

### Out of memory / container killed during inference

- Increase Docker Desktop memory limit (Settings → Resources → Memory) to at least 8 GB
- Switch to a smaller model variant: `ollama pull llama3.2:1b` (1B params, ~600 MB)
- Then update `spring.ai.ollama.chat.options.model=llama3.2:1b` or set `SPRING_AI_OLLAMA_CHAT_OPTIONS_MODEL=llama3.2:1b`

### Slow inference (CPU only)

- Expected on CPU: ~5–15 tokens/second for llama3.2
- Enable GPU support (see §7 above) for 5–10x improvement
- For development/testing, the 1B variant (`llama3.2:1b`) is much faster on CPU

### Embedding dimension mismatch

- `mxbai-embed-large` outputs **1024 dimensions** — this must match the `VECTOR(1024)` column in the database
- If you switch embedding models, a new Flyway migration is required to alter the column dimension, plus re-embedding of all existing sources

### Spring Boot starts but AI calls fail silently

- Check application logs: `logs/ai-source.log`
- Ensure the `dev` profile is active: `-Dspring-boot.run.profiles=dev`
- Confirm Ollama is running before starting Spring Boot — Spring AI does not retry on startup connection failure
