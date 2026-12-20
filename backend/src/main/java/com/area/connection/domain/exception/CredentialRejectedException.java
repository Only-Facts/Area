package com.area.connection.domain.exception;

import com.area.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class CredentialRejectedException extends DomainException {
  public CredentialRejectedException(String message) {
    super(HttpStatus.BAD_REQUEST, "CREDENTIAL_REJECTED", message);
  }
}
