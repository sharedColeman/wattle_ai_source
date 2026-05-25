package coleman.demo.ai.source.retrieval.service;

import coleman.demo.ai.source.retrieval.exception.ContentFetchException;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.LoadState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * Fetches and extracts readable text from URLs.
 * Jsoup handles static HTML; Playwright provides a fallback for JS-rendered pages
 * when extracted text falls below the configured minimum threshold.
 */
@Service
public class ContentFetchService {

  private static final Logger log = LogManager.getLogger(ContentFetchService.class);

  private final RestClient restClient;
  private final Playwright playwright;
  private final int contentMaxChars;
  private final int minContentChars;

  ContentFetchService(
      RestClient contentFetchClient,
      @Autowired(required = false) Playwright playwright,
      @Value("${app.ingestion.content-max-chars:8000}") int contentMaxChars,
      @Value("${app.ingestion.min-content-chars:200}") int minContentChars) {
    this.restClient = contentFetchClient;
    this.playwright = playwright;
    this.contentMaxChars = contentMaxChars;
    this.minContentChars = minContentChars;
  }

  /**
   * Fetches a URL and returns its title and body text, truncated to the configured max length.
   * Throws {@link ContentFetchException} on HTTP errors, non-HTML responses, or empty bodies.
   */
  public ExtractedContent fetch(String url) {
    ResponseEntity<String> response = executeRequest(url);

    if (!response.getStatusCode().is2xxSuccessful()) {
      throw new ContentFetchException(
          "HTTP " + response.getStatusCode().value() + " fetching: " + url);
    }

    MediaType contentType = response.getHeaders().getContentType();
    if (contentType == null || !contentType.includes(MediaType.TEXT_HTML)) {
      throw new ContentFetchException(
          "Non-HTML content type '" + contentType + "' for: " + url);
    }

    String body = response.getBody();
    if (body == null || body.isBlank()) {
      throw new ContentFetchException("Empty response body for: " + url);
    }

    Document doc = Jsoup.parse(body, url);
    String title = doc.title();
    String text = doc.body() != null ? doc.body().text() : "";

    if (text.length() < minContentChars) {
      log.debug("Jsoup extracted only {} chars for {}, attempting Playwright fallback",
          text.length(), url);
      return extractWithPlaywright(url);
    }

    return new ExtractedContent(
        title.isBlank() ? url : title,
        text.length() > contentMaxChars ? text.substring(0, contentMaxChars) : text);
  }

  /** Performs the HTTP GET; package-private to allow spy-based testing. */
  ResponseEntity<String> executeRequest(String url) {
    try {
      return restClient.get().uri(url).retrieve().toEntity(String.class);
    } catch (Exception e) {
      throw new ContentFetchException("Failed to fetch URL: " + url, e);
    }
  }

  /**
   * Playwright fallback for JS-rendered pages.
   * Package-private to allow spy-based testing without launching a real browser.
   * Requires {@code app.playwright.enabled=true}; throws if Playwright is not configured.
   */
  ExtractedContent extractWithPlaywright(String url) {
    if (playwright == null) {
      throw new ContentFetchException(
          "Playwright not enabled — set app.playwright.enabled=true for JS page support. URL: " + url);
    }
    try (Browser browser = playwright.chromium().launch(
             new BrowserType.LaunchOptions().setHeadless(true));
         BrowserContext context = browser.newContext();
         Page page = context.newPage()) {
      page.navigate(url);
      page.waitForLoadState(LoadState.NETWORKIDLE);
      String title = page.title();
      String text = page.innerText("body");
      return new ExtractedContent(
          title.isBlank() ? url : title,
          text.length() > contentMaxChars ? text.substring(0, contentMaxChars) : text);
    } catch (ContentFetchException e) {
      throw e;
    } catch (Exception e) {
      log.warn("Playwright fallback failed for {}: {}", url, e.getMessage());
      throw new ContentFetchException("JS rendering failed for: " + url, e);
    }
  }
}
