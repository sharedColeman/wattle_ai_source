package coleman.demo.ai.source.retrieval.repository;

import coleman.demo.ai.source.retrieval.domain.Source;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SourceRepository extends JpaRepository<Source, Long> {

  // queryPattern is pre-formatted by the caller: "%" = no filter, "%term%" = keyword search.
  // This avoids null-String JDBC type inference issues in PostgreSQL with Hibernate 6.
  @Query("""
      SELECT s FROM Source s
      WHERE (LOWER(COALESCE(s.title, '')) LIKE :queryPattern
          OR LOWER(COALESCE(s.briefSummary, '')) LIKE :queryPattern)
        AND (:classificationId IS NULL OR s.classification.id = :classificationId)
        AND (:isRead IS NULL OR s.isRead = :isRead)
      """)
  Page<Source> search(
      @Param("queryPattern") String queryPattern,
      @Param("classificationId") Long classificationId,
      @Param("isRead") Boolean isRead,
      Pageable pageable);

  // Embedding passed as pgvector text format "[0.1,0.2,...]" — use FloatArrayConverter.toVectorString()
  @Query(value = """
      SELECT * FROM sources
      WHERE id != :excludeId AND embedding IS NOT NULL
      ORDER BY embedding <=> CAST(:embedding AS vector)
      LIMIT :limit
      """, nativeQuery = true)
  List<Source> findSimilarByEmbedding(
      @Param("excludeId") Long excludeId,
      @Param("embedding") String embedding,
      @Param("limit") int limit);

  Page<Source> findByClassificationId(Long classificationId, Pageable pageable);

  Page<Source> findByIsRead(boolean isRead, Pageable pageable);

  List<Source> findByClassificationId(Long classificationId);

  boolean existsByUrl(String url);
}
