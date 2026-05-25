package coleman.demo.ai.source.retrieval.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Lightweight API-level health check, distinct from the Actuator health endpoint.
 * Confirms the application and its web layer are responding.
 */
@RestController
@RequestMapping("/api/source-retrieval")
@Tag(name = "Health", description = "API health check")
public class HealthController {

  @GetMapping("/health")
  @Operation(summary = "API health check", description = "Returns UP when the application is running")
  @ApiResponse(responseCode = "200", description = "Application is healthy")
  public Map<String, String> health() {
    return Map.of("status", "UP", "service", "ai-source-retrieval");
  }
}
