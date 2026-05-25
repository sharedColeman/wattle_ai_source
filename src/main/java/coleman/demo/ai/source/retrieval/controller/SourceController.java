package coleman.demo.ai.source.retrieval.controller;

import coleman.demo.ai.source.retrieval.dto.request.SourceUpdateRequest;
import coleman.demo.ai.source.retrieval.dto.response.PagedResponse;
import coleman.demo.ai.source.retrieval.dto.response.SourceResponse;
import coleman.demo.ai.source.retrieval.exception.ErrorResponse;
import coleman.demo.ai.source.retrieval.service.SourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** REST API for searching, retrieving, updating, deleting, and finding similar sources. */
@Tag(name = "Sources", description = "Search, retrieve, update, delete, and find similar sources")
@RestController
@RequestMapping("/api/source-retrieval/sources")
public class SourceController {

  private final SourceService sourceService;

  SourceController(SourceService sourceService) {
    this.sourceService = sourceService;
  }

  @Operation(
      summary = "Search sources",
      description = "Filters by keyword (title/summary), classification ID, and read status. "
          + "Defaults: page=0, size=20, sort=dateAdded DESC.")
  @ApiResponse(responseCode = "200", description = "Paged source results")
  @GetMapping
  public PagedResponse<SourceResponse> search(
      @RequestParam(required = false) String query,
      @RequestParam(required = false) Long classificationId,
      @RequestParam(required = false) Boolean isRead,
      @PageableDefault(size = 20, sort = "dateAdded", direction = Sort.Direction.DESC) Pageable pageable) {
    return sourceService.search(query, classificationId, isRead, pageable);
  }

  @Operation(summary = "Get a source by ID")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Source found"),
      @ApiResponse(responseCode = "404", description = "Source not found",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  @GetMapping("/{id}")
  public SourceResponse getById(@PathVariable Long id) {
    return sourceService.getById(id);
  }

  @Operation(
      summary = "Update a source",
      description = "Partial update — null fields are ignored. "
          + "AI-generated fields (title, summaries, embedding) are immutable via this endpoint.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Source updated"),
      @ApiResponse(responseCode = "404", description = "Source not found",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  @PutMapping("/{id}")
  public SourceResponse update(@PathVariable Long id, @RequestBody SourceUpdateRequest request) {
    return sourceService.update(id, request);
  }

  @Operation(summary = "Delete a source")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Source deleted"),
      @ApiResponse(responseCode = "404", description = "Source not found",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    sourceService.delete(id);
  }

  @Operation(
      summary = "Find semantically similar sources",
      description = "Uses pgvector cosine similarity on the source's stored embedding. "
          + "Returns an empty list if the source has no embedding.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Similar sources (may be empty)"),
      @ApiResponse(responseCode = "404", description = "Source not found",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  @GetMapping("/{id}/similar")
  public List<SourceResponse> getSimilar(
      @PathVariable Long id,
      @RequestParam(defaultValue = "5") int limit) {
    return sourceService.findSimilar(id, limit);
  }
}
