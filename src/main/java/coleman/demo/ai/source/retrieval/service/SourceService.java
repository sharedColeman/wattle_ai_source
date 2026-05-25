package coleman.demo.ai.source.retrieval.service;

import coleman.demo.ai.source.retrieval.converter.FloatArrayConverter;
import coleman.demo.ai.source.retrieval.domain.Source;
import coleman.demo.ai.source.retrieval.dto.mapper.SourceMapper;
import coleman.demo.ai.source.retrieval.dto.request.SourceUpdateRequest;
import coleman.demo.ai.source.retrieval.dto.response.PagedResponse;
import coleman.demo.ai.source.retrieval.dto.response.SourceResponse;
import coleman.demo.ai.source.retrieval.exception.SourceNotFoundException;
import coleman.demo.ai.source.retrieval.repository.ClassificationRepository;
import coleman.demo.ai.source.retrieval.repository.SourceRepository;
import coleman.demo.ai.source.retrieval.repository.TagRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

/** Provides search, retrieval, update, and similarity operations over Source entities. */
@Service
public class SourceService {

  private final SourceRepository sourceRepository;
  private final TagRepository tagRepository;
  private final ClassificationRepository classificationRepository;

  SourceService(SourceRepository sourceRepository, TagRepository tagRepository,
      ClassificationRepository classificationRepository) {
    this.sourceRepository = sourceRepository;
    this.tagRepository = tagRepository;
    this.classificationRepository = classificationRepository;
  }

  /**
   * Searches sources by text, classification, and read status.
   * The query is pre-formatted as a LIKE pattern to avoid Hibernate 6 null-parameter
   * type inference issues — "%" matches all, "%term%" filters by keyword.
   */
  @Transactional(readOnly = true)
  public PagedResponse<SourceResponse> search(String query, Long classificationId,
      Boolean isRead, Pageable pageable) {
    String pattern = (query == null || query.isBlank()) ? "%" : "%" + query.toLowerCase() + "%";
    Page<Source> page = sourceRepository.search(pattern, classificationId, isRead, pageable);
    return SourceMapper.toPagedResponse(page);
  }

  /** Returns a single source by ID. Throws {@link SourceNotFoundException} if absent. */
  @Transactional(readOnly = true)
  public SourceResponse getById(Long id) {
    return sourceRepository.findById(id)
        .map(SourceMapper::toResponse)
        .orElseThrow(() -> new SourceNotFoundException(id));
  }

  /**
   * Updates the user-editable fields of a source: notes, tags, classification, and read status.
   * AI-generated fields (title, summaries, embedding) are intentionally immutable here.
   * Null fields in the request are ignored (partial update semantics).
   */
  @Transactional
  public SourceResponse update(Long id, SourceUpdateRequest req) {
    Source source = sourceRepository.findById(id)
        .orElseThrow(() -> new SourceNotFoundException(id));

    if (req.notes() != null) {
      source.setNotes(req.notes());
    }
    if (req.isRead() != null) {
      source.setRead(req.isRead());
    }
    if (req.tagIds() != null) {
      source.setTags(new HashSet<>(tagRepository.findAllById(req.tagIds())));
    }
    if (req.classificationId() != null) {
      classificationRepository.findById(req.classificationId())
          .ifPresent(source::setClassification);
    }
    return SourceMapper.toResponse(sourceRepository.save(source));
  }

  /** Deletes a source by ID. Silent no-op if the source does not exist. */
  @Transactional
  public void delete(Long id) {
    sourceRepository.deleteById(id);
  }

  /**
   * Returns sources similar to the given source using pgvector cosine distance.
   * Returns an empty list if the source has no embedding rather than throwing,
   * so the frontend can display a graceful "no similar sources" state.
   */
  @Transactional(readOnly = true)
  public List<SourceResponse> findSimilar(Long sourceId, int limit) {
    Source source = sourceRepository.findById(sourceId)
        .orElseThrow(() -> new SourceNotFoundException(sourceId));

    if (source.getEmbedding() == null) {
      return List.of();
    }

    return sourceRepository
        .findSimilarByEmbedding(sourceId,
            FloatArrayConverter.toVectorString(source.getEmbedding()), limit)
        .stream()
        .map(SourceMapper::toResponse)
        .toList();
  }
}
