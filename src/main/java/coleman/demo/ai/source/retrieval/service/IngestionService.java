package coleman.demo.ai.source.retrieval.service;

import coleman.demo.ai.source.retrieval.domain.IngestionJob;
import coleman.demo.ai.source.retrieval.domain.IngestionStatus;
import coleman.demo.ai.source.retrieval.dto.mapper.SourceMapper;
import coleman.demo.ai.source.retrieval.dto.response.IngestionStatusResponse;
import coleman.demo.ai.source.retrieval.exception.IngestionException;
import coleman.demo.ai.source.retrieval.repository.IngestionJobRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Orchestrates the ingestion workflow: creates jobs, delegates async processing,
 * and handles cancellation and status queries.
 * The @Async loop lives in IngestionJobProcessor to avoid Spring AOP self-invocation limitations.
 */
@Service
public class IngestionService {

  private final IngestionJobRepository ingestionJobRepository;
  private final IngestionJobProcessor processor;

  IngestionService(IngestionJobRepository ingestionJobRepository,
      IngestionJobProcessor processor) {
    this.ingestionJobRepository = ingestionJobRepository;
    this.processor = processor;
  }

  /**
   * Creates an ingestion job and immediately starts async processing.
   * The job is committed before the async call so the processor thread can read it.
   * Returns the initial job status (PENDING) before processing completes.
   */
  public IngestionStatusResponse startIngestion(List<String> urls) {
    IngestionJob job = IngestionJob.builder()
        .totalUrls(urls.size())
        .build();
    // Save without outer @Transactional so the commit happens before the async thread starts
    IngestionJob saved = ingestionJobRepository.save(job);
    processor.runIngestion(saved.getId(), urls);
    return SourceMapper.toStatusResponse(saved);
  }

  /**
   * Cancels a running or pending job by setting its status to CANCELLED.
   * The async processing loop detects this on its next URL iteration.
   */
  @Transactional
  public IngestionStatusResponse cancelIngestion(Long jobId) {
    IngestionJob job = ingestionJobRepository.findById(jobId)
        .orElseThrow(() -> new IngestionException("Job not found: " + jobId));
    if (job.getStatus() == IngestionStatus.PENDING
        || job.getStatus() == IngestionStatus.RUNNING) {
      job.setStatus(IngestionStatus.CANCELLED);
      ingestionJobRepository.save(job);
    }
    return SourceMapper.toStatusResponse(job);
  }

  /** Returns the current status of an ingestion job. */
  @Transactional(readOnly = true)
  public IngestionStatusResponse getStatus(Long jobId) {
    IngestionJob job = ingestionJobRepository.findById(jobId)
        .orElseThrow(() -> new IngestionException("Job not found: " + jobId));
    return SourceMapper.toStatusResponse(job);
  }
}
