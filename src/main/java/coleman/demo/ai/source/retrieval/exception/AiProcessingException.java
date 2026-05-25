package coleman.demo.ai.source.retrieval.exception;

/** Thrown when an AI model call fails after all configured retries are exhausted. */
public class AiProcessingException extends RuntimeException {

  public AiProcessingException(String message) {
    super(message);
  }

  public AiProcessingException(String message, Throwable cause) {
    super(message, cause);
  }
}
