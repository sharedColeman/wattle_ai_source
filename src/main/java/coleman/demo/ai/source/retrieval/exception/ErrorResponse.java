package coleman.demo.ai.source.retrieval.exception;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;

/** Standard error body returned by GlobalExceptionHandler for all non-2xx responses. */
@Schema(description = "Error response body")
public record ErrorResponse(
    @Schema(description = "Timestamp of the error")
    OffsetDateTime timestamp,
    @Schema(description = "HTTP status code", example = "400")
    int status,
    @Schema(description = "HTTP error name", example = "Bad Request")
    String error,
    @Schema(description = "Detailed error message")
    String message,
    @Schema(description = "Request path that produced the error", example = "/api/source-retrieval/sources/99")
    String path
) {}
