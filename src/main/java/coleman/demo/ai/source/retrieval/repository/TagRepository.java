package coleman.demo.ai.source.retrieval.repository;

import coleman.demo.ai.source.retrieval.domain.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TagRepository extends JpaRepository<Tag, Long> {

  Optional<Tag> findByNameIgnoreCase(String name);
}
