package coleman.demo.ai.source.retrieval.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/** Request body for creating a tag. */
@Schema(description = "Tag creation request")
public record TagRequest(
    @Schema(description = "Tag name", example = "machine-learning")
    @NotBlank String name
) {}
