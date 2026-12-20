package com.area.identity.application;

import com.area.identity.domain.OneTimeToken;
import com.area.identity.domain.TokenPurpose;
import com.area.identity.persistence.OneTimeTokenRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OneTimeTokenService {
  private static final int TOKEN_BYTES = 32;
  private final SecureRandom random = new SecureRandom();
  private final OneTimeTokenRepository tokens;

  public OneTimeTokenService(OneTimeTokenRepository tokens) {
    this.tokens = tokens;
  }

  @Transactional
  public String issue(UUID userId, TokenPurpose purpose, Duration lifetime) {
    byte[] bytes = new byte[TOKEN_BYTES];
    random.nextBytes(bytes);
    String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    tokens.save(new OneTimeToken(userId, purpose, hash(token), Instant.now().plus(lifetime)));
    return token;
  }

  @Transactional
  public Optional<UUID> consume(String token, TokenPurpose purpose) {
    if (token == null || token.isBlank()) {
      return Optional.empty();
    }
    return tokens.findForUpdateByTokenHashAndPurpose(hash(token), purpose)
      .filter(found -> found.consume(Instant.now()))
      .map(OneTimeToken::getUserId);
  }

  private static String hash(String token) {
    try {
      byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(digest);
    } catch (NoSuchAlgorithmException exception) {
      throw new IllegalStateException(exception);
    }
  }
}
