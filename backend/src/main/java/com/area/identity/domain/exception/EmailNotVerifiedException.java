package com.area.identity.domain.exception;

import com.area.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class EmailNotVerifiedException extends DomainException {
  public EmailNotVerifiedException() {
    super(HttpStatus.FORBIDDEN, "EMAIL_NOT_VERIFIED", "Confirm your email address before signing in");
  }
}
