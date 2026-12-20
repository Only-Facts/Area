package com.area.integration.domain.exception;

public class IntegrationException extends RuntimeException {
  private final boolean outcomeUnknown;

  public IntegrationException(String message) {
    this(message, null, false);
  }

  public IntegrationException(String message, Throwable cause) {
    this(message, cause, false);
  }

  public IntegrationException(String message, Throwable cause, boolean outcomeUnknown) {
    super(message, cause);
    this.outcomeUnknown = outcomeUnknown;
  }

  public boolean isOutcomeUnknown() {
    return outcomeUnknown;
  }
}
