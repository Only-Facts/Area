package com.area.shared;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.area.shared.security.JwtConfig;
import com.area.shared.security.JwtProperties;
import java.time.Duration;
import org.junit.jupiter.api.Test;

class JwtConfigTest {
  private final JwtConfig config = new JwtConfig();

  @Test
  void missingSecretFailsFast() {
    assertThrows(IllegalStateException.class,
      () -> config.jwtSecretKey(new JwtProperties(null, "area", Duration.ofHours(1))));
  }

  @Test
  void shortSecretFailsFast() {
    assertThrows(IllegalStateException.class,
      () -> config.jwtSecretKey(new JwtProperties("short", "area", Duration.ofHours(1))));
  }

  @Test
  void invalidIssuerAndExpirationFailFast() {
    var key = "a-strong-test-key-of-at-least-32-bytes";
    var blankIssuer = new JwtProperties(key, "", Duration.ofHours(1));
    assertThrows(IllegalStateException.class, () -> config.jwtSecretKey(blankIssuer));
    assertThrows(IllegalStateException.class, () -> config.jwtSecretKey(new JwtProperties(key, "area", Duration.ZERO)));
  }

  @Test
  void validSecretCreatesHs256Key() {
    var key = config.jwtSecretKey(new JwtProperties("12345678901234567890123456789012", "area", Duration.ofHours(1)));
    assertEquals(32, key.getEncoded().length);
    assertEquals("HmacSHA256", key.getAlgorithm());
  }
}
