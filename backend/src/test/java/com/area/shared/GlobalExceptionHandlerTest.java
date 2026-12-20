package com.area.shared;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.area.shared.exception.GlobalExceptionHandler;
import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

class GlobalExceptionHandlerTest {
  void endpoint(String email) {
  }

  @Test
  void invalidBodyMentionsTheField() throws Exception {
    Method method = getClass().getDeclaredMethod("endpoint", String.class);
    var binding = new BeanPropertyBindingResult(new Object(), "request");
    binding.addError(new FieldError("request", "email", "invalid email"));
    var result = new GlobalExceptionHandler().invalidBody(
      new MethodArgumentNotValidException(new MethodParameter(method, 0), binding));
    assertEquals("VALIDATION_FAILED", result.code());
    assertTrue(result.message().contains("email"));
  }

  @Test
  void unexpectedExceptionCannotLeakSecrets() {
    var failure = new IllegalStateException("connection failed password=secret");
    var result = new GlobalExceptionHandler().unexpected(failure);
    assertEquals(500, result.getStatusCode().value());
    assertEquals("INTERNAL_ERROR", result.getBody().code());
    assertFalse(result.getBody().message().contains("secret"));
  }

  @Test
  void databaseConstraintExceptionIsSanitized() {
    var conflict = new DataIntegrityViolationException("INSERT password_hash=secret");
    var result = new GlobalExceptionHandler().dataConflict(conflict);
    assertEquals("DATA_CONFLICT", result.code());
    assertFalse(result.message().contains("secret"));
  }
}
