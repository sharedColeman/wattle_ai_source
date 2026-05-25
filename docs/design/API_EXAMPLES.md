# API Examples

**Last updated**: 2026-05-25
**Base URL**: `http://localhost:8080/api/source-retrieval`
**Interactive docs**: `http://localhost:8080/api/swagger-ui.html`

---

## Ingestion

### POST `/ingestion/start` — Start ingestion job

**Request**:
```http
POST /api/source-retrieval/ingestion/start
Content-Type: application/json

{
  "urls": [
    "https://spring.io/blog/2024/01/01/new-features",
    "https://www.baeldung.com/spring-ai"
  ]
}
```

**Response (202 Accepted)**:
```json
{
  "jobId": 42,
  "status": "PENDING",
  "totalUrls": 2,
  "processed": 0,
  "failedCount": 0,
  "errorMessage": null,
  "percentComplete": 0
}
```

**Error: 400 — Empty URL list**:
```json
{
  "timestamp": "2026-05-25T10:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "urls: URL list must not be empty",
  "path": "/api/source-retrieval/ingestion/start"
}
```

**Error: 400 — Invalid URL format**:
```json
{
  "timestamp": "2026-05-25T10:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "urls[0].<list element>: must be a valid URL",
  "path": "/api/source-retrieval/ingestion/start"
}
```

**Error: 422 — Content fetch failure** (returned asynchronously in job status, not as HTTP error on start):
```json
{
  "jobId": 42,
  "status": "FAILED",
  "totalUrls": 1,
  "processed": 0,
  "failedCount": 1,
  "errorMessage": "Failed to fetch content from https://example.com: 404 Not Found",
  "percentComplete": 0
}
```

---

### GET `/ingestion/{jobId}/status` — Poll job status

**Request**:
```http
GET /api/source-retrieval/ingestion/42/status
```

**Response — In progress**:
```json
{
  "jobId": 42,
  "status": "RUNNING",
  "totalUrls": 2,
  "processed": 1,
  "failedCount": 0,
  "errorMessage": null,
  "percentComplete": 50
}
```

**Response — Completed**:
```json
{
  "jobId": 42,
  "status": "COMPLETED",
  "totalUrls": 2,
  "processed": 2,
  "failedCount": 0,
  "errorMessage": null,
  "percentComplete": 100
}
```

**Error: 404 — Job not found**:
```json
{
  "timestamp": "2026-05-25T10:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Source not found: 999",
  "path": "/api/source-retrieval/ingestion/999/status"
}
```

---

### POST `/ingestion/{jobId}/cancel` — Cancel a running job

**Request**:
```http
POST /api/source-retrieval/ingestion/42/cancel
```

**Response (200)**:
```json
{
  "jobId": 42,
  "status": "CANCELLED",
  "totalUrls": 2,
  "processed": 1,
  "failedCount": 0,
  "errorMessage": null,
  "percentComplete": 50
}
```

---

## Sources

### GET `/sources` — Search and filter sources

**Request (all sources, default pagination)**:
```http
GET /api/source-retrieval/sources
```

**Request (with filters)**:
```http
GET /api/source-retrieval/sources?query=spring+ai&classificationId=1&isRead=false&page=0&size=20&sort=dateAdded,desc
```

**Response (200)**:
```json
{
  "content": [
    {
      "id": 1,
      "url": "https://spring.io/blog/2024/01/01/new-features",
      "title": "What's New in Spring AI",
      "briefSummary": "Overview of new features in Spring AI 1.1 including Ollama support.",
      "detailedSummary": "Spring AI 1.1 introduces native Ollama integration...",
      "notes": "My personal notes",
      "isRead": false,
      "classificationId": 1,
      "classificationName": "Technology",
      "tags": ["spring", "AI", "java"],
      "dateAdded": "2026-05-25T10:00:00Z",
      "updatedAt": "2026-05-25T10:00:00Z"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 1,
  "totalPages": 1
}
```

---

### GET `/sources/{id}` — Get a single source

**Response (200)**:
```json
{
  "id": 1,
  "url": "https://spring.io/blog/2024/01/01/new-features",
  "title": "What's New in Spring AI",
  "briefSummary": "Overview of new features in Spring AI 1.1.",
  "detailedSummary": "Spring AI 1.1 introduces...",
  "notes": null,
  "isRead": false,
  "classificationId": 1,
  "classificationName": "Technology",
  "tags": ["spring", "AI"],
  "dateAdded": "2026-05-25T10:00:00Z",
  "updatedAt": "2026-05-25T10:00:00Z"
}
```

**Error: 404 — Source not found**:
```json
{
  "timestamp": "2026-05-25T10:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Source not found: 999",
  "path": "/api/source-retrieval/sources/999"
}
```

---

### PUT `/sources/{id}` — Partial update (notes, tags, classification, read status)

All fields are optional — only non-null fields are applied.

