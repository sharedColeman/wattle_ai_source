-- Replace native PostgreSQL enum with VARCHAR to avoid Hibernate/JDBC type-cast issues.
-- @Enumerated(EnumType.STRING) works transparently with VARCHAR; no custom type handling needed.
--
-- The column DEFAULT 'PENDING' depends on the ingestion_status type, so it must be
-- dropped before the type can be removed, then restored as a plain string default.
ALTER TABLE ingestion_jobs ALTER COLUMN status DROP DEFAULT;
ALTER TABLE ingestion_jobs ALTER COLUMN status TYPE VARCHAR(20) USING status::VARCHAR;
ALTER TABLE ingestion_jobs ALTER COLUMN status SET DEFAULT 'PENDING';
DROP TYPE ingestion_status;
