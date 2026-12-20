package com.area.connection.domain.exception;

import com.area.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class UnsupportedConnectionException extends DomainException {
  public UnsupportedConnectionException(String service) {
    super(HttpStatus.BAD_REQUEST, "CONNECTION_NOT_SUPPORTED", service + " does not accept connections");
  }
}
