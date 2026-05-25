package coleman.demo.ai.source.retrieval.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Generates vector embeddings via the local Ollama embedding model (mxbai-embed-large, 1024 dims).
 * Returns null on persistent failure rather than blocking ingestion — sources without embeddings
 * are saved successfully but won't appear in similarity search results.
 */
@Service
public class EmbeddingService {

  private static final Logger log = LogManager.getLogger(EmbeddingService.class);

  private final EmbeddingModel embeddingModel;
  private final int maxRetries;
  private final long retryDelayMs;

  EmbeddingService(
      EmbeddingModel embeddingModel,
      @Value("${app.ingestion.max-retries:2}") int maxRetries,
      @Value("${app.ingestion.retry-delay-ms:1000}") long retryDelayMs) {
    this.embeddingModel = embeddingModel;
    this.maxRetries = maxRetries;
    this.retryDelayMs = retryDelayMs;
  }

  /** Embeds the given text, retrying up to the configured limit. Returns null on failure. */
  public float[] embed(String text) {
    Exception lastException = null;
    for (int attempt = 1; attempt <= maxRetries; attempt++) {
      try {
        return embeddingModel.embed(text);
      } catch (Exception e) {
        lastException = e;
        log.warn("Embedding attempt {}/{} failed: {}", attempt, maxRetries, e.getMessage());
        if (attempt < maxRetries) {
          try {
            Thread.sleep(retryDelayMs);
          } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
          }
        }
      }
    }
    log.error("Embedding failed after {} attempts, source saved without embedding: {}",
        maxRetries, lastException != null ? lastException.getMessage() : "unknown");
    return null;
  }
}
