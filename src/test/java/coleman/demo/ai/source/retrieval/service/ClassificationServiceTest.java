package coleman.demo.ai.source.retrieval.service;

import coleman.demo.ai.source.retrieval.domain.Classification;
import coleman.demo.ai.source.retrieval.domain.Source;
import coleman.demo.ai.source.retrieval.dto.response.ClassificationResponse;
import coleman.demo.ai.source.retrieval.dto.response.OverviewCategoryResponse;
import coleman.demo.ai.source.retrieval.repository.ClassificationRepository;
import coleman.demo.ai.source.retrieval.repository.SourceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClassificationServiceTest {

  @Mock
  ClassificationRepository classificationRepository;

  @Mock
  SourceRepository sourceRepository;

  ClassificationService service;

  @BeforeEach
  void setUp() {
    service = new ClassificationService(classificationRepository, sourceRepository);
  }

  @Test
  void shouldReturnAllClassifications_whenGetAllCalled() {
    Classification c = Classification.builder().name("Tech").description("Technology").build();
    when(classificationRepository.findAll()).thenReturn(List.of(c));

    List<ClassificationResponse> result = service.getAllClassifications();

    assertThat(result).hasSize(1);
    assertThat(result.get(0).name()).isEqualTo("Tech");
  }

  @Test
  void shouldBuildOverviewResponse_whenGetOverviewCalled() {
    // Classification has no DB id, so findByClassificationId receives null
    Classification c = Classification.builder().name("Tech").build();
    when(classificationRepository.findAll()).thenReturn(List.of(c));
    Source source = Source.builder().url("https://example.com").build();
    when(sourceRepository.findByClassificationId(isNull())).thenReturn(List.of(source));

    List<OverviewCategoryResponse> result = service.getOverview();

    assertThat(result).hasSize(1);
    assertThat(result.get(0).sourceCount()).isEqualTo(1);
    assertThat(result.get(0).sources()).hasSize(1);
  }

  @Test
  void shouldCreateClassification_whenNotExists() {
    when(classificationRepository.findByNameIgnoreCase("Finance")).thenReturn(Optional.empty());
    when(classificationRepository.save(any(Classification.class)))
        .thenAnswer(inv -> inv.getArgument(0));

    ClassificationResponse result = service.findOrCreate("Finance");

    assertThat(result.name()).isEqualTo("Finance");
    verify(classificationRepository).save(any(Classification.class));
  }
}
