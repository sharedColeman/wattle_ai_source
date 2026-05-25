package coleman.demo.ai.source.retrieval.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/** Classification with its full source list, used by the Overview tab. */
@Schema(description = "Classification with source count and full source list for the Overview tab")
public record OverviewCategoryResponse(
    @Schema(description = "Classification ID", example = "1")
    Long id,
    @Schema(description = "Classification name", example = "Technology")
    String name,
    @Schema(description = "Number of sources in this classification", example = "12")
    long sourceCount,
    @Schema(description = "Sources belonging to this classification")
    List<SourceResponse> sources
) {}
