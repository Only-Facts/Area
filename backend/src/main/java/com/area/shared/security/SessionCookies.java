package com.area.shared.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Duration;
import java.util.Arrays;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
public class SessionCookies {
  public static final String NAME = "area_session";
  private final boolean secure;
  private final Duration lifetime;

  public SessionCookies(@Value("${security.cookie-secure}") boolean secure, JwtProperties properties) {
    this.secure = secure;
    this.lifetime = properties.expiration();
  }

  public static boolean hasSession(HttpServletRequest request) {
    return sessionToken(request) != null;
  }

  public void write(HttpServletResponse response, String token) {
    response.addHeader(HttpHeaders.SET_COOKIE, cookie(token, lifetime).toString());
  }

  public void clear(HttpServletResponse response) {
    response.addHeader(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO).toString());
  }

  public boolean isSecure() {
    return secure;
  }

  private ResponseCookie cookie(String value, Duration maxAge) {
    return ResponseCookie.from(NAME, value).httpOnly(true).secure(secure).sameSite("Lax").path("/")
      .maxAge(maxAge).build();
  }

  public static String sessionToken(HttpServletRequest request) {
    if (request.getCookies() == null) {
      return null;
    }
    return Arrays.stream(request.getCookies())
      .filter(cookie -> cookie.getName().equals(NAME) && !cookie.getValue().isBlank())
      .map(Cookie::getValue)
      .findFirst().orElse(null);
  }
}
