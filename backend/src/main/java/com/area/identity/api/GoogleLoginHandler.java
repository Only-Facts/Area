package com.area.identity.api;

import com.area.identity.application.UserService;
import com.area.identity.domain.exception.EmailNotVerifiedException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class GoogleLoginHandler implements AuthenticationSuccessHandler, AuthenticationFailureHandler {
  private final UserService users;
  private final String webUrl;

  GoogleLoginHandler(UserService users, @Value("${area.web-url}") String webUrl) {
    this.users = users;
    this.webUrl = webUrl;
  }

  @Override
  public void onAuthenticationSuccess(
    HttpServletRequest request, HttpServletResponse response,
    Authentication authentication
  ) throws IOException {
    invalidateSession(request);
    if (!(authentication.getPrincipal() instanceof OidcUser user) || user.getEmail() == null) {
      redirect(response, "/login", "error", "google");
      return;
    }
    try {
      boolean verified = Boolean.TRUE.equals(user.getEmailVerified());
      String code = users.loginWithGoogle(user.getSubject(), user.getEmail(), verified);
      redirect(response, "/auth/callback", "code", code);
    } catch (EmailNotVerifiedException exception) {
      redirect(response, "/login", "error", "google_unverified");
    }
  }

  @Override
  public void onAuthenticationFailure(
    HttpServletRequest request, HttpServletResponse response,
    AuthenticationException exception
  ) throws IOException {
    invalidateSession(request);
    redirect(response, "/login", "error", "google");
  }

  private void redirect(HttpServletResponse response, String path, String name, String value) throws IOException {
    response.sendRedirect(UriComponentsBuilder.fromUriString(webUrl).path(path).queryParam(name, value)
      .build().toUriString());
  }

  private static void invalidateSession(HttpServletRequest request) {
    var session = request.getSession(false);
    if (session != null) {
      session.invalidate();
    }
  }
}
