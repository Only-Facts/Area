package com.area.shared.exception;

import org.springframework.http.HttpStatus;

public abstract class DomainException extends RuntimeException {
  private final HttpStatus status;
  private final String code;

  protected DomainException(HttpStatus status, String code, String message) {
    super(message);
    this.status = status;
    this.code = code;
  }

  public HttpStatus status() {
    return status;
  }

  public String code() {
    return code;
  }
}
