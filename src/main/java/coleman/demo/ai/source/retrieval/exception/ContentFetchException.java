package coleman.demo.ai.source.retrieval.exception;

/** Thrown when a URL cannot be fetched or does not return usable HTML content. */
public class ContentFetchException extends RuntimeException {

  public ContentFetchException(String message) {
    super(message);
  }

  public ContentFetchException(String message, Throwable cause) {
    super(message, cause);
  }
}
