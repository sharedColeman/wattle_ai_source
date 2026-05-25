package coleman.demo.ai.source.retrieval.config;

import com.pgvector.PGvector;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import jakarta.annotation.PostConstruct;
import java.sql.Connection;

/**
 * Registers the pgvector JDBC type with the PostgreSQL driver on startup.
 * Required for Hibernate to correctly serialize float[] values into vector columns
 * and for the <=> cosine distance operator in native queries.
 *
 * Only activated when a DataSource bean is available — safely skipped in @WebMvcTest slices.
 * PGvector.addVectorType(Connection) handles its own unwrapping from HikariCP proxies.
 */
@Configuration
@ConditionalOnBean(DataSource.class)
public class PgVectorConfig {

  private static final Logger log = LogManager.getLogger(PgVectorConfig.class);

  private final DataSource dataSource;

  public PgVectorConfig(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  @PostConstruct
  public void registerVectorType() {
    try (Connection connection = dataSource.getConnection()) {
      PGvector.addVectorType(connection);
      log.info("pgvector JDBC type registered successfully");
    } catch (Exception e) {
      // Non-fatal: vector extension may not be installed yet (added in Phase 2 via Flyway).
      // Similarity search will fail at runtime until V1__create_extensions.sql is applied.
      log.warn("Could not register pgvector JDBC type: {}. "
          + "Run Phase 2 Flyway migrations to install the vector extension.", e.getMessage());
    }
  }
}
