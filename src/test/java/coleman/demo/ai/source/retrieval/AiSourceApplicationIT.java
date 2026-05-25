package coleman.demo.ai.source.retrieval;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Full context integration test — requires a live PostgreSQL instance.
 *
 * PREREQUISITES (run once before enabling these tests):
 *   CREATE DATABASE ai_source_dev;
 *   CREATE DATABASE ai_source_test;
 *   CREATE USER ai_dev_user  WITH PASSWORD 'dev_pass_2024';
 *   CREATE USER ai_test_user WITH PASSWORD 'test_pass_2024';
 *   GRANT ALL PRIVILEGES ON DATABASE ai_source_dev  TO ai_dev_user;
 *   GRANT ALL PRIVILEGES ON DATABASE ai_source_test TO ai_test_user;
 *
 * Run with: mvn verify -Dit.enabled=true
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@EnabledIfSystemProperty(named = "it.enabled", matches = "true",
    disabledReason = "Database integration tests skipped. Run with -Dit.enabled=true after PostgreSQL setup.")
class AiSourceApplicationIT {

  @Autowired
  private TestRestTemplate restTemplate;

  @LocalServerPort
  private int port;

  @Test
  void contextLoads() {
    // Verifies the full application context starts without errors
  }

  @Test
  @SuppressWarnings("unchecked")
  void shouldReturnUp_whenActuatorHealthCalled() {
    ResponseEntity<Map> response = restTemplate.getForEntity("/actuator/health", Map.class);
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(response.getBody()).containsKey("status");
    assertThat(response.getBody().get("status")).isEqualTo("UP");
  }

  @Test
  @SuppressWarnings("unchecked")
  void shouldReturnUp_whenApiHealthCalled() {
    ResponseEntity<Map> response = restTemplate.getForEntity(
        "/api/source-retrieval/health", Map.class);
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(response.getBody().get("status")).isEqualTo("UP");
  }
}
