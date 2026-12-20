package com.area.connection.domain.exception;

import com.area.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class ConnectionNotFoundException extends DomainException {
  public ConnectionNotFoundException() {
    super(HttpStatus.NOT_FOUND, "CONNECTION_NOT_FOUND", "Connection not found");
  }
}
