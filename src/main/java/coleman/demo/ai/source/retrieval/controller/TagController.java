package coleman.demo.ai.source.retrieval.controller;

import coleman.demo.ai.source.retrieval.dto.request.TagRequest;
import coleman.demo.ai.source.retrieval.dto.response.TagResponse;
import coleman.demo.ai.source.retrieval.service.TagService;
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

/** REST API for managing the shared tag vocabulary used to categorise sources. */
@Tag(name = "Tags", description = "Manage tags for categorising sources")
@RestController
@RequestMapping("/api/source-retrieval/tags")
public class TagController {

  private final TagService tagService;

  TagController(TagService tagService) {
    this.tagService = tagService;
  }

  @Operation(summary = "List all tags")
  @ApiResponse(responseCode = "200", description = "Tags list")
  @GetMapping
  public List<TagResponse> getAllTags() {
    return tagService.getAllTags();
  }

  @Operation(
      summary = "Create or find a tag",
      description = "Idempotent — returns the existing tag if the name already exists (case-insensitive).")
  @ApiResponse(responseCode = "201", description = "Tag created or found")
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public TagResponse createTag(@Valid @RequestBody TagRequest request) {
    return tagService.findOrCreate(request.name());
  }

  @Operation(summary = "Delete a tag",
      description = "Sources that use this tag lose the association via the join table.")
  @ApiResponse(responseCode = "204", description = "Tag deleted")
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteTag(@PathVariable Long id) {
    tagService.deleteTag(id);
  }
}
