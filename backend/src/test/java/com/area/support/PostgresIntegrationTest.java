package com.area.support;

import com.area.identity.domain.User;
import com.area.identity.persistence.UserRepository;
import com.area.shared.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(properties = {
  "spring.config.import=",
  "security.jwt.secret=test-signing-secret-longer-than-32-bytes",
  "security.jwt.issuer=area-test",
  "security.jwt.expiration=1h",
  "security.secret-key=test-connection-key-longer-than-32-bytes",
  "security.cors.allowed-origins=https://web.example",
  "area.poll-interval=1h"
})
@AutoConfigureMockMvc
@Import(FakeProviders.class)
public abstract class PostgresIntegrationTest {
  private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

  static {
    POSTGRES.start();
  }

  @DynamicPropertySource
  static void database(DynamicPropertyRegistry properties) {
    properties.add("spring.datasource.url", POSTGRES::getJdbcUrl);
    properties.add("spring.datasource.username", POSTGRES::getUsername);
    properties.add("spring.datasource.password", POSTGRES::getPassword);
  }

  @Autowired
  protected MockMvc mvc;
  @Autowired
  protected ObjectMapper json;
  @Autowired
  protected UserRepository users;
  @Autowired
  protected JwtService jwtService;
  @Autowired
  protected PasswordEncoder passwords;
  @Autowired
  protected RecordingMailSender mail;
  protected User owner;
  protected String token;

  @BeforeEach
  void setUpOwner() {
    users.deleteAllInBatch();
    mail.sent.clear();
    owner = createUser("owner@example.com");
    token = bearer(owner);
  }

  protected User createUser(String email) {
    var user = new User(email, passwords.encode("password123"));
    user.verifyEmail();
    return users.saveAndFlush(user);
  }

  protected String bearer(User user) {
    return "Bearer " + jwtService.generateAccessToken(user.getId());
  }
}
