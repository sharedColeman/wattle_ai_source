package coleman.demo.ai.source.retrieval.controller;

import coleman.demo.ai.source.retrieval.dto.response.ClassificationResponse;
import coleman.demo.ai.source.retrieval.service.ClassificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ClassificationController.class)
@ActiveProfiles("test")
class ClassificationControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockBean
  private ClassificationService classificationService;

  @Test
  void shouldReturnAllClassifications() throws Exception {
    when(classificationService.getAllClassifications())
        .thenReturn(List.of(new ClassificationResponse(1L, "Tech", "Technology topics")));

    mockMvc.perform(get("/api/source-retrieval/classifications"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(1))
        .andExpect(jsonPath("$[0].name").value("Tech"));
  }

  @Test
  void shouldReturn201_whenClassificationCreated() throws Exception {
    when(classificationService.createClassification("Tech", "Technology topics"))
        .thenReturn(new ClassificationResponse(1L, "Tech", "Technology topics"));

    mockMvc.perform(post("/api/source-retrieval/classifications")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"Tech\",\"description\":\"Technology topics\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("Tech"));
  }

  @Test
  void shouldReturn204_whenClassificationDeleted() throws Exception {
    doNothing().when(classificationService).deleteClassification(1L);

    mockMvc.perform(delete("/api/source-retrieval/classifications/1"))
        .andExpect(status().isNoContent());
  }
}
