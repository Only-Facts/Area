package com.area.integration.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.area.integration.domain.ReactionContext;
import com.area.integration.domain.exception.IntegrationException;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ExternalProvidersTest {
  private final List<String> requests = new CopyOnWriteArrayList<>();
  private HttpServer server;
  private String baseUrl;

  @BeforeEach
  void start() throws IOException {
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    respond("/repos/octo/app/issues", """
      [{"number":3,"title":"URGENT crash","html_url":"https://github.com/octo/app/issues/3","user":{"login":"ana"}},
       {"number":2,"title":"PR","html_url":"u","user":{"login":"bo"},"pull_request":{}},
       {"number":1,"title":"Old","html_url":"u","user":{"login":"bo"}}]
      """);
    respond("/webhooks/123/token", "");
    server.start();
    baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
  }

  @AfterEach
  void stop() {
    server.stop(0);
  }

  @Test
  void githubEmitsStableKeysForNewIssuesOnly() {
    var github = new GithubProvider(new ExternalApi(), baseUrl);
    var params = Map.of("repository", "octo/app");

    var baseline = github.poll("new_issue", params, null, "token");
    var fresh = github.poll("new_issue", params, "1", "token");

    assertTrue(baseline.events().isEmpty());
    assertEquals("3", baseline.state());
    assertEquals(1, fresh.events().size());
    assertEquals("new_issue:3", fresh.events().getFirst().key());
    assertEquals("URGENT crash", fresh.events().getFirst().data().get("title"));
    assertEquals("ana", fresh.events().getFirst().data().get("author"));
    assertTrue(requests.getFirst().startsWith("GET Bearer token"));
  }

  @Test
  void githubCreateIssueReturnsDeclaredOutputs() {
    var github = new GithubProvider(new ExternalApi(), baseUrl);

    var outputs = github.react("create_issue", Map.of("repository", "octo/app", "title", "Follow up"),
      new ReactionContext("me@example.com", "token"));

    assertEquals(Map.of("number", "7", "url", "https://github.com/octo/app/issues/7"), outputs);
    assertTrue(requests.getLast().contains("\"title\":\"Follow up\""));
  }

  @Test
  void discordPostsTheMessageWithoutMentions() {
    var discord = new DiscordProvider(new ExternalApi(), baseUrl);

    discord.react("send_message", Map.of("content", "@everyone New issue"),
      new ReactionContext("me@example.com", "https://discord.com/api/webhooks/123/token"));

    assertTrue(requests.getLast().contains("\"content\":\"@everyone New issue\""));
    assertTrue(requests.getLast().contains("\"allowed_mentions\":{\"parse\":[]}"));
    assertThrows(IntegrationException.class, () -> discord.react("send_message", Map.of("content", "x"),
      new ReactionContext("me@example.com", "https://evil.example/api/webhooks/1/x")));
  }

  private void respond(String path, String getBody) {
    server.createContext(path, exchange -> {
      String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
      String authorization = exchange.getRequestHeaders().getFirst("Authorization");
      requests.add(exchange.getRequestMethod() + " " + authorization + " " + body);
      boolean post = exchange.getRequestMethod().equals("POST");
      String response = post && path.endsWith("/issues")
        ? "{\"number\":7,\"html_url\":\"https://github.com/octo/app/issues/7\"}"
        : getBody;
      byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
      exchange.getResponseHeaders().add("Content-Type", "application/json");
      if (bytes.length == 0) {
        exchange.sendResponseHeaders(204, -1);
      } else {
        exchange.sendResponseHeaders(post ? 201 : 200, bytes.length);
        exchange.getResponseBody().write(bytes);
      }
      exchange.close();
    });
  }
}
