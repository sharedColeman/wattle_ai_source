package coleman.demo.ai.source.retrieval.repository;

import coleman.demo.ai.source.retrieval.domain.Classification;
import coleman.demo.ai.source.retrieval.domain.Source;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@EnabledIfSystemProperty(named = "it.enabled", matches = "true")
@Transactional
class SourceRepositoryIT {

  @Autowired private SourceRepository sourceRepository;
  @Autowired private ClassificationRepository classificationRepository;

  @Test
  void shouldFindSourcesByTextSearch_whenQueryMatches() {
    Page<Source> results = sourceRepository.search("%sample%", null, null, PageRequest.of(0, 10));
    assertThat(results.getContent()).isNotEmpty();
    assertThat(results.getContent()).allMatch(s ->
        (s.getTitle() != null && s.getTitle().toLowerCase().contains("sample")) ||
        (s.getBriefSummary() != null && s.getBriefSummary().toLowerCase().contains("sample")));
  }

  @Test
  void shouldReturnEmpty_whenSearchQueryMatchesNothing() {
    Page<Source> results = sourceRepository.search("%xyznotfound_unique_abc%", null, null, PageRequest.of(0, 10));
    assertThat(results.getContent()).isEmpty();
  }

  @Test
  void shouldFilterByClassification_whenClassificationIdProvided() {
    Classification tech = classificationRepository.findByNameIgnoreCase("Technology").orElseThrow();
    sourceRepository.saveAndFlush(
        Source.builder().url("https://classify-test.example.com").classification(tech).build());

    Page<Source> results = sourceRepository.search("%", tech.getId(), null, PageRequest.of(0, 10));
    assertThat(results.getContent()).isNotEmpty();
    assertThat(results.getContent()).allMatch(s ->
        s.getClassification() != null && s.getClassification().getId().equals(tech.getId()));
  }

  @Test
  void shouldFindSimilarSources_whenEmbeddingProvided() {
    float[] embeddingA = new float[1024];
    float[] embeddingB = new float[1024];
    Arrays.fill(embeddingA, 0.5f);
    Arrays.fill(embeddingB, 0.9f);

    Source a = sourceRepository.saveAndFlush(
        Source.builder().url("https://sim-a.example.com").embedding(embeddingA).build());
    sourceRepository.saveAndFlush(
        Source.builder().url("https://sim-b.example.com").embedding(embeddingB).build());

    List<Source> similar = sourceRepository.findSimilarByEmbedding(
        a.getId(), toVectorString(embeddingA), 5);

    assertThat(similar).isNotEmpty();
    assertThat(similar).noneMatch(s -> s.getId().equals(a.getId()));
  }

  @Test
  void shouldReturnTrue_whenUrlAlreadyExists() {
    assertThat(sourceRepository.existsByUrl("https://example.com/article-1")).isTrue();
  }

  @Test
  void shouldReturnFalse_whenUrlDoesNotExist() {
    assertThat(sourceRepository.existsByUrl("https://not-in-db.example.com/xyz")).isFalse();
  }

  private static String toVectorString(float[] embedding) {
    StringBuilder sb = new StringBuilder("[");
    for (int i = 0; i < embedding.length; i++) {
      if (i > 0) sb.append(",");
      sb.append(embedding[i]);
    }
    return sb.append("]").toString();
  }
}
