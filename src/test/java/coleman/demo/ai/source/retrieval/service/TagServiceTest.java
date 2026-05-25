package coleman.demo.ai.source.retrieval.service;

import coleman.demo.ai.source.retrieval.domain.Tag;
import coleman.demo.ai.source.retrieval.dto.response.TagResponse;
import coleman.demo.ai.source.retrieval.repository.TagRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TagServiceTest {

  @Mock
  TagRepository tagRepository;

  TagService service;

  @BeforeEach
  void setUp() {
    service = new TagService(tagRepository);
  }

  @Test
  void shouldReturnAllTags_whenGetAllTagsCalled() {
    when(tagRepository.findAll()).thenReturn(List.of(Tag.builder().name("Java").build()));

    List<TagResponse> result = service.getAllTags();

    assertThat(result).hasSize(1);
    assertThat(result.get(0).name()).isEqualTo("Java");
  }

  @Test
  void shouldReturnExistingTag_whenTagAlreadyExists() {
    Tag existing = Tag.builder().name("Java").build();
    when(tagRepository.findByNameIgnoreCase("Java")).thenReturn(Optional.of(existing));

    TagResponse result = service.findOrCreate("Java");

    assertThat(result.name()).isEqualTo("Java");
    verify(tagRepository, never()).save(any());
  }

  @Test
  void shouldCreateTag_whenTagDoesNotExist() {
    when(tagRepository.findByNameIgnoreCase("NewTag")).thenReturn(Optional.empty());
    when(tagRepository.save(any(Tag.class))).thenAnswer(inv -> inv.getArgument(0));

    TagResponse result = service.findOrCreate("NewTag");

    assertThat(result.name()).isEqualTo("NewTag");
    verify(tagRepository).save(any(Tag.class));
  }
}
