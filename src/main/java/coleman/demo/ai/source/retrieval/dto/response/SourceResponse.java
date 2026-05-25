package coleman.demo.ai.source.retrieval.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.Set;

/**
 * Read-only view of a Source entity safe for API exposure.
 * Tags are returned as names (not IDs) for direct frontend display.
 */
@Schema(description = "Full source details")
public record SourceResponse(
    @Schema(description = "Unique source ID", example = "42")
    Long id,
    @Schema(description = "Original URL", example = "https://example.com/article")
    String url,
    @Schema(description = "AI-generated title")
    String title,
    @Schema(description = "AI-generated one-paragraph summary")
    String briefSummary,
    @Schema(description = "AI-generated detailed summary")
    String detailedSummary,
    @Schema(description = "User-written notes")
    String notes,
    @Schema(description = "Whether the source has been read", example = "false")
    boolean isRead,
    @Schema(description = "ID of the assigned classification", example = "1")
    Long classificationId,
    @Schema(description = "Name of the assigned classification", example = "Technology")
    String classificationName,
    @Schema(description = "Tag names attached to this source")
    Set<String> tags,
    @Schema(description = "Date/time the source was ingested")
    OffsetDateTime dateAdded,
    @Schema(description = "Date/time the source was last updated")
    OffsetDateTime updatedAt
) {}
