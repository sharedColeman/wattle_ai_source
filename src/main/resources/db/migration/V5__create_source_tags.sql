CREATE TABLE source_tags (
  source_id BIGINT NOT NULL,
  tag_id    BIGINT NOT NULL,
  CONSTRAINT source_tags_pk_source_id_tag_id PRIMARY KEY (source_id, tag_id),
  CONSTRAINT source_tags_fk_source
    FOREIGN KEY (source_id) REFERENCES sources(id) ON DELETE CASCADE,
  CONSTRAINT source_tags_fk_tag
    FOREIGN KEY (tag_id)    REFERENCES tags(id)    ON DELETE CASCADE
);
