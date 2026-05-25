package coleman.demo.ai.source.retrieval.service;

import coleman.demo.ai.source.retrieval.exception.AiProcessingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AiSummaryServiceTest {

  @Mock
  ChatClient.Builder chatClientBuilder;

  @Mock(answer = Answers.RETURNS_DEEP_STUBS)
  ChatClient chatClient;

  AiSummaryService service;

  @BeforeEach
  void setUp() {
    when(chatClientBuilder.build()).thenReturn(chatClient);
    // retryDelayMs=0 to keep tests fast
    service = new AiSummaryService(chatClientBuilder, 2, 0L);
  }

  @Test
  void shouldRetryOnce_whenFirstAiCallFails() {
    when(chatClient.prompt(anyString()).call().content())
        .thenThrow(new RuntimeException("AI unavailable"))
        .thenReturn("Summary on retry");
    // Clear interactions recorded during when() setup — RETURNS_DEEP_STUBS counts them
    clearInvocations(chatClient);

    String result = service.generateBriefSummary("content", "https://example.com");

    assertThat(result).isEqualTo("Summary on retry");
    verify(chatClient, times(2)).prompt(anyString());
  }

  @Test
  void shouldThrowAiProcessingException_whenAllRetriesExhausted() {
    when(chatClient.prompt(anyString()).call().content())
        .thenThrow(new RuntimeException("AI down"));

    assertThatThrownBy(() -> service.generateBriefSummary("content", "https://example.com"))
        .isInstanceOf(AiProcessingException.class)
        .hasMessageContaining("2 attempts");
  }
}
