package coleman.demo.ai.source.retrieval.service;

import coleman.demo.ai.source.retrieval.exception.AiProcessingException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Generates AI-powered summaries, tag suggestions, and classification suggestions
 * using a local Ollama model via Spring AI.
 * All calls use a bounded retry loop to handle transient model failures without
 * introducing the Spring Retry dependency for a single use case.
 */
@Service
public class AiSummaryService {

  private static final Logger log = LogManager.getLogger(AiSummaryService.class);

  private static final String BRIEF_PROMPT = """
      Summarise the following web page in exactly 2 sentences. Be concise.
      URL: %s
      Content: %s
      """;

  private static final String DETAILED_PROMPT = """
      Write a detailed summary (approximately one paragraph, 150–200 words) of the following web page.
      URL: %s
      Content: %s
      """;

  private static final String TAGS_PROMPT = """
      Suggest up to 5 relevant topic tags for the following web page content.
      Return only the tag names, one per line, no explanations or numbering.
      Content: %s
      """;

  private static final String CLASSIFICATION_PROMPT = """
      Classify the following web page into one category (e.g. Technology, Science, Finance, Health, General).
      Return only the category name, nothing else.
      Content: %s
      """;

  private final ChatClient chatClient;
  private final int maxRetries;
  private final long retryDelayMs;

  AiSummaryService(
      ChatClient.Builder chatClientBuilder,
      @Value("${app.ingestion.max-retries:2}") int maxRetries,
      @Value("${app.ingestion.retry-delay-ms:1000}") long retryDelayMs) {
    this.chatClient = chatClientBuilder.build();
    this.maxRetries = maxRetries;
    this.retryDelayMs = retryDelayMs;
  }

  /** Generates a 2-sentence summary of the content. */
  public String generateBriefSummary(String content, String url) {
    return callWithRetry(() ->
        chatClient.prompt(String.format(BRIEF_PROMPT, url, content)).call().content());
  }

  /** Generates a paragraph-length detailed summary of the content. */
  public String generateDetailedSummary(String content, String url) {
    return callWithRetry(() ->
        chatClient.prompt(String.format(DETAILED_PROMPT, url, content)).call().content());
  }

  /** Suggests up to 5 topic tags as a list of names. */
  public List<String> suggestTags(String content) {
    String response = callWithRetry(() ->
        chatClient.prompt(String.format(TAGS_PROMPT, content)).call().content());
    return Arrays.stream(response.split("\\n"))
        .map(String::trim)
        .filter(s -> !s.isBlank())
        .limit(5)
        .collect(Collectors.toList());
  }

  /** Returns a single classification category name. */
  public String suggestClassification(String content) {
    return callWithRetry(() ->
        chatClient.prompt(String.format(CLASSIFICATION_PROMPT, content)).call().content())
        .trim();
  }

  private String callWithRetry(Supplier<String> aiCall) {
    Exception lastException = null;
    for (int attempt = 1; attempt <= maxRetries; attempt++) {
      try {
        return aiCall.get();
      } catch (Exception e) {
        lastException = e;
        log.warn("AI call attempt {}/{} failed: {}", attempt, maxRetries, e.getMessage());
        if (attempt < maxRetries) {
          sleep(retryDelayMs);
        }
      }
    }
    throw new AiProcessingException(
        "AI call failed after " + maxRetries + " attempts", lastException);
  }

  private void sleep(long ms) {
    try {
      Thread.sleep(ms);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }
}
