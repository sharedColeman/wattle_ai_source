package coleman.demo.ai.source.retrieval.repository;

import coleman.demo.ai.source.retrieval.domain.IngestionJob;
import coleman.demo.ai.source.retrieval.domain.IngestionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IngestionJobRepository extends JpaRepository<IngestionJob, Long> {

  Optional<IngestionJob> findFirstByStatusInOrderByCreatedAtDesc(List<IngestionStatus> statuses);
}
