package coleman.demo.ai.source.retrieval.controller;

import coleman.demo.ai.source.retrieval.dto.response.PagedResponse;
import coleman.demo.ai.source.retrieval.dto.response.SourceResponse;
import coleman.demo.ai.source.retrieval.exception.SourceNotFoundException;
import coleman.demo.ai.source.retrieval.service.SourceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SourceController.class)
@ActiveProfiles("test")
class SourceControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockBean
  private SourceService sourceService;

  @Test
  void shouldReturnPagedSources_whenSearchCalled() throws Exception {
    PagedResponse<SourceResponse> response = new PagedResponse<>(List.of(), 0, 20, 0L, 0);
    when(sourceService.search(any(), any(), any(), any())).thenReturn(response);

    mockMvc.perform(get("/api/source-retrieval/sources"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalElements").value(0))
        .andExpect(jsonPath("$.content").isArray());
  }

  @Test
  void shouldReturn404_whenSourceNotFound() throws Exception {
    when(sourceService.getById(999L)).thenThrow(new SourceNotFoundException(999L));

    mockMvc.perform(get("/api/source-retrieval/sources/999"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404));
  }

  @Test
  void shouldReturn204_whenSourceDeleted() throws Exception {
    doNothing().when(sourceService).delete(1L);

    mockMvc.perform(delete("/api/source-retrieval/sources/1"))
        .andExpect(status().isNoContent());
  }

  @Test
  void shouldReturnUpdatedSource_whenUpdateCalled() throws Exception {
    SourceResponse updated = new SourceResponse(
        1L, "https://example.com", "Title", "Brief", "Detailed",
        "my notes", false, null, null, Set.of(), OffsetDateTime.now(), OffsetDateTime.now());
    when(sourceService.update(eq(1L), any())).thenReturn(updated);

    mockMvc.perform(put("/api/source-retrieval/sources/1")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"notes\":\"my notes\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.notes").value("my notes"));
  }
}
