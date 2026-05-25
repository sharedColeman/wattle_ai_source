package coleman.demo.ai.source.retrieval.controller;

import coleman.demo.ai.source.retrieval.exception.AiProcessingException;
import coleman.demo.ai.source.retrieval.service.IngestionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(IngestionController.class)
@ActiveProfiles("test")
class GlobalExceptionHandlerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockBean
  private IngestionService ingestionService;

  @Test
  void shouldReturn400WithFieldErrors_whenValidationFails() throws Exception {
    mockMvc.perform(post("/api/source-retrieval/ingestion/start")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"urls\":[]}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.error").value("Bad Request"))
        .andExpect(jsonPath("$.message").exists());
  }

  @Test
  void shouldReturn502_whenAiProcessingFails() throws Exception {
    when(ingestionService.startIngestion(anyList()))
        .thenThrow(new AiProcessingException("AI failed after 2 attempts"));

    mockMvc.perform(post("/api/source-retrieval/ingestion/start")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"urls\":[\"https://example.com\"]}"))
        .andExpect(status().isBadGateway())
        .andExpect(jsonPath("$.status").value(502))
        .andExpect(jsonPath("$.error").value("Bad Gateway"));
  }
}
