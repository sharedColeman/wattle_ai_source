package coleman.demo.ai.source.retrieval.repository;

import coleman.demo.ai.source.retrieval.domain.Classification;
import coleman.demo.ai.source.retrieval.domain.Source;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@EnabledIfSystemProperty(named = "it.enabled", matches = "true")
@Transactional
class ClassificationRepositoryIT {

  @Autowired private ClassificationRepository classificationRepository;
  @Autowired private SourceRepository sourceRepository;

  @Test
  void shouldFindClassification_whenNameMatchesCaseInsensitive() {
    // V7 testdata inserts "Technology"
    Optional<Classification> result = classificationRepository.findByNameIgnoreCase("technology");
    assertThat(result).isPresent();
    assertThat(result.get().getName()).isEqualTo("Technology");
  }

  @Test
  void shouldReturnAllClassificationsWithSourceCount() {
    // V7 testdata has 3 classifications, no sources linked
    List<Object[]> rows = classificationRepository.findAllWithSourceCount();
    assertThat(rows).hasSize(3);
    assertThat(rows).allMatch(row -> (Long) row[1] == 0L);
  }

  @Test
  void shouldReflectCorrectCount_whenSourceLinkedToClassification() {
    Classification tech = classificationRepository.findByNameIgnoreCase("Technology").orElseThrow();
    sourceRepository.saveAndFlush(
        Source.builder().url("https://count-test.example.com").classification(tech).build());

    List<Object[]> rows = classificationRepository.findAllWithSourceCount();
    Object[] techRow = rows.stream()
        .filter(row -> ((Classification) row[0]).getName().equals("Technology"))
        .findFirst().orElseThrow();

    assertThat((Long) techRow[1]).isEqualTo(1L);
  }
}
