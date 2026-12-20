package com.area.connection.domain.exception;

import com.area.shared.exception.DomainException;
import org.springframework.http.HttpStatus;

public class OAuthNotConfiguredException extends DomainException {
  public OAuthNotConfiguredException() {
    super(HttpStatus.SERVICE_UNAVAILABLE, "OAUTH_NOT_CONFIGURED", "GitHub OAuth is not configured on this server");
  }
}
