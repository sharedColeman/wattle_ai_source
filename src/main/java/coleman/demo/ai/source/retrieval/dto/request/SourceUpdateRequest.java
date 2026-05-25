package coleman.demo.ai.source.retrieval.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * Partial update for a source covering the fields users can edit manually.
 * AI-generated fields (title, summaries, embedding) are intentionally excluded.
 */
@Schema(description = "Partial source update — null fields are ignored")
public record SourceUpdateRequest(
    @Schema(description = "Personal notes about this source")
    String notes,
    @Schema(description = "IDs of tags to associate (replaces existing tags when non-null)")
    List<Long> tagIds,
    @Schema(description = "ID of the classification to assign", example = "2")
    Long classificationId,
    @Schema(description = "Mark as read or unread", example = "true")
    Boolean isRead
) {}
