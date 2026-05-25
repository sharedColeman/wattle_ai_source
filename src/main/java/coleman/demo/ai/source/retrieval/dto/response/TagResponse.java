package coleman.demo.ai.source.retrieval.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

/** Read-only view of a Tag entity. */
@Schema(description = "Tag details")
public record TagResponse(
    @Schema(description = "Tag ID", example = "1")
    Long id,
    @Schema(description = "Tag name", example = "machine-learning")
    String name
) {}
