package coleman.demo.ai.source.retrieval.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

/** Registers top-level OpenAPI metadata exposed at /v3/api-docs and /api/swagger-ui.html. */
@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "AI Source Retrieval API",
        version = "1.0",
        description = "Personal web content ingestion and semantic retrieval — "
            + "ingest URLs, generate AI summaries via Ollama, and search by keyword or vector similarity."
    )
)
public class OpenApiConfig {}
