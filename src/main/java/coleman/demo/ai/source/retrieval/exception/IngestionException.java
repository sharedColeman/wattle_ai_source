package coleman.demo.ai.source.retrieval.exception;

/** Thrown when an ingestion job cannot be started, found, or managed. */
public class IngestionException extends RuntimeException {

  public IngestionException(String message) {
    super(message);
  }

  public IngestionException(String message, Throwable cause) {
    super(message, cause);
  }
}
