package com.area.integration.application;

import com.area.integration.domain.exception.IntegrationException;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class GithubOAuthClient {
  private final ExternalApi api;
  private final String oauthUrl;
  private final String clientId;
  private final String clientSecret;
  private final String redirectUri;

  GithubOAuthClient(
    ExternalApi api,
    @Value("${area.github.oauth-url}") String oauthUrl,
    @Value("${security.github.client-id:}") String clientId,
    @Value("${security.github.client-secret:}") String clientSecret,
    @Value("${area.web-url}") String webUrl
  ) {
    this.api = api;
    this.oauthUrl = oauthUrl;
    this.clientId = clientId;
    this.clientSecret = clientSecret;
    this.redirectUri = webUrl + "/api/v1/connections/github/oauth/callback";
  }

  public boolean isConfigured() {
    return !clientId.isBlank() && !clientSecret.isBlank();
  }

  public String authorizationUrl(String state) {
    return UriComponentsBuilder.fromUriString(oauthUrl).path("/login/oauth/authorize")
      .queryParam("client_id", clientId)
      .queryParam("redirect_uri", redirectUri)
      .queryParam("scope", "repo")
      .queryParam("state", state)
      .encode().build().toUriString();
  }

  public String exchange(String code) {
    var response = api.post("GitHub", headers -> {},
      Map.of("client_id", clientId, "client_secret", clientSecret, "code", code, "redirect_uri", redirectUri),
      oauthUrl + "/login/oauth/access_token");
    var token = response == null ? null : response.path("access_token");
    if (token == null || !token.isString() || token.asString().isBlank()) {
      throw new IntegrationException("GitHub did not grant access");
    }
    return token.asString();
  }
}
