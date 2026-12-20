package com.area.connection.application;

import com.area.connection.domain.exception.OAuthNotConfiguredException;
import com.area.identity.application.OneTimeTokenService;
import com.area.identity.domain.TokenPurpose;
import com.area.identity.domain.exception.InvalidTokenException;
import com.area.integration.application.GithubOAuthClient;
import java.time.Duration;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class GithubConnectService {
  private static final Duration STATE_LIFETIME = Duration.ofMinutes(10);
  private final GithubOAuthClient github;
  private final OneTimeTokenService tokens;
  private final ConnectionService connections;

  public GithubConnectService(GithubOAuthClient github, OneTimeTokenService tokens, ConnectionService connections) {
    this.github = github;
    this.tokens = tokens;
    this.connections = connections;
  }

  public String start(UUID ownerId) {
    if (!github.isConfigured()) {
      throw new OAuthNotConfiguredException();
    }
    return github.authorizationUrl(tokens.issue(ownerId, TokenPurpose.GITHUB_CONNECT, STATE_LIFETIME));
  }

  public void complete(String code, String state) {
    UUID ownerId = tokens.consume(state, TokenPurpose.GITHUB_CONNECT).orElseThrow(InvalidTokenException::new);
    connections.connect(ownerId, "github", github.exchange(code));
  }
}
