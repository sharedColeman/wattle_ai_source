package coleman.demo.ai.source.retrieval.domain;

import coleman.demo.ai.source.retrieval.converter.FloatArrayConverter;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnTransformer;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "sources")
@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class Source {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String url;

  @Column(length = 500)
  private String title;

  @Column(columnDefinition = "TEXT")
  private String briefSummary;

  @Column(columnDefinition = "TEXT")
  private String detailedSummary;

  @Column(columnDefinition = "TEXT")
  private String fullContent;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "classification_id")
  private Classification classification;

  // Explicit column name avoids Hibernate ambiguity with boolean 'is' prefix convention
  @Column(name = "is_read", nullable = false)
  private boolean isRead;

  @Column(columnDefinition = "TEXT")
  private String notes;

  // Converter handles float[]<->String round-trip; ColumnTransformer wraps writes in CAST so
  // PostgreSQL receives the correct type (character varying cannot be auto-cast to vector).
  @Convert(converter = FloatArrayConverter.class)
  @ColumnTransformer(write = "CAST(? AS vector)")
  @Column(columnDefinition = "vector(1024)")
  private float[] embedding;

  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(
      name = "source_tags",
      joinColumns = @JoinColumn(name = "source_id"),
      inverseJoinColumns = @JoinColumn(name = "tag_id")
  )
  @Builder.Default
  private Set<Tag> tags = new HashSet<>();

  @Column(nullable = false, updatable = false)
  private OffsetDateTime dateAdded;

  @Column(nullable = false)
  private OffsetDateTime updatedAt;

  @PrePersist
  void onPrePersist() {
    dateAdded = OffsetDateTime.now();
    updatedAt = OffsetDateTime.now();
  }

  @PreUpdate
  void onPreUpdate() {
    updatedAt = OffsetDateTime.now();
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof Source other)) return false;
    return id != null && id.equals(other.id);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(id);
  }
}
