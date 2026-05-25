package coleman.demo.ai.source.retrieval.config;

import com.microsoft.playwright.Playwright;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Creates a singleton Playwright instance when {@code app.playwright.enabled=true}.
 * Disabled by default so test contexts and CI don't require browser binaries to be installed.
 * Enable in application-dev.yml when JS-rendered page fallback is needed.
 */
@Configuration
@ConditionalOnProperty(name = "app.playwright.enabled", havingValue = "true")
public class PlaywrightConfig {

  private Playwright playwright;

  @Bean
  public Playwright playwright() {
    playwright = Playwright.create();
    return playwright;
  }

  @PreDestroy
  public void closePlaywright() {
    if (playwright != null) {
      playwright.close();
    }
  }
}
