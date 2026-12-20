package com.area.shared.security;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component("googleOidc")
@ConditionalOnExpression("!'${security.google.client-id:}'.isBlank()")
class GoogleHealthIndicator implements HealthIndicator {
  private static final URI DISCOVERY = URI.create("https://accounts.google.com/.well-known/openid-configuration");
  private static final Duration TIMEOUT = Duration.ofSeconds(3);
  private static final Duration CACHE = Duration.ofMinutes(5);
  private final HttpClient http = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
  private volatile Health cached;
  private volatile Instant checkedAt = Instant.EPOCH;

  @Override
  public Health health() {
    if (Instant.now().isAfter(checkedAt.plus(CACHE))) {
      cached = check();
      checkedAt = Instant.now();
    }
    return cached;
  }

  private Health check() {
    try {
      var request = HttpRequest.newBuilder(DISCOVERY).timeout(TIMEOUT).GET().build();
      int status = http.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
      return status == 200 ? Health.up().build() : Health.down().build();
    } catch (IOException exception) {
      return Health.down().build();
    } catch (InterruptedException exception) {
      Thread.currentThread().interrupt();
      return Health.down().build();
    }
  }
}
