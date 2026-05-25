package coleman.demo.ai.source.retrieval.service;

import coleman.demo.ai.source.retrieval.domain.Classification;
import coleman.demo.ai.source.retrieval.domain.IngestionJob;
import coleman.demo.ai.source.retrieval.domain.IngestionStatus;
import coleman.demo.ai.source.retrieval.domain.Source;
import coleman.demo.ai.source.retrieval.domain.Tag;
import coleman.demo.ai.source.retrieval.exception.IngestionException;
import coleman.demo.ai.source.retrieval.repository.ClassificationRepository;
import coleman.demo.ai.source.retrieval.repository.IngestionJobRepository;
import coleman.demo.ai.source.retrieval.repository.SourceRepository;
import coleman.demo.ai.source.retrieval.repository.TagRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Handles per-URL ingestion processing and job state transitions, each in their own transaction.
 * Extracted from IngestionService so that @Transactional and @Async are intercepted correctly —
 * Spring AOP proxies only intercept cross-bean calls, not self-invocations.
 */
@Service
class IngestionJobProcessor {

  private static final Logger log = LogManager.getLogger(IngestionJobProcessor.class);

  private final IngestionJobRepository ingestionJobRepository;
  private final SourceRepository sourceRepository;
  private final TagRepository tagRepository;
  private final ClassificationRepository classificationRepository;
  private final ContentFetchService contentFetchService;
  private final AiSummaryService aiSummaryService;
  private final EmbeddingService embeddingService;

  IngestionJobProcessor(
      IngestionJobRepository ingestionJobRepository,
      SourceRepository sourceRepository,
      TagRepository tagRepository,
      ClassificationRepository classificationRepository,
      ContentFetchService contentFetchService,
      AiSummaryService aiSummaryService,
      EmbeddingService embeddingService) {
    this.ingestionJobRepository = ingestionJobRepository;
    this.sourceRepository = sourceRepository;
    this.tagRepository = tagRepository;
    this.classificationRepository = classificationRepository;
    this.contentFetchService = contentFetchService;
    this.aiSummaryService = aiSummaryService;
    this.embeddingService = embeddingService;
  }

  /**
   * Drives the async ingestion loop in the ingestionExecutor thread pool.
   * Checks for cancellation before each URL and delegates per-URL work to processSingleUrl.
   */
  @Async("ingestionExecutor")
  public void runIngestion(Long jobId, List<String> urls) {
    log.info("Starting ingestion job {} for {} URLs", jobId, urls.size());
    markRunning(jobId);
    try {
      for (String url : urls) {
        if (isCancelled(jobId)) {
          log.info("Ingestion job {} cancelled", jobId);
          return;
        }
        processSingleUrl(jobId, url);
      }
    } finally {
      if (!isCancelled(jobId)) {
        markFinished(jobId);
      }
      log.info("Ingestion job {} finished", jobId);
    }
  }

  /** Transitions the job to RUNNING and records start time. */
  @Transactional
  public void markRunning(Long jobId) {
    IngestionJob job = getJob(jobId);
    job.setStatus(IngestionStatus.RUNNING);
    job.setStartedAt(OffsetDateTime.now());
    ingestionJobRepository.save(job);
  }

  /** Transitions the job to COMPLETED or FAILED and records completion time. */
  @Transactional
  public void markFinished(Long jobId) {
    IngestionJob job = getJob(jobId);
    job.setCompletedAt(OffsetDateTime.now());
    boolean allFailed = job.getTotalUrls() > 0 && job.getFailedCount() >= job.getTotalUrls();
    job.setStatus(allFailed ? IngestionStatus.FAILED : IngestionStatus.COMPLETED);
    ingestionJobRepository.save(job);
  }

  /**
   * Re-reads the job status from DB to detect external cancellations set by other threads.
   * Called before each URL iteration to allow timely cancellation.
   */
  @Transactional(readOnly = true)
  public boolean isCancelled(Long jobId) {
    return ingestionJobRepository.findById(jobId)
        .map(job -> job.getStatus() == IngestionStatus.CANCELLED)
        .orElse(false);
  }

  /**
   * Processes a single URL within its own transaction so that a failure on one URL
   * does not roll back progress on previously processed URLs.
   * Duplicate URLs are silently counted as processed and skipped.
   */
  @Transactional
  public void processSingleUrl(Long jobId, String url) {
    IngestionJob job = getJob(jobId);

    if (sourceRepository.existsByUrl(url)) {
      log.debug("Skipping duplicate URL: {}", url);
      job.incrementProcessed();
      ingestionJobRepository.save(job);
      return;
    }

    try {
      ExtractedContent content = contentFetchService.fetch(url);
      String brief = aiSummaryService.generateBriefSummary(content.text(), url);
      String detailed = aiSummaryService.generateDetailedSummary(content.text(), url);
      List<String> suggestedTags = aiSummaryService.suggestTags(content.text());
      String suggestedClass = aiSummaryService.suggestClassification(content.text());
      float[] embedding = embeddingService.embed(content.title() + " " + brief);

      Set<Tag> tags = resolveOrCreateTags(suggestedTags);
      Classification classification = resolveOrCreateClassification(suggestedClass);

      Source source = Source.builder()
          .url(url)
          .title(content.title())
          .briefSummary(brief)
          .detailedSummary(detailed)
          .fullContent(content.text())
          .tags(tags)
          .classification(classification)
          .embedding(embedding)
          .build();
      sourceRepository.save(source);
      job.incrementProcessed();
      ingestionJobRepository.save(job);
    } catch (Exception e) {
      log.warn("Failed to process URL {}: {}", url, e.getMessage());
      job.incrementFailed(e.getMessage());
      ingestionJobRepository.save(job);
    }
  }

  private Set<Tag> resolveOrCreateTags(List<String> tagNames) {
    Set<Tag> tags = new HashSet<>();
    for (String name : tagNames) {
      String trimmed = name.trim();
      if (!trimmed.isBlank()) {
        Tag tag = tagRepository.findByNameIgnoreCase(trimmed)
            .orElseGet(() -> tagRepository.save(Tag.builder().name(trimmed).build()));
        tags.add(tag);
      }
    }
    return tags;
  }

  private Classification resolveOrCreateClassification(String name) {
    String trimmed = name.trim();
    return classificationRepository.findByNameIgnoreCase(trimmed)
        .orElseGet(() -> classificationRepository.save(
            Classification.builder().name(trimmed).build()));
  }

  private IngestionJob getJob(Long jobId) {
    return ingestionJobRepository.findById(jobId)
        .orElseThrow(() -> new IngestionException("Ingestion job not found: " + jobId));
  }
}
