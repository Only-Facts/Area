package com.area.integration.application;

import com.area.integration.domain.Field;
import com.area.integration.domain.Operation;
import com.area.integration.domain.PollResult;
import com.area.integration.domain.ReactionContext;
import com.area.integration.domain.ServiceDefinition;
import com.area.integration.domain.ServiceProvider;
import com.area.integration.domain.TriggerEvent;
import com.area.integration.domain.exception.IntegrationException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.StreamSupport;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

@Component
class GithubProvider implements ServiceProvider {
  private static final Field REPOSITORY = Field.text("repository", "Repository (owner/name)", "[\\w.-]+/[\\w.-]+");
  private static final List<String> TRIGGER_VARIABLES = List.of("number", "title", "url", "author");
  private static final ServiceDefinition DEFINITION = new ServiceDefinition(
    "github", "GitHub", "Repositories, issues and pull requests", "Personal access token",
    List.of(
      new Operation("new_issue", "A new issue is opened", List.of(REPOSITORY), TRIGGER_VARIABLES),
      new Operation("new_pull_request", "A new pull request is opened", List.of(REPOSITORY), TRIGGER_VARIABLES)),
    List.of(
      new Operation("create_issue", "Open an issue",
        List.of(REPOSITORY, Field.text("title", "Title"), Field.textarea("body", "Body", false)),
        List.of("number", "url"))));

  private final ExternalApi api;
  private final String apiUrl;

  GithubProvider(ExternalApi api, @Value("${area.github.api-url}") String apiUrl) {
    this.api = api;
    this.apiUrl = apiUrl;
  }

  @Override
  public ServiceDefinition definition() {
    return DEFINITION;
  }

  @Override
  public void verifyCredential(String credential) {
    api.get("GitHub", auth(credential), apiUrl + "/user");
  }

  @Override
  public PollResult poll(String action, Map<String, String> params, String state, String credential) {
    String[] repository = params.get("repository").split("/", 2);
    boolean issues = action.equals("new_issue");
    JsonNode items = api.get("GitHub", auth(credential),
      apiUrl + "/repos/{owner}/{name}/" + (issues ? "issues" : "pulls")
        + "?state=all&sort=created&direction=desc&per_page=30",
      repository[0], repository[1]);
    List<JsonNode> created = StreamSupport.stream(items.spliterator(), false)
      .filter(item -> !issues || !item.has("pull_request"))
      .toList();
    long latest = created.stream().mapToLong(GithubProvider::number).max().orElse(0);
    if (state == null) {
      return PollResult.quiet(Long.toString(latest));
    }
    long seen = Long.parseLong(state);
    var events = created.stream()
      .filter(item -> number(item) > seen)
      .sorted(Comparator.comparingLong(GithubProvider::number))
      .map(item -> event(action, item))
      .toList();
    return new PollResult(Long.toString(Math.max(seen, latest)), events);
  }

  @Override
  public Map<String, String> react(String reaction, Map<String, String> params, ReactionContext context) {
    String[] repository = params.get("repository").split("/", 2);
    JsonNode issue = api.post("GitHub", auth(context.credential()),
      Map.of("title", params.get("title"), "body", params.getOrDefault("body", "")),
      apiUrl + "/repos/{owner}/{name}/issues", repository[0], repository[1]);
    if (issue == null || !issue.path("number").isNumber()) {
      throw new IntegrationException("GitHub returned no issue");
    }
    return Map.of("number", issue.path("number").asString(), "url", issue.path("html_url").asString());
  }

  private static TriggerEvent event(String action, JsonNode item) {
    return new TriggerEvent(action + ":" + number(item), Map.of(
      "number", item.path("number").asString(),
      "title", item.path("title").asString(),
      "url", item.path("html_url").asString(),
      "author", item.path("user").path("login").asString()));
  }

  private static long number(JsonNode item) {
    return item.path("number").asLong();
  }

  private static Consumer<HttpHeaders> auth(String token) {
    return headers -> {
      headers.setBearerAuth(token);
      headers.set(HttpHeaders.ACCEPT, "application/vnd.github+json");
      headers.set("X-GitHub-Api-Version", "2022-11-28");
    };
  }
}
