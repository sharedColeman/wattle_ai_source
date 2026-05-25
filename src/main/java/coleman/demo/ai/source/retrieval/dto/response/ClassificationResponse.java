package coleman.demo.ai.source.retrieval.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Read-only view of a Classification entity.
 * Does not include source list — use OverviewCategoryResponse for that.
 */
@Schema(description = "Classification details")
public record ClassificationResponse(
    @Schema(description = "Classification ID", example = "1")
    Long id,
    @Schema(description = "Classification name", example = "Technology")
    String name,
    @Schema(description = "Classification description")
    String description
) {}
