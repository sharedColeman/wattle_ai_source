package coleman.demo.ai.source.retrieval.exception;

/** Thrown when a Source entity cannot be located by the given identifier. */
public class SourceNotFoundException extends RuntimeException {

  public SourceNotFoundException(Long id) {
    super("Source not found: " + id);
  }
}
