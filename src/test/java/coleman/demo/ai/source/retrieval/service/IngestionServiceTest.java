package coleman.demo.ai.source.retrieval.service;

import coleman.demo.ai.source.retrieval.domain.Classification;
import coleman.demo.ai.source.retrieval.domain.IngestionJob;
import coleman.demo.ai.source.retrieval.domain.IngestionStatus;
import coleman.demo.ai.source.retrieval.domain.Source;
import coleman.demo.ai.source.retrieval.domain.Tag;
import coleman.demo.ai.source.retrieval.dto.response.IngestionStatusResponse;
import coleman.demo.ai.source.retrieval.exception.AiProcessingException;
import coleman.demo.ai.source.retrieval.repository.ClassificationRepository;
import coleman.demo.ai.source.retrieval.repository.IngestionJobRepository;
import coleman.demo.ai.source.retrieval.repository.SourceRepository;
import coleman.demo.ai.source.retrieval.repository.TagRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests IngestionJobProcessor (per-URL logic) and IngestionService (job lifecycle) using Mockito.
 * No Spring context — all dependencies are mocked.
 */
@ExtendWith(MockitoExtension.class)
class IngestionServiceTest {

  // --- Shared mocks ---
  @Mock IngestionJobRepository ingestionJobRepository;
  @Mock SourceRepository sourceRepository;
  @Mock TagRepository tagRepository;
  @Mock ClassificationRepository classificationRepository;
  @Mock ContentFetchService contentFetchService;
  @Mock AiSummaryService aiSummaryService;
  @Mock EmbeddingService embeddingService;
  @Mock IngestionJobProcessor processorMock;

  IngestionJobProcessor processor;
  IngestionService service;

  @BeforeEach
  void setUp() {
    processor = new IngestionJobProcessor(
        ingestionJobRepository, sourceRepository, tagRepository,
        classificationRepository, contentFetchService, aiSummaryService, embeddingService);
    service = new IngestionService(ingestionJobRepository, processorMock);
  }

  // ---- IngestionJobProcessor tests ----

  @Test
  void shouldSkipDuplicateUrl_whenUrlAlreadyExists() {
    IngestionJob job = jobWithStatus(IngestionStatus.RUNNING);
    when(ingestionJobRepository.findById(1L)).thenReturn(Optional.of(job));
    when(sourceRepository.existsByUrl("https://example.com")).thenReturn(true);

    processor.processSingleUrl(1L, "https://example.com");

    verify(contentFetchService, never()).fetch(anyString());
    assertThat(job.getProcessed()).isEqualTo(1);
  }

  @Test
  void shouldIncrementFailedCount_whenContentFetchFails() {
    IngestionJob job = jobWithStatus(IngestionStatus.RUNNING);
    when(ingestionJobRepository.findById(1L)).thenReturn(Optional.of(job));
    when(sourceRepository.existsByUrl(anyString())).thenReturn(false);
    when(contentFetchService.fetch(anyString()))
        .thenThrow(new RuntimeException("Network error"));

    processor.processSingleUrl(1L, "https://example.com");

    assertThat(job.getFailedCount()).isEqualTo(1);
  }

  @Test
  void shouldIncrementFailedCount_whenAiCallFails() {
    IngestionJob job = jobWithStatus(IngestionStatus.RUNNING);
    when(ingestionJobRepository.findById(1L)).thenReturn(Optional.of(job));
    when(sourceRepository.existsByUrl(anyString())).thenReturn(false);
    when(contentFetchService.fetch(anyString()))
        .thenReturn(new ExtractedContent("Title", "Content"));
    when(aiSummaryService.generateBriefSummary(anyString(), anyString()))
        .thenThrow(new AiProcessingException("AI down"));

    processor.processSingleUrl(1L, "https://example.com");

    assertThat(job.getFailedCount()).isEqualTo(1);
    verify(sourceRepository, never()).save(any(Source.class));
  }

  @Test
  void shouldAutoApplyAiSuggestedTagsAndClassification() {
    IngestionJob job = jobWithStatus(IngestionStatus.RUNNING);
    when(ingestionJobRepository.findById(1L)).thenReturn(Optional.of(job));
    when(sourceRepository.existsByUrl(anyString())).thenReturn(false);
    when(contentFetchService.fetch(anyString()))
        .thenReturn(new ExtractedContent("Title", "Content"));
    when(aiSummaryService.generateBriefSummary(anyString(), anyString())).thenReturn("Brief");
    when(aiSummaryService.generateDetailedSummary(anyString(), anyString())).thenReturn("Detailed");
    when(aiSummaryService.suggestTags(anyString())).thenReturn(List.of("Java", "Spring"));
    when(aiSummaryService.suggestClassification(anyString())).thenReturn("Technology");
    when(embeddingService.embed(anyString())).thenReturn(new float[1024]);
    when(tagRepository.findByNameIgnoreCase(anyString())).thenReturn(Optional.empty());
    when(tagRepository.save(any(Tag.class))).thenAnswer(inv -> inv.getArgument(0));
    when(classificationRepository.findByNameIgnoreCase(anyString())).thenReturn(Optional.empty());
    when(classificationRepository.save(any(Classification.class)))
        .thenAnswer(inv -> inv.getArgument(0));
    when(sourceRepository.save(any(Source.class))).thenAnswer(inv -> inv.getArgument(0));

    processor.processSingleUrl(1L, "https://example.com");

    verify(sourceRepository).save(argThat(s -> !s.getTags().isEmpty()
        && s.getClassification() != null));
    assertThat(job.getProcessed()).isEqualTo(1);
  }

  // ---- IngestionService tests ----

  @Test
  void shouldCancelJob_whenCancelRequested() {
    IngestionJob job = jobWithStatus(IngestionStatus.RUNNING);
    when(ingestionJobRepository.findById(1L)).thenReturn(Optional.of(job));
    when(ingestionJobRepository.save(job)).thenReturn(job);

    IngestionStatusResponse response = service.cancelIngestion(1L);

    assertThat(job.getStatus()).isEqualTo(IngestionStatus.CANCELLED);
    assertThat(response.status()).isEqualTo("CANCELLED");
  }

  // ---- helpers ----

  private static IngestionJob jobWithStatus(IngestionStatus status) {
    IngestionJob job = IngestionJob.builder().totalUrls(1).build();
    job.setStatus(status);
    return job;
  }
}
