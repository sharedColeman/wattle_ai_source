package coleman.demo.ai.source.retrieval.controller;

import coleman.demo.ai.source.retrieval.dto.response.TagResponse;
import coleman.demo.ai.source.retrieval.service.TagService;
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

@WebMvcTest(TagController.class)
@ActiveProfiles("test")
class TagControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockBean
  private TagService tagService;

  @Test
  void shouldReturnAllTags() throws Exception {
    when(tagService.getAllTags()).thenReturn(List.of(new TagResponse(1L, "java")));

    mockMvc.perform(get("/api/source-retrieval/tags"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(1))
        .andExpect(jsonPath("$[0].name").value("java"));
  }

  @Test
  void shouldReturn201_whenTagCreated() throws Exception {
    when(tagService.findOrCreate("java")).thenReturn(new TagResponse(1L, "java"));

    mockMvc.perform(post("/api/source-retrieval/tags")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"java\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("java"));
  }

  @Test
  void shouldReturn204_whenTagDeleted() throws Exception {
    doNothing().when(tagService).deleteTag(1L);

    mockMvc.perform(delete("/api/source-retrieval/tags/1"))
        .andExpect(status().isNoContent());
  }
}
