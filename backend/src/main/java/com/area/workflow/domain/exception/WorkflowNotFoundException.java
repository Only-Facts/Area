package com.area.workflow.domain.exception;

import com.area.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class WorkflowNotFoundException extends DomainException {
  public WorkflowNotFoundException() {
    super(HttpStatus.NOT_FOUND, "WORKFLOW_NOT_FOUND", "Workflow not found");
  }
}
