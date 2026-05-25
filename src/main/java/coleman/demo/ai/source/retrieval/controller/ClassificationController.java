package coleman.demo.ai.source.retrieval.controller;

import coleman.demo.ai.source.retrieval.dto.request.ClassificationRequest;
import coleman.demo.ai.source.retrieval.dto.response.ClassificationResponse;
import coleman.demo.ai.source.retrieval.dto.response.OverviewCategoryResponse;
import coleman.demo.ai.source.retrieval.service.ClassificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** REST API for managing source classifications and powering the Overview dashboard tab. */
@Tag(name = "Classifications", description = "Manage source classifications and retrieve the dashboard overview")
@RestController
@RequestMapping("/api/source-retrieval/classifications")
public class ClassificationController {

  private final ClassificationService classificationService;

  ClassificationController(ClassificationService classificationService) {
    this.classificationService = classificationService;
  }

  @Operation(summary = "List all classifications")
  @ApiResponse(responseCode = "200", description = "Classifications list")
  @GetMapping
  public List<ClassificationResponse> getAllClassifications() {
    return classificationService.getAllClassifications();
  }

  @Operation(
      summary = "Get overview data for all classifications",
      description = "Returns each classification with its source count and complete source list — "
          + "used by the Overview dashboard tab.")
  @ApiResponse(responseCode = "200", description = "Overview data per classification")
  @GetMapping("/overview")
  public List<OverviewCategoryResponse> getOverview() {
    return classificationService.getOverview();
  }

  @Operation(summary = "Create a classification")
  @ApiResponse(responseCode = "201", description = "Classification created")
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public ClassificationResponse createClassification(
      @Valid @RequestBody ClassificationRequest request) {
    return classificationService.createClassification(request.name(), request.description());
  }

  @Operation(summary = "Delete a classification",
      description = "Sources referencing this classification will have their classification set to null.")
  @ApiResponse(responseCode = "204", description = "Classification deleted")
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteClassification(@PathVariable Long id) {
    classificationService.deleteClassification(id);
  }
}
