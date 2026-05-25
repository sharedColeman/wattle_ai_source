package coleman.demo.ai.source.retrieval.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * Configures the RestClient used by ContentFetchService to retrieve web page content.
 * A browser-like User-Agent is set to avoid bot-blocking by common websites.
 */
@Configuration
public class WebClientConfig {

  @Bean(name = "contentFetchClient")
  public RestClient contentFetchClient() {
    return RestClient.builder()
        .defaultHeader("User-Agent",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
                + "AppleWebKit/537.36 (KHTML, like Gecko) "
                + "Chrome/124.0.0.0 Safari/537.36")
        .defaultHeader("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
        .defaultHeader("Accept-Language", "en-US,en;q=0.5")
        .build();
  }
}