**Request — mark as read and add notes**:
```http
PUT /api/source-retrieval/sources/1
Content-Type: application/json

{
  "isRead": true,
  "notes": "Very useful for the AI project"
}
```

**Request — update tags**:
```http
PUT /api/source-retrieval/sources/1
Content-Type: application/json

{
  "tagIds": [1, 3, 5]
}
```

**Request — set classification**:
```http
PUT /api/source-retrieval/sources/1
Content-Type: application/json

{
  "classificationId": 2
}
```

**Response (200)**: Updated `SourceResponse` (same shape as GET response)

**Error: 404 — Source not found**: Same as GET 404 above

---

### DELETE `/sources/{id}` — Delete a source

**Response**: `204 No Content` (empty body)

**Error: 404**: Same as GET 404 above

---

### GET `/sources/{id}/similar` — Find similar sources by vector embedding

**Request**:
```http
GET /api/source-retrieval/sources/1/similar?limit=5
```

**Response (200)**: Array of `SourceResponse` objects (up to `limit`, ordered by cosine distance)

```json
[
  {
    "id": 7,
    "title": "Spring AI Deep Dive",
    ...
  }
]
```

**Note**: Returns an empty array `[]` if the source has no embedding (ingested before embeddings were available).

---

## Tags

### GET `/tags` — List all tags

**Response (200)**:
```json
[
  { "id": 1, "name": "java" },
  { "id": 2, "name": "spring" },
  { "id": 3, "name": "AI" }
]
```

---

### POST `/tags` — Create a tag (idempotent — returns existing if name already used)

**Request**:
```http
POST /api/source-retrieval/tags
Content-Type: application/json

{ "name": "machine-learning" }
```

**Response (201 Created)**:
```json
{ "id": 4, "name": "machine-learning" }
```

**Error: 400 — Blank name**:
```json
{
  "timestamp": "2026-05-25T10:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "name: must not be blank",
  "path": "/api/source-retrieval/tags"
}
```

---

### DELETE `/tags/{id}` — Delete a tag

**Response**: `204 No Content`

**Note**: Deleting a tag removes it from all sources (cascade via `source_tags` join table).

---

## Classifications

### GET `/classifications` — List all classifications

**Response (200)**:
```json
[
  { "id": 1, "name": "Technology", "description": "Tech articles and product news" },
  { "id": 2, "name": "Science", "description": "Scientific research" }
]
```

---

### GET `/classifications/overview` — Overview with source counts and source lists

**Response (200)**:
```json
[
  {
    "id": 1,
    "name": "Technology",
    "sourceCount": 3,
    "sources": [
      {
        "id": 1,
        "title": "What's New in Spring AI",
        "briefSummary": "Overview of Spring AI 1.1 features.",
        "tags": ["spring", "AI"],
        ...
      }
    ]
  },
  {
    "id": 2,
    "name": "Science",
    "sourceCount": 0,
    "sources": []
  }
]
```

---

### POST `/classifications` — Create a classification

**Request**:
```http
POST /api/source-retrieval/classifications
Content-Type: application/json

{
  "name": "Finance",
  "description": "Markets, economics, investing"
}
```

**Response (201 Created)**:
```json
{ "id": 3, "name": "Finance", "description": "Markets, economics, investing" }
```

**Error: 400 — Blank name**:
```json
{
  "timestamp": "2026-05-25T10:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "name: must not be blank",
  "path": "/api/source-retrieval/classifications"
}
```

---

### DELETE `/classifications/{id}` — Delete a classification

**Response**: `204 No Content`

**Note**: Deleting a classification sets `classification_id` to `NULL` on all associated sources (`ON DELETE SET NULL` in DDL).

---

## Common Error Responses

### 500 — Internal Server Error

```json
{
  "timestamp": "2026-05-25T10:00:00Z",
  "status": 500,
  "error": "Internal Server Error",
  "message": "An unexpected error occurred",
  "path": "/api/source-retrieval/sources"
}
```

### 502 — AI Processing Failure

```json
{
  "timestamp": "2026-05-25T10:00:00Z",
  "status": 502,
  "error": "Bad Gateway",
  "message": "AI call failed after 2 retries: Connection refused to Ollama at localhost:11434",
  "path": "/api/source-retrieval/ingestion/start"
}
```

---

## cURL Examples

```powershell
# Start ingestion
curl -X POST http://localhost:8080/api/source-retrieval/ingestion/start `
  -H "Content-Type: application/json" `
  -d '{"urls":["https://spring.io/blog"]}'

# Poll job status
curl http://localhost:8080/api/source-retrieval/ingestion/1/status

# Search sources
curl "http://localhost:8080/api/source-retrieval/sources?query=spring&isRead=false"

# Mark as read
curl -X PUT http://localhost:8080/api/source-retrieval/sources/1 `
  -H "Content-Type: application/json" `
  -d '{"isRead":true}'

# List all tags
curl http://localhost:8080/api/source-retrieval/tags

# Overview
curl http://localhost:8080/api/source-retrieval/classifications/overview
```
