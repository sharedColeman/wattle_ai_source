package coleman.demo.ai.source.retrieval.domain;

import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class SourceEntityTest {

  @Test
  void shouldSetTimestamps_whenPrePersistCalled() {
    Source source = new Source();
    source.onPrePersist();
    assertThat(source.getDateAdded()).isNotNull();
    assertThat(source.getUpdatedAt()).isNotNull();
  }

  @Test
  void shouldUpdateUpdatedAt_whenPreUpdateCalled() throws InterruptedException {
    Source source = new Source();
    source.onPrePersist();
    OffsetDateTime original = source.getUpdatedAt();
    Thread.sleep(5);
    source.onPreUpdate();
    assertThat(source.getUpdatedAt()).isAfterOrEqualTo(original);
  }

  @Test
  void shouldBeEqual_whenSameId() {
    Source s1 = new Source();
    s1.setId(1L);
    Source s2 = new Source();
    s2.setId(1L);
    assertThat(s1).isEqualTo(s2);
    assertThat(s1.hashCode()).isEqualTo(s2.hashCode());
  }

  @Test
  void shouldNotBeEqual_whenDifferentId() {
    Source s1 = new Source();
    s1.setId(1L);
    Source s2 = new Source();
    s2.setId(2L);
    assertThat(s1).isNotEqualTo(s2);
  }

  @Test
  void shouldNotBeEqual_whenOneIdIsNull() {
    Source s1 = new Source();
    s1.setId(1L);
    Source s2 = new Source();
    assertThat(s1).isNotEqualTo(s2);
  }
}
