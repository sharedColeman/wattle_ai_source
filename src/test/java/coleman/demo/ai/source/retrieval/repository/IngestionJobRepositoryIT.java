package coleman.demo.ai.source.retrieval.repository;

import coleman.demo.ai.source.retrieval.domain.IngestionJob;
import coleman.demo.ai.source.retrieval.domain.IngestionStatus;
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
class IngestionJobRepositoryIT {

  @Autowired private IngestionJobRepository ingestionJobRepository;

  @Test
  void shouldFindMostRecentJobByStatus_whenMatchingJobExists() {
    IngestionJob pending = ingestionJobRepository.saveAndFlush(
        IngestionJob.builder().status(IngestionStatus.PENDING).totalUrls(5).build());
    ingestionJobRepository.saveAndFlush(
        IngestionJob.builder().status(IngestionStatus.COMPLETED).totalUrls(3).build());

    Optional<IngestionJob> found = ingestionJobRepository
        .findFirstByStatusInOrderByCreatedAtDesc(List.of(IngestionStatus.PENDING, IngestionStatus.RUNNING));

    assertThat(found).isPresent();
    assertThat(found.get().getId()).isEqualTo(pending.getId());
  }

  @Test
  void shouldReturnEmpty_whenNoJobMatchesStatus() {
    Optional<IngestionJob> found = ingestionJobRepository
        .findFirstByStatusInOrderByCreatedAtDesc(List.of(IngestionStatus.RUNNING));
    assertThat(found).isEmpty();
  }
}
