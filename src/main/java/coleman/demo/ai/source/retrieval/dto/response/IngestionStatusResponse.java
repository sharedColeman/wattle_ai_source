package coleman.demo.ai.source.retrieval.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

/** Current snapshot of an ingestion job's progress, polled by the frontend. */
@Schema(description = "Ingestion job status snapshot")
public record IngestionStatusResponse(
    @Schema(description = "Ingestion job ID", example = "1")
    Long jobId,
    @Schema(description = "Job status: PENDING, RUNNING, COMPLETED, FAILED, CANCELLED", example = "RUNNING")
    String status,
    @Schema(description = "Total URLs submitted", example = "5")
    int totalUrls,
    @Schema(description = "URLs processed so far", example = "3")
    int processed,
    @Schema(description = "URLs that failed to process", example = "0")
    int failedCount,
    @Schema(description = "Error message from the last failure, if any")
    String errorMessage,
    @Schema(description = "Percentage complete (0–100)", example = "60")
    int percentComplete
) {}
