package coleman.demo.ai.source.retrieval.controller;

import coleman.demo.ai.source.retrieval.dto.request.IngestionRequest;
import coleman.demo.ai.source.retrieval.dto.response.IngestionStatusResponse;
import coleman.demo.ai.source.retrieval.exception.ErrorResponse;
import coleman.demo.ai.source.retrieval.service.IngestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** REST API for submitting URL ingestion jobs, polling progress, and cancelling in-flight jobs. */
@Tag(name = "Ingestion", description = "Start, monitor, and cancel URL ingestion jobs")
@RestController
@RequestMapping("/api/source-retrieval/ingestion")
public class IngestionController {

  private final IngestionService ingestionService;

  IngestionController(IngestionService ingestionService) {
    this.ingestionService = ingestionService;
  }

  @Operation(
      summary = "Submit URLs for ingestion",
      description = "Creates an ingestion job and starts processing asynchronously. "
          + "Returns immediately with PENDING status; poll /{jobId}/status to track progress.")
  @ApiResponses({
      @ApiResponse(responseCode = "202", description = "Ingestion job accepted",
          content = @Content(schema = @Schema(implementation = IngestionStatusResponse.class))),
      @ApiResponse(responseCode = "400", description = "Validation failed — empty or invalid URL list",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  @PostMapping("/start")
  @ResponseStatus(HttpStatus.ACCEPTED)
  public IngestionStatusResponse startIngestion(@Valid @RequestBody IngestionRequest request) {
    return ingestionService.startIngestion(request.urls());
  }

  @Operation(summary = "Cancel an ingestion job",
      description = "Sets status to CANCELLED; the async loop stops on its next iteration.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Job cancelled or already in a terminal state",
          content = @Content(schema = @Schema(implementation = IngestionStatusResponse.class))),
      @ApiResponse(responseCode = "422", description = "Job not found",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  @PostMapping("/{jobId}/cancel")
  public IngestionStatusResponse cancelIngestion(@PathVariable Long jobId) {
    return ingestionService.cancelIngestion(jobId);
  }

  @Operation(summary = "Get ingestion job status")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Current job status",
          content = @Content(schema = @Schema(implementation = IngestionStatusResponse.class))),
      @ApiResponse(responseCode = "422", description = "Job not found",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  @GetMapping("/{jobId}/status")
  public IngestionStatusResponse getStatus(@PathVariable Long jobId) {
    return ingestionService.getStatus(jobId);
  }
}
