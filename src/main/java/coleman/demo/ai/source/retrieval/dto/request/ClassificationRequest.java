package coleman.demo.ai.source.retrieval.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/** Request body for creating a classification. */
@Schema(description = "Classification creation request")
public record ClassificationRequest(
    @Schema(description = "Classification name", example = "Technology")
    @NotBlank String name,
    @Schema(description = "Optional description", example = "Articles about software and technology")
    String description
) {}
