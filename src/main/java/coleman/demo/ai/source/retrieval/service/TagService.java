package coleman.demo.ai.source.retrieval.service;

import coleman.demo.ai.source.retrieval.domain.Tag;
import coleman.demo.ai.source.retrieval.dto.response.TagResponse;
import coleman.demo.ai.source.retrieval.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Manages tag lookup and creation; tags are shared vocabulary used across all sources. */
@Service
public class TagService {

  private final TagRepository tagRepository;

  TagService(TagRepository tagRepository) {
    this.tagRepository = tagRepository;
  }

  /** Returns all tags in repository default order. */
  public List<TagResponse> getAllTags() {
    return tagRepository.findAll().stream()
        .map(t -> new TagResponse(t.getId(), t.getName()))
        .toList();
  }

  /**
   * Returns an existing tag by name (case-insensitive) or creates a new one.
   * Used during ingestion to deduplicate AI-suggested tag names.
   */
  @Transactional
  public TagResponse findOrCreate(String name) {
    String trimmed = name.trim();
    return tagRepository.findByNameIgnoreCase(trimmed)
        .map(t -> new TagResponse(t.getId(), t.getName()))
        .orElseGet(() -> {
          Tag saved = tagRepository.save(Tag.builder().name(trimmed).build());
          return new TagResponse(saved.getId(), saved.getName());
        });
  }

  /** Removes a tag by ID; sources with this tag lose the association via the join table. */
  @Transactional
  public void deleteTag(Long id) {
    tagRepository.deleteById(id);
  }
}
