package coleman.demo.ai.source.retrieval.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/** Request body for submitting a batch of URLs to ingest. */
@Schema(description = "Batch of URLs to ingest")
public record IngestionRequest(
    @Schema(description = "URLs to ingest — each must be a valid HTTP/HTTPS URL",
        example = "[\"https://example.com/article\", \"https://blog.example.com/post\"]")
    @NotEmpty(message = "URL list must not be empty")
    List<@NotBlank @URL String> urls
) {}
