package coleman.demo.ai.source.retrieval.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidation(
      MethodArgumentNotValidException ex, HttpServletRequest req) {
    String message = ex.getBindingResult().getAllErrors().stream()
        .map(e -> e.getDefaultMessage())
        .collect(Collectors.joining(", "));
    return ResponseEntity.badRequest()
        .body(new ErrorResponse(OffsetDateTime.now(), 400, "Bad Request", message, req.getRequestURI()));
  }

  @ExceptionHandler(SourceNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleSourceNotFound(
      SourceNotFoundException ex, HttpServletRequest req) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(new ErrorResponse(OffsetDateTime.now(), 404, "Not Found", ex.getMessage(), req.getRequestURI()));
  }

  @ExceptionHandler({ContentFetchException.class, IngestionException.class})
  public ResponseEntity<ErrorResponse> handleUnprocessable(
      RuntimeException ex, HttpServletRequest req) {
    return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
        .body(new ErrorResponse(OffsetDateTime.now(), 422, "Unprocessable Entity", ex.getMessage(), req.getRequestURI()));
  }

  @ExceptionHandler(AiProcessingException.class)
  public ResponseEntity<ErrorResponse> handleAiProcessing(
      AiProcessingException ex, HttpServletRequest req) {
    return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
        .body(new ErrorResponse(OffsetDateTime.now(), 502, "Bad Gateway", ex.getMessage(), req.getRequestURI()));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleGeneral(
      Exception ex, HttpServletRequest req) {
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(new ErrorResponse(OffsetDateTime.now(), 500, "Internal Server Error", ex.getMessage(), req.getRequestURI()));
  }
}
