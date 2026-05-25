Run this SQL as a PostgreSQL superuser:

CREATE DATABASE ai_source_dev;

CREATE DATABASE ai_source_test;

CREATE USER ai_dev_user  WITH PASSWORD 'dev_pass_2024';

CREATE USER ai_test_user WITH PASSWORD 'test_pass_2024';

GRANT ALL PRIVILEGES ON DATABASE ai_source_dev  TO ai_dev_user;

GRANT ALL PRIVILEGES ON DATABASE ai_source_test TO ai_test_user;

ALTER USER ai_dev_user  SUPERUSER;  -- needed to CREATE EXTENSION vector

ALTER USER ai_test_user SUPERUSER;
