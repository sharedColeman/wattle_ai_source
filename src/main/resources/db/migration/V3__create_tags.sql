CREATE TABLE tags (
  id         BIGSERIAL,
  name       VARCHAR(100) NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  CONSTRAINT tags_pk_id    PRIMARY KEY (id),
  CONSTRAINT tags_unq_name UNIQUE (name)
);
