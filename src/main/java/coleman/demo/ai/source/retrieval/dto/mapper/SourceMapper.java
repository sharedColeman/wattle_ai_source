package coleman.demo.ai.source.retrieval.dto.mapper;

import coleman.demo.ai.source.retrieval.domain.IngestionJob;
import coleman.demo.ai.source.retrieval.domain.Source;
import coleman.demo.ai.source.retrieval.domain.Tag;
import coleman.demo.ai.source.retrieval.dto.response.IngestionStatusResponse;
import coleman.demo.ai.source.retrieval.dto.response.PagedResponse;
import coleman.demo.ai.source.retrieval.dto.response.SourceResponse;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Static mapping helpers — no MapStruct to keep the dependency list minimal. */
public final class SourceMapper {

  private SourceMapper() {}

  /** Maps a Source entity to its API response representation. */
  public static SourceResponse toResponse(Source source) {
    Set<String> tagNames = source.getTags().stream()
        .map(Tag::getName)
        .collect(Collectors.toSet());
    Long classificationId = source.getClassification() != null
        ? source.getClassification().getId() : null;
    String classificationName = source.getClassification() != null
        ? source.getClassification().getName() : null;
    return new SourceResponse(
        source.getId(),
        source.getUrl(),
        source.getTitle(),
        source.getBriefSummary(),
        source.getDetailedSummary(),
        source.getNotes(),
        source.isRead(),
        classificationId,
        classificationName,
        tagNames,
        source.getDateAdded(),
        source.getUpdatedAt());
  }

  /** Wraps a Spring Data page of Source entities into a paged DTO response. */
  public static PagedResponse<SourceResponse> toPagedResponse(Page<Source> page) {
    List<SourceResponse> content = page.getContent().stream()
        .map(SourceMapper::toResponse)
        .toList();
    return new PagedResponse<>(
        content,
        page.getNumber(),
        page.getSize(),
        page.getTotalElements(),
        page.getTotalPages());
  }

  /** Maps an IngestionJob entity to its status response DTO, computing percent complete. */
  public static IngestionStatusResponse toStatusResponse(IngestionJob job) {
    int total = job.getTotalUrls();
    int pct = total > 0 ? (job.getProcessed() * 100 / total) : 0;
    return new IngestionStatusResponse(
        job.getId(),
        job.getStatus().name(),
        total,
        job.getProcessed(),
        job.getFailedCount(),
        job.getErrorMessage(),
        pct);
  }
}
