package coleman.demo.ai.source.retrieval.repository;

import coleman.demo.ai.source.retrieval.domain.Classification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ClassificationRepository extends JpaRepository<Classification, Long> {

  Optional<Classification> findByNameIgnoreCase(String name);

  // Returns [Classification, sourceCount] pairs; used by Overview tab only
  @Query("SELECT c, COUNT(s) FROM Classification c LEFT JOIN Source s ON s.classification = c GROUP BY c ORDER BY c.name ASC")
  List<Object[]> findAllWithSourceCount();
}
