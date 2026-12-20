package com.area.shared;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.area.identity.application.OneTimeTokenService;
import com.area.identity.application.UserService;
import com.area.identity.domain.TokenPurpose;
import com.area.identity.domain.User;
import com.area.identity.domain.exception.EmailNotVerifiedException;
import com.area.shared.security.SessionCookies;
import com.area.support.PostgresIntegrationTest;
import jakarta.servlet.http.Cookie;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

class SecurityIntegrationTest extends PostgresIntegrationTest {
  @Autowired
  JwtEncoder encoder;
  @Autowired
  OneTimeTokenService tokens;
  @Autowired
  UserService userService;

  @Test
  void registrationRequiresEmailConfirmationBeforeLogin() throws Exception {
    var body = "{\"email\":\"New@Example.com\",\"password\":\"password123\"}";
    mvc.perform(post("/api/v1/auth/register").contentType("application/json").content(body))
      .andExpect(status().isCreated())
      .andExpect(jsonPath("$.email").value("new@example.com"))
      .andExpect(jsonPath("$.emailVerified").value(false))
      .andExpect(jsonPath("$.passwordHash").doesNotExist());
    mvc.perform(post("/api/v1/auth/register").contentType("application/json").content(body))
      .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("EMAIL_ALREADY_USED"));
    mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(body))
      .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("EMAIL_NOT_VERIFIED"));

    var verification = "{\"token\":\"" + mail.lastToken() + "\"}";
    mvc.perform(post("/api/v1/auth/verify-email").contentType("application/json").content(verification))
      .andExpect(status().isNoContent());
    mvc.perform(post("/api/v1/auth/verify-email").contentType("application/json").content(verification))
      .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_TOKEN"));

    var login = mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(body))
      .andExpect(status().isOk()).andExpect(jsonPath("$.tokenType").value("Bearer"))
      .andReturn().getResponse().getContentAsString();
    var accessToken = json.readTree(login).get("accessToken").asString();
    mvc.perform(get("/api/v1/account/me").header("Authorization", "Bearer " + accessToken))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.email").value("new@example.com"))
      .andExpect(jsonPath("$.emailVerified").value(true));
    mvc.perform(post("/api/v1/auth/login").contentType("application/json")
      .content(body.replace("password123", "incorrect-password")))
      .andExpect(status().isUnauthorized())
      .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
  }

  @Test
  void verificationTokensExpireAndResendingDoesNotRevealAccounts() throws Exception {
    var user = users.saveAndFlush(new User("late@example.com", passwords.encode("password123")));
    var expired = tokens.issue(user.getId(), TokenPurpose.EMAIL_VERIFICATION, Duration.ofSeconds(-1));
    mvc.perform(post("/api/v1/auth/verify-email").contentType("application/json")
      .content("{\"token\":\"" + expired + "\"}"))
      .andExpect(status().isBadRequest());
    mvc.perform(post("/api/v1/auth/verification-email").contentType("application/json")
      .content("{\"email\":\"nobody@example.com\"}"))
      .andExpect(status().isAccepted());
    assertTrue(mail.sent.isEmpty());
    mvc.perform(post("/api/v1/auth/verification-email").contentType("application/json")
      .content("{\"email\":\"late@example.com\"}"))
      .andExpect(status().isAccepted());
    assertEquals("late@example.com", mail.sent.getLast().getTo()[0]);
  }

  @Test
  void browserSessionsUseHttpOnlyCookiesProtectedByCsrf() throws Exception {
    var credentials = "{\"email\":\"owner@example.com\",\"password\":\"password123\"}";
    mvc.perform(post("/api/v1/auth/session").contentType("application/json").content(credentials))
      .andExpect(status().isForbidden());

    var csrfResult = mvc.perform(get("/api/v1/auth/csrf")).andExpect(status().isOk()).andReturn();
    var csrf = json.readTree(csrfResult.getResponse().getContentAsString()).get("token").asString();
    var csrfCookie = csrfResult.getResponse().getCookie("XSRF-TOKEN");
    assertNotNull(csrfCookie);

    var session = mvc.perform(post("/api/v1/auth/session").contentType("application/json").content(credentials)
      .cookie(csrfCookie).header("X-XSRF-TOKEN", csrf))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.email").value("owner@example.com"))
      .andExpect(jsonPath("$.accessToken").doesNotExist())
      .andReturn().getResponse();
    var setCookie = session.getHeader("Set-Cookie");
    assertNotNull(setCookie);
    assertTrue(setCookie.contains("HttpOnly") && setCookie.contains("SameSite=Lax"));
    var sessionCookie = new Cookie(SessionCookies.NAME, setCookie.substring(setCookie.indexOf('=') + 1,
      setCookie.indexOf(';')));

    mvc.perform(get("/api/v1/account/me").cookie(sessionCookie)).andExpect(status().isOk());
    var workflow = "{\"name\":\"w\",\"enabled\":true,\"action\":{\"service\":\"timer\",\"operation\":\"interval\","
      + "\"params\":{\"minutes\":\"5\"}},\"reactions\":[{\"id\":\"mail\",\"service\":\"email\","
      + "\"operation\":\"send_email\",\"params\":{\"subject\":\"s\",\"body\":\"b\"}}]}";
    mvc.perform(post("/api/v1/workflows").cookie(sessionCookie).contentType("application/json").content(workflow))
      .andExpect(status().isForbidden());
    mvc.perform(post("/api/v1/workflows").cookie(sessionCookie, csrfCookie).header("X-XSRF-TOKEN", csrf)
      .contentType("application/json").content(workflow))
      .andExpect(status().isCreated());
    mvc.perform(post("/api/v1/workflows").header("Authorization", token).contentType("application/json")
      .content(workflow))
      .andExpect(status().isCreated());
    mvc.perform(delete("/api/v1/auth/session").cookie(sessionCookie, csrfCookie).header("X-XSRF-TOKEN", csrf))
      .andExpect(status().isNoContent())
      .andExpect(header().string("Set-Cookie", containsString("Max-Age=0")));
  }

  @Test
  void googleLoginsLinkVerifiedEmailsAndIssueSingleUseCodes() throws Exception {
    var code = userService.loginWithGoogle("google-sub-1", "Owner@Example.com", true);
    assertEquals("google-sub-1", users.findById(owner.getId()).orElseThrow().getGoogleSubject());
    var exchange = "{\"token\":\"" + code + "\"}";
    var csrfResult = mvc.perform(get("/api/v1/auth/csrf")).andReturn();
    var csrf = json.readTree(csrfResult.getResponse().getContentAsString()).get("token").asString();
    var csrfCookie = csrfResult.getResponse().getCookie("XSRF-TOKEN");
    mvc.perform(post("/api/v1/auth/session/oauth").contentType("application/json").content(exchange)
      .cookie(csrfCookie).header("X-XSRF-TOKEN", csrf))
      .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("owner@example.com"));
    mvc.perform(post("/api/v1/auth/session/oauth").contentType("application/json").content(exchange)
      .cookie(csrfCookie).header("X-XSRF-TOKEN", csrf))
      .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_TOKEN"));

    userService.loginWithGoogle("google-sub-2", "fresh@example.com", true);
    var created = users.findByEmail("fresh@example.com").orElseThrow();
    assertTrue(created.isEmailVerified());
    assertNull(created.getPasswordHash());
    users.saveAndFlush(new User("squatted@example.com", passwords.encode("attacker-password")));
    userService.loginWithGoogle("google-sub-4", "squatted@example.com", true);
    assertNull(users.findByEmail("squatted@example.com").orElseThrow().getPasswordHash());
    assertThrows(EmailNotVerifiedException.class,
      () -> userService.loginWithGoogle("google-sub-3", "unverified@example.com", false));
    mvc.perform(post("/api/v1/auth/login").contentType("application/json")
      .content("{\"email\":\"fresh@example.com\",\"password\":\"password123\"}"))
      .andExpect(status().isUnauthorized());
  }

  @Test
  void protectedResourcesRejectMissingInvalidAndExpiredTokens() throws Exception {
    mvc.perform(get("/api/v1/account/me")).andExpect(status().isUnauthorized());
    mvc.perform(get("/api/v1/account/me").header("Authorization", "Bearer bogus")).andExpect(status().isUnauthorized());
    mvc.perform(get("/api/v1/account/me").header("Authorization", token)).andExpect(status().isOk());
    var badSigner = NimbusJwtEncoder.withSecretKey(new SecretKeySpec(
      "different-signer-at-least-32-bytes-key".getBytes(StandardCharsets.UTF_8), "HmacSHA256"))
      .algorithm(MacAlgorithm.HS256).build();
    var subject = owner.getId().toString();
    for (var bad : List.of(
      signed(encoder, "area-test", subject, Instant.now().minusSeconds(90)),
      signed(encoder, "some-other-issuer", subject, Instant.now().plusSeconds(900)),
      signed(encoder, "area-test", "not-a-uuid", Instant.now().plusSeconds(900)),
      signed(badSigner, "area-test", subject, Instant.now().plusSeconds(900)))) {
      mvc.perform(get("/api/v1/account/me").header("Authorization", "Bearer " + bad))
        .andExpect(status().isUnauthorized());
    }
  }

  @Test
  void publicHealthAndCorsRestrictionsAreApplied() throws Exception {
    mvc.perform(get("/actuator/health")).andExpect(status().isOk());
    mvc.perform(options("/api/v1/account/me").header("Origin", "https://web.example")
      .header("Access-Control-Request-Method", "GET"))
      .andExpect(status().isOk())
      .andExpect(header().string("Access-Control-Allow-Origin", "https://web.example"));
    mvc.perform(options("/api/v1/account/me").header("Origin", "https://evil.example")
      .header("Access-Control-Request-Method", "GET"))
      .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
  }

  @Test
  void overlongBcryptPasswordsCannotRegister() throws Exception {
    var body = json.writeValueAsString(Map.of("email", "long@example.com", "password", "é".repeat(37)));
    mvc.perform(post("/api/v1/auth/register").contentType("application/json").content(body))
      .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_PASSWORD"));
    assertFalse(users.existsByEmail("long@example.com"));
  }

  private String signed(JwtEncoder signer, String issuer, String subject, Instant expiry) {
    var claims = JwtClaimsSet.builder().issuer(issuer).subject(subject)
      .issuedAt(Instant.now().minusSeconds(120)).expiresAt(expiry).build();
    return signer.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
  }
}
