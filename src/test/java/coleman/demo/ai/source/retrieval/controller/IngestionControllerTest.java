package coleman.demo.ai.source.retrieval.controller;

import coleman.demo.ai.source.retrieval.dto.response.IngestionStatusResponse;
import coleman.demo.ai.source.retrieval.service.IngestionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(IngestionController.class)
@ActiveProfiles("test")
class IngestionControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockBean
  private IngestionService ingestionService;

  @Test
  void shouldReturn202_whenIngestionStarted() throws Exception {
    IngestionStatusResponse response =
        new IngestionStatusResponse(1L, "PENDING", 1, 0, 0, null, 0);
    when(ingestionService.startIngestion(anyList())).thenReturn(response);

    mockMvc.perform(post("/api/source-retrieval/ingestion/start")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"urls\":[\"https://example.com\"]}"))
        .andExpect(status().isAccepted())
        .andExpect(jsonPath("$.jobId").value(1))
        .andExpect(jsonPath("$.status").value("PENDING"));
  }

  @Test
  void shouldReturn400_whenUrlListIsEmpty() throws Exception {
    mockMvc.perform(post("/api/source-retrieval/ingestion/start")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"urls\":[]}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void shouldReturn400_whenUrlIsInvalid() throws Exception {
    mockMvc.perform(post("/api/source-retrieval/ingestion/start")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"urls\":[\"not-a-valid-url\"]}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void shouldReturn200_whenCancelRequested() throws Exception {
    IngestionStatusResponse response =
        new IngestionStatusResponse(1L, "CANCELLED", 1, 0, 0, null, 0);
    when(ingestionService.cancelIngestion(1L)).thenReturn(response);

    mockMvc.perform(post("/api/source-retrieval/ingestion/1/cancel"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("CANCELLED"));
  }
}
