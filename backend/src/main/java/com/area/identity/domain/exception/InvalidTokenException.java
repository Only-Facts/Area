package com.area.identity.domain.exception;

import com.area.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class InvalidTokenException extends DomainException {
  public InvalidTokenException() {
    super(HttpStatus.BAD_REQUEST, "INVALID_TOKEN", "This link is invalid or has expired");
  }
}
