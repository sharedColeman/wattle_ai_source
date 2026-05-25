package coleman.demo.ai.source.retrieval.service;

/** Result of URL content extraction: the page title and truncated body text. */
public record ExtractedContent(String title, String text) {}
