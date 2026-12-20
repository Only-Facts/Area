package com.area.shared;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.area.shared.security.SecretCipher;
import org.junit.jupiter.api.Test;

class SecretCipherTest {
  private final SecretCipher cipher = new SecretCipher("a-strong-test-key-of-at-least-32-bytes");

  @Test
  void encryptsWithRandomIvAndDecrypts() {
    var first = cipher.encrypt("ghp_secret");
    var second = cipher.encrypt("ghp_secret");
    assertNotEquals(first, second);
    assertFalse(first.contains("ghp_secret"));
    assertEquals("ghp_secret", cipher.decrypt(first));
  }

  @Test
  void rejectsShortKeysAndTamperedPayloads() {
    assertThrows(IllegalStateException.class, () -> new SecretCipher("short"));
    var other = new SecretCipher("another-strong-key-of-at-least-32-bytes");
    assertThrows(IllegalStateException.class, () -> other.decrypt(cipher.encrypt("value")));
  }
}
