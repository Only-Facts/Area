package com.area.identity.domain.exception;

import com.area.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class InvalidPasswordException extends DomainException {
  public InvalidPasswordException() {
    super(HttpStatus.BAD_REQUEST, "INVALID_PASSWORD", "Password must not exceed 72 UTF-8 bytes");
  }
}
