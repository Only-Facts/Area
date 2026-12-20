package com.area.connection.api;

import com.area.connection.api.dto.AuthorizationResponse;
import com.area.connection.api.dto.ConnectionRequest;
import com.area.connection.api.dto.ConnectionResponse;
import com.area.connection.application.ConnectionService;
import com.area.connection.application.GithubConnectService;
import com.area.identity.domain.exception.InvalidTokenException;
import com.area.integration.domain.exception.IntegrationException;
import com.area.shared.api.ApiPaths;
import com.area.shared.exception.DomainException;
import com.area.shared.security.JwtService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.V1 + "/connections")
@SecurityRequirement(name = "bearerAuth")
class ConnectionController {
  private static final Logger LOG = LoggerFactory.getLogger(ConnectionController.class);
  private final ConnectionService connections;
  private final GithubConnectService githubConnect;
  private final String webUrl;

  ConnectionController(
    ConnectionService connections,
    GithubConnectService githubConnect,
    @Value("${area.web-url}") String webUrl
  ) {
    this.connections = connections;
    this.githubConnect = githubConnect;
    this.webUrl = webUrl;
  }

  @GetMapping
  List<ConnectionResponse> list(@AuthenticationPrincipal Jwt jwt) {
    return connections.list(JwtService.userId(jwt)).stream().map(ConnectionResponse::from).toList();
  }

  @PutMapping("/{service}")
  ConnectionResponse connect(
    @AuthenticationPrincipal Jwt jwt, @PathVariable String service,
    @Valid @RequestBody ConnectionRequest request
  ) {
    return ConnectionResponse.from(connections.connect(JwtService.userId(jwt), service, request.secret()));
  }

  @PostMapping("/github/oauth")
  AuthorizationResponse authorizeGithub(@AuthenticationPrincipal Jwt jwt) {
    return new AuthorizationResponse(githubConnect.start(JwtService.userId(jwt)));
  }

  @GetMapping("/github/oauth/callback")
  ResponseEntity<Void> completeGithub(
    @RequestParam(required = false) String code,
    @RequestParam(required = false) String state
  ) {
    String outcome = "connected=github";
    try {
      if (code == null || state == null) {
        throw new InvalidTokenException();
      }
      githubConnect.complete(code, state);
    } catch (DomainException | IntegrationException exception) {
      LOG.info("GitHub connection failed: {}", exception.getMessage());
      outcome = "error=github";
    }
    return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(webUrl + "/services?" + outcome)).build();
  }

  @DeleteMapping("/{service}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void disconnect(@AuthenticationPrincipal Jwt jwt, @PathVariable String service) {
    connections.disconnect(JwtService.userId(jwt), service);
  }
}
