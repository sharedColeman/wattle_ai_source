package coleman.demo.ai.source.retrieval.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class IngestionJobTest {

  @Test
  void shouldSetCreatedAtAndDefaultStatus_whenPrePersistCalled() {
    IngestionJob job = new IngestionJob();
    job.onPrePersist();
    assertThat(job.getCreatedAt()).isNotNull();
    assertThat(job.getStatus()).isEqualTo(IngestionStatus.PENDING);
  }

  @Test
  void shouldPreserveExistingStatus_whenPrePersistCalledWithStatusAlreadySet() {
    IngestionJob job = new IngestionJob();
    job.setStatus(IngestionStatus.RUNNING);
    job.onPrePersist();
    assertThat(job.getStatus()).isEqualTo(IngestionStatus.RUNNING);
  }

  @Test
  void shouldIncrementProcessed_whenIncrementProcessedCalled() {
    IngestionJob job = new IngestionJob();
    job.setProcessed(3);
    job.incrementProcessed();
    assertThat(job.getProcessed()).isEqualTo(4);
  }

  @Test
  void shouldIncrementFailedCount_whenIncrementFailedCalled() {
    IngestionJob job = new IngestionJob();
    job.setFailedCount(1);
    job.incrementFailed("fetch timeout");
    assertThat(job.getFailedCount()).isEqualTo(2);
    assertThat(job.getErrorMessage()).isEqualTo("fetch timeout");
  }
}
