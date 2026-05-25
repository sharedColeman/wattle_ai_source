package coleman.demo.ai.source.retrieval.repository;

import coleman.demo.ai.source.retrieval.domain.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@EnabledIfSystemProperty(named = "it.enabled", matches = "true")
@Transactional
class TagRepositoryIT {

  @Autowired private TagRepository tagRepository;

  @Test
  void shouldFindTag_whenNameMatchesCaseInsensitive() {
    // V7 testdata inserts tag named "AI"
    Optional<Tag> tag = tagRepository.findByNameIgnoreCase("ai");
    assertThat(tag).isPresent();
    assertThat(tag.get().getName()).isEqualTo("AI");
  }

  @Test
  void shouldReturnEmpty_whenTagNameDoesNotExist() {
    Optional<Tag> tag = tagRepository.findByNameIgnoreCase("nonexistent_tag_xyz");
    assertThat(tag).isEmpty();
  }
}
