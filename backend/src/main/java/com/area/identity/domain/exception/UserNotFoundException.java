package com.area.identity.domain.exception;

import com.area.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class UserNotFoundException extends DomainException {
  public UserNotFoundException() {
    super(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found");
  }
}
