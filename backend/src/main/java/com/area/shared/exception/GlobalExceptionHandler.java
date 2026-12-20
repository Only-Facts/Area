package com.area.shared.exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(DomainException.class)
  public ResponseEntity<ApiError> domain(DomainException exception) {
    return ResponseEntity.status(exception.status()).body(ApiError.of(exception.code(), exception.getMessage()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ApiError invalidBody(MethodArgumentNotValidException exception) {
    var fields = exception.getBindingResult().getFieldErrors();
    String message = fields.isEmpty()
      ? "Invalid request"
      : fields.getFirst().getField() + ": " + fields.getFirst().getDefaultMessage();
    return ApiError.of("VALIDATION_FAILED", message);
  }

  @ExceptionHandler({HttpMessageNotReadableException.class,
    MethodArgumentTypeMismatchException.class,
    MissingServletRequestParameterException.class,
    ConstraintViolationException.class,
    HandlerMethodValidationException.class})
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ApiError malformedRequest(Exception ignored) {
    return ApiError.of("INVALID_REQUEST", "Invalid request");
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  @ResponseStatus(HttpStatus.CONFLICT)
  public ApiError dataConflict(DataIntegrityViolationException ignored) {
    return ApiError.of("DATA_CONFLICT", "Request conflicts with existing data");
  }

  @ExceptionHandler(AuthenticationException.class)
  @ResponseStatus(HttpStatus.UNAUTHORIZED)
  public ApiError unauthenticated(AuthenticationException ignored) {
    return ApiError.of("UNAUTHORIZED", "Authentication required");
  }

  @ExceptionHandler(AccessDeniedException.class)
  @ResponseStatus(HttpStatus.FORBIDDEN)
  public ApiError forbidden(AccessDeniedException ignored) {
    return ApiError.of("FORBIDDEN", "Access denied");
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiError> unexpected(Exception exception) {
    if (exception instanceof ErrorResponse frameworkError) {
      return ResponseEntity.status(frameworkError.getStatusCode())
        .headers(frameworkError.getHeaders())
        .body(ApiError.of("REQUEST_FAILED", "Request could not be processed"));
    }
    return ResponseEntity.internalServerError()
      .body(ApiError.of("INTERNAL_ERROR", "An unexpected error occurred"));
  }
}
