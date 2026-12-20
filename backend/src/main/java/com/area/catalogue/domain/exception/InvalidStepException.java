package com.area.catalogue.domain.exception;

import com.area.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class InvalidStepException extends DomainException {
  public InvalidStepException(String message) {
    super(HttpStatus.BAD_REQUEST, "INVALID_STEP", message);
  }
}
