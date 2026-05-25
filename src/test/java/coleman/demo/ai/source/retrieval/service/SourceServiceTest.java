package coleman.demo.ai.source.retrieval.service;

import coleman.demo.ai.source.retrieval.domain.Source;
import coleman.demo.ai.source.retrieval.dto.response.PagedResponse;
import coleman.demo.ai.source.retrieval.dto.response.SourceResponse;
import coleman.demo.ai.source.retrieval.exception.SourceNotFoundException;
import coleman.demo.ai.source.retrieval.repository.ClassificationRepository;
import coleman.demo.ai.source.retrieval.repository.SourceRepository;
import coleman.demo.ai.source.retrieval.repository.TagRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SourceServiceTest {

  @Mock
  SourceRepository sourceRepository;

  @Mock
  TagRepository tagRepository;

  @Mock
  ClassificationRepository classificationRepository;

  SourceService service;

  @BeforeEach
  void setUp() {
    service = new SourceService(sourceRepository, tagRepository, classificationRepository);
  }

  @Test
  void shouldThrowNotFoundException_whenSourceIdNotFound() {
    when(sourceRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.getById(99L))
        .isInstanceOf(SourceNotFoundException.class)
        .hasMessageContaining("99");
  }

  @Test
  void shouldReturnEmpty_whenNoEmbeddingForSimilarSearch() {
    // Source with no embedding — similarity search should be skipped
    Source source = Source.builder().url("https://example.com").build();
    when(sourceRepository.findById(1L)).thenReturn(Optional.of(source));

    List<SourceResponse> result = service.findSimilar(1L, 5);

    assertThat(result).isEmpty();
    verify(sourceRepository, never()).findSimilarByEmbedding(anyLong(), anyString(), anyInt());
  }

  @Test
  void shouldBuildMatchAllPattern_whenQueryIsBlank() {
    when(sourceRepository.search(eq("%"), isNull(), isNull(), any()))
        .thenReturn(new PageImpl<>(List.of()));

    PagedResponse<SourceResponse> result = service.search("", null, null, PageRequest.of(0, 10));

    assertThat(result.content()).isEmpty();
    verify(sourceRepository).search(eq("%"), isNull(), isNull(), any());
  }

  @Test
  void shouldBuildLikePattern_whenQueryIsProvided() {
    when(sourceRepository.search(eq("%java%"), isNull(), isNull(), any()))
        .thenReturn(new PageImpl<>(List.of()));

    service.search("Java", null, null, PageRequest.of(0, 10));

    verify(sourceRepository).search(eq("%java%"), isNull(), isNull(), any());
  }
}
