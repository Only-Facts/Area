package com.area.connection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.area.connection.application.ConnectionService;
import com.area.support.PostgresIntegrationTest;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.util.UriComponentsBuilder;

class GithubConnectIntegrationTest extends PostgresIntegrationTest {
  private static final HttpServer GITHUB = start();

  @Autowired
  ConnectionService connections;

  @DynamicPropertySource
  static void github(DynamicPropertyRegistry properties) {
    String url = "http://127.0.0.1:" + GITHUB.getAddress().getPort();
    properties.add("area.github.oauth-url", () -> url);
    properties.add("area.github.api-url", () -> url);
    properties.add("security.github.client-id", () -> "client-id");
    properties.add("security.github.client-secret", () -> "client-secret");
    properties.add("area.web-url", () -> "https://area.example");
  }

  @Test
  void delegatedAuthorizationStoresAnEncryptedConnectionForTheStateOwner() throws Exception {
    mvc.perform(get("/api/v1/auth/providers")).andExpect(jsonPath("$.githubOAuth").value(true));
    var body = mvc.perform(post("/api/v1/connections/github/oauth").header("Authorization", token))
      .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    var url = json.readTree(body).get("url").asString();
    var state = UriComponentsBuilder.fromUriString(url).build().getQueryParams().getFirst("state");
    assertTrue(url.contains("redirect_uri=https://area.example/api/v1/connections/github/oauth/callback"));

    mvc.perform(get("/api/v1/connections/github/oauth/callback").param("code", "good").param("state", state))
      .andExpect(status().isFound())
      .andExpect(header().string("Location", "https://area.example/services?connected=github"));
    assertEquals("gho_granted", connections.credential(owner.getId(), "github").orElseThrow());

    mvc.perform(get("/api/v1/connections/github/oauth/callback").param("code", "good").param("state", state))
      .andExpect(header().string("Location", "https://area.example/services?error=github"));
    mvc.perform(get("/api/v1/connections/github/oauth/callback").param("code", "good").param("state", "forged"))
      .andExpect(header().string("Location", "https://area.example/services?error=github"));
  }

  private static HttpServer start() {
    try {
      var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
      server.createContext("/login/oauth/access_token", exchange -> {
        String request = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        boolean valid = request.contains("\"code\":\"good\"")
          && request.contains("\"client_secret\":\"client-secret\"");
        reply(exchange, valid ? "{\"access_token\":\"gho_granted\"}" : "{\"error\":\"bad_verification_code\"}");
      });
      server.createContext("/user", exchange -> reply(exchange, "{\"login\":\"octo\"}"));
      server.start();
      return server;
    } catch (IOException exception) {
      throw new UncheckedIOException(exception);
    }
  }

  private static void reply(HttpExchange exchange, String body) throws IOException {
    byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
    exchange.getResponseHeaders().add("Content-Type", "application/json");
    exchange.sendResponseHeaders(200, bytes.length);
    exchange.getResponseBody().write(bytes);
    exchange.close();
  }
}
