package com.area.workflow.domain.exception;

import com.area.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class InvalidWorkflowException extends DomainException {
  public InvalidWorkflowException(String message) {
    super(HttpStatus.BAD_REQUEST, "INVALID_WORKFLOW", message);
  }
}
