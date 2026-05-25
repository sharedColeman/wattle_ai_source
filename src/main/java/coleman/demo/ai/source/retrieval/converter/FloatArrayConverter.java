package coleman.demo.ai.source.retrieval.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Converts float[] to/from the pgvector text format "[0.1,0.2,...]".
 * Avoids JDBC type-registration issues with HikariCP connection pools — the driver
 * receives a plain String and PostgreSQL implicitly casts it to the vector column type.
 */
@Converter
public class FloatArrayConverter implements AttributeConverter<float[], String> {

  @Override
  public String convertToDatabaseColumn(float[] attribute) {
    if (attribute == null) return null;
    StringBuilder sb = new StringBuilder("[");
    for (int i = 0; i < attribute.length; i++) {
      if (i > 0) sb.append(",");
      sb.append(attribute[i]);
    }
    return sb.append("]").toString();
  }

  @Override
  public float[] convertToEntityAttribute(String dbData) {
    if (dbData == null || dbData.isBlank()) return null;
    String trimmed = dbData.trim();
    if (trimmed.startsWith("[")) trimmed = trimmed.substring(1);
    if (trimmed.endsWith("]")) trimmed = trimmed.substring(0, trimmed.length() - 1);
    String[] parts = trimmed.split(",");
    float[] result = new float[parts.length];
    for (int i = 0; i < parts.length; i++) {
      result[i] = Float.parseFloat(parts[i].trim());
    }
    return result;
  }

  /** Converts float[] to pgvector text format for use in native query parameters. */
  public static String toVectorString(float[] embedding) {
    if (embedding == null) return null;
    StringBuilder sb = new StringBuilder("[");
    for (int i = 0; i < embedding.length; i++) {
      if (i > 0) sb.append(",");
      sb.append(embedding[i]);
    }
    return sb.append("]").toString();
  }
}
