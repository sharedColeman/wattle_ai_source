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
  embedding         VECTOR(1024),
  date_added        TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
  CONSTRAINT sources_pk_id             PRIMARY KEY (id),
  CONSTRAINT sources_unq_url           UNIQUE (url),
  CONSTRAINT sources_fk_classification
    FOREIGN KEY (classification_id) REFERENCES classifications(id)
    ON DELETE SET NULL
);

CREATE INDEX sources_idx_classification_id ON sources (classification_id);
CREATE INDEX sources_idx_date_added        ON sources (date_added DESC);
CREATE INDEX sources_idx_is_read           ON sources (is_read);

-- IVFFlat vector index omitted — sequential scan is <5ms at personal scale.
-- Add when collection exceeds ~5,000 rows:
--   CREATE INDEX sources_idx_embedding ON sources
--     USING ivfflat (embedding vector_cosine_ops) WITH (lists = 100);
