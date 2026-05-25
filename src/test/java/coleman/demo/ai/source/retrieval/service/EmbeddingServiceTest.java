package coleman.demo.ai.source.retrieval.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.embedding.EmbeddingModel;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmbeddingServiceTest {

  @Mock
  EmbeddingModel embeddingModel;

  EmbeddingService service;

  @BeforeEach
  void setUp() {
    service = new EmbeddingService(embeddingModel, 2, 0L);
  }

  @Test
  void shouldReturnEmbedding_whenEmbedCalled() {
    float[] expected = new float[1024];
    when(embeddingModel.embed(anyString())).thenReturn(expected);

    float[] result = service.embed("some text");

    assertThat(result).isSameAs(expected);
  }

  @Test
  void shouldReturnNull_whenEmbeddingFailsAfterRetries() {
    when(embeddingModel.embed(anyString()))
        .thenThrow(new RuntimeException("Embedding service unavailable"));

    float[] result = service.embed("some text");

    assertThat(result).isNull();
    verify(embeddingModel, times(2)).embed(anyString());
  }
}
