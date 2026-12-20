package com.area.workflow.domain.exception;

import com.area.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class ConnectionRequiredException extends DomainException {
  public ConnectionRequiredException(String service) {
    super(HttpStatus.BAD_REQUEST, "CONNECTION_REQUIRED", "Connect " + service + " before using it in a workflow");
  }
}
