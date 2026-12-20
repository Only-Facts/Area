package com.area.identity.domain.exception;

import com.area.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class MailUnavailableException extends DomainException {
  public MailUnavailableException() {
    super(HttpStatus.SERVICE_UNAVAILABLE, "MAIL_UNAVAILABLE", "The confirmation email could not be sent");
  }
}
