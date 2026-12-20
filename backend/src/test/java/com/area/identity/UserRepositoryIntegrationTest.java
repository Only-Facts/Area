package com.area.identity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.area.identity.domain.User;
import com.area.support.PostgresIntegrationTest;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class UserRepositoryIntegrationTest extends PostgresIntegrationTest {
  @Test
  void createsAndLoadsUuidUserFromMigratedSchema() {
    var user = users.saveAndFlush(new User("test@example.com", passwords.encode("password123")));
    assertInstanceOf(UUID.class, user.getId());
    assertTrue(users.existsByEmail("test@example.com"));
    assertEquals(user.getId(), users.findByEmail("test@example.com").orElseThrow().getId());
  }
}
