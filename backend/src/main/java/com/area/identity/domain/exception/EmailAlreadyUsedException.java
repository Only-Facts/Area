package com.area.identity.domain.exception;

import com.area.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class EmailAlreadyUsedException extends DomainException {
  public EmailAlreadyUsedException() {
    super(HttpStatus.CONFLICT, "EMAIL_ALREADY_USED", "Email already in use");
  }
}
