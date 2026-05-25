CREATE TABLE classifications (
  id          BIGSERIAL,
  name        VARCHAR(100) NOT NULL,
  description TEXT,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
  CONSTRAINT classifications_pk_id    PRIMARY KEY (id),
  CONSTRAINT classifications_unq_name UNIQUE (name)
);
