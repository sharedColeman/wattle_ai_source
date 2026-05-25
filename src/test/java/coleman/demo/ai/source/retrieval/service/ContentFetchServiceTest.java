package coleman.demo.ai.source.retrieval.service;

import coleman.demo.ai.source.retrieval.exception.ContentFetchException;
import com.microsoft.playwright.Playwright;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContentFetchServiceTest {

  private static final int MAX_CHARS = 500;
  private static final int MIN_CHARS = 50;

  @Mock
  RestClient restClient;

  @Mock
  Playwright playwright;

  private ContentFetchService newService() {
    return new ContentFetchService(restClient, playwright, MAX_CHARS, MIN_CHARS);
  }

  private ResponseEntity<String> htmlResponse(String body) {
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.TEXT_HTML);
    return new ResponseEntity<>(body, headers, HttpStatus.OK);
  }

  @Test
  void shouldThrowException_whenResponseIsNotHtml() {
    ContentFetchService svc = spy(newService());
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    doReturn(new ResponseEntity<>("{}", headers, HttpStatus.OK))
        .when(svc).executeRequest(anyString());

    assertThatThrownBy(() -> svc.fetch("https://example.com"))
        .isInstanceOf(ContentFetchException.class)
        .hasMessageContaining("Non-HTML");
  }

  @Test
  void shouldTruncateContent_whenExceedsMaxChars() {
    ContentFetchService svc = spy(newService());
    String longText = "W".repeat(MAX_CHARS + 100);
    String html = "<html><head><title>T</title></head><body>" + longText + "</body></html>";
    doReturn(htmlResponse(html)).when(svc).executeRequest(anyString());

    ExtractedContent result = svc.fetch("https://example.com");

    assertThat(result.text()).hasSize(MAX_CHARS);
  }

  @Test
  void shouldUseFallbackPlaywright_whenJsoupExtractsTooLittleText() {
    ContentFetchService svc = spy(newService());
    // Body too short to meet MIN_CHARS threshold
    String html = "<html><head><title>T</title></head><body>Short</body></html>";
    doReturn(htmlResponse(html)).when(svc).executeRequest(anyString());
    ExtractedContent pwResult = new ExtractedContent("PW Title", "X".repeat(60));
    doReturn(pwResult).when(svc).extractWithPlaywright(anyString());

    ExtractedContent result = svc.fetch("https://example.com");

    assertThat(result.title()).isEqualTo("PW Title");
    verify(svc).extractWithPlaywright(anyString());
  }
}
