CREATE TYPE ingestion_status AS ENUM ('PENDING', 'RUNNING', 'COMPLETED', 'FAILED', 'CANCELLED');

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
