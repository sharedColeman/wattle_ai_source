package coleman.demo.ai.source.retrieval.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/** Generic wrapper for paginated API results. */
@Schema(description = "Paginated result set")
public record PagedResponse<T>(
    @Schema(description = "Items on the current page")
    List<T> content,
    @Schema(description = "Current page number (0-based)", example = "0")
    int page,
    @Schema(description = "Page size", example = "20")
    int size,
    @Schema(description = "Total matching items across all pages", example = "42")
    long totalElements,
    @Schema(description = "Total number of pages", example = "3")
    int totalPages
) {}
