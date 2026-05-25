package coleman.demo.ai.source.retrieval.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "ingestion_jobs")
@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class IngestionJob {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private IngestionStatus status;

  @Column(nullable = false)
  private int totalUrls;

  @Column(nullable = false)
  private int processed;

  @Column(nullable = false)
  private int failedCount;

  @Column(columnDefinition = "TEXT")
  private String errorMessage;

  private OffsetDateTime startedAt;

  private OffsetDateTime completedAt;

  @Column(nullable = false, updatable = false)
  private OffsetDateTime createdAt;

  @PrePersist
  void onPrePersist() {
    createdAt = OffsetDateTime.now();
    if (status == null) {
      status = IngestionStatus.PENDING;
    }
  }

  /** Increments the processed URL count (safe for single-threaded ingestionExecutor). */
  public void incrementProcessed() {
    this.processed++;
  }

  /** Records the last error message and increments the failed URL count. */
  public void incrementFailed(String message) {
    this.failedCount++;
    this.errorMessage = message;
  }
}
