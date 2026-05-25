package coleman.demo.ai.source.retrieval.service;

import coleman.demo.ai.source.retrieval.domain.Classification;
import coleman.demo.ai.source.retrieval.domain.Source;
import coleman.demo.ai.source.retrieval.dto.mapper.SourceMapper;
import coleman.demo.ai.source.retrieval.dto.response.ClassificationResponse;
import coleman.demo.ai.source.retrieval.dto.response.OverviewCategoryResponse;
import coleman.demo.ai.source.retrieval.dto.response.SourceResponse;
import coleman.demo.ai.source.retrieval.repository.ClassificationRepository;
import coleman.demo.ai.source.retrieval.repository.SourceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Manages classification lookup, creation, and the full Overview tab dataset. */
@Service
public class ClassificationService {

  private final ClassificationRepository classificationRepository;
  private final SourceRepository sourceRepository;

  ClassificationService(ClassificationRepository classificationRepository,
      SourceRepository sourceRepository) {
    this.classificationRepository = classificationRepository;
    this.sourceRepository = sourceRepository;
  }

  /** Returns all classifications, used to populate filter dropdowns. */
  public List<ClassificationResponse> getAllClassifications() {
    return classificationRepository.findAll().stream()
        .map(c -> new ClassificationResponse(c.getId(), c.getName(), c.getDescription()))
        .toList();
  }

  /**
   * Returns each classification with its complete source list for the Overview tab.
   * N+1 query pattern is intentional — acceptable at personal scale with small collections.
   */
  @Transactional(readOnly = true)
  public List<OverviewCategoryResponse> getOverview() {
    return classificationRepository.findAll().stream()
        .map(c -> {
          List<Source> sources = sourceRepository.findByClassificationId(c.getId());
          List<SourceResponse> responses = sources.stream()
              .map(SourceMapper::toResponse)
              .toList();
          return new OverviewCategoryResponse(c.getId(), c.getName(), sources.size(), responses);
        })
        .toList();
  }

  /**
   * Returns an existing classification by name (case-insensitive) or creates a new one.
   * Used during ingestion to apply AI-suggested classifications without duplicates.
   */
  @Transactional
  public ClassificationResponse findOrCreate(String name) {
    String trimmed = name.trim();
    return classificationRepository.findByNameIgnoreCase(trimmed)
        .map(c -> new ClassificationResponse(c.getId(), c.getName(), c.getDescription()))
        .orElseGet(() -> {
          Classification saved = classificationRepository.save(
              Classification.builder().name(trimmed).build());
          return new ClassificationResponse(saved.getId(), saved.getName(), saved.getDescription());
        });
  }

  /**
   * Creates a new classification with the given name and description.
   * Used by the REST API; distinct from findOrCreate which is used by the ingestion flow.
   */
  @Transactional
  public ClassificationResponse createClassification(String name, String description) {
    Classification saved = classificationRepository.save(
        Classification.builder().name(name).description(description).build());
    return new ClassificationResponse(saved.getId(), saved.getName(), saved.getDescription());
  }

  /**
   * Removes a classification by ID.
   * Sources referencing it will have classification set to null (ON DELETE SET NULL in DDL).
   */
  @Transactional
  public void deleteClassification(Long id) {
    classificationRepository.deleteById(id);
  }
}
