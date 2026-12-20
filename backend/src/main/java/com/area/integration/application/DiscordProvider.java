package com.area.integration.application;

import com.area.integration.domain.Field;
import com.area.integration.domain.Operation;
import com.area.integration.domain.ReactionContext;
import com.area.integration.domain.ServiceDefinition;
import com.area.integration.domain.ServiceProvider;
import com.area.integration.domain.exception.IntegrationException;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
class DiscordProvider implements ServiceProvider {
  private static final Pattern WEBHOOK = Pattern.compile(
    "https://(?:discord|discordapp)\\.com/api/webhooks/(\\d+)/([\\w-]+)");
  private static final int MAX_LENGTH = 2000;
  private static final ServiceDefinition DEFINITION = new ServiceDefinition(
    "discord", "Discord", "Post messages to a Discord channel", "Webhook URL",
    List.of(),
    List.of(new Operation("send_message", "Send a message",
      List.of(Field.textarea("content", "Message", true)), List.of())));

  private final ExternalApi api;
  private final String webhookUrl;

  DiscordProvider(ExternalApi api, @Value("${area.discord.api-url}") String apiUrl) {
    this.api = api;
    this.webhookUrl = apiUrl + "/webhooks/{id}/{token}";
  }

  @Override
  public ServiceDefinition definition() {
    return DEFINITION;
  }

  @Override
  public void verifyCredential(String credential) {
    var webhook = parse(credential);
    api.get("Discord", headers -> {}, webhookUrl, webhook[0], webhook[1]);
  }

  @Override
  public Map<String, String> react(String reaction, Map<String, String> params, ReactionContext context) {
    var webhook = parse(context.credential());
    String content = params.get("content");
    if (content.length() > MAX_LENGTH) {
      content = content.substring(0, MAX_LENGTH);
    }
    api.post("Discord", headers -> {}, Map.of("content", content, "allowed_mentions", Map.of("parse", List.of())),
      webhookUrl, webhook[0], webhook[1]);
    return Map.of();
  }

  private static String[] parse(String url) {
    var matcher = WEBHOOK.matcher(url.trim());
    if (!matcher.matches()) {
      throw new IntegrationException("Enter a Discord webhook URL");
    }
    return new String[]{matcher.group(1), matcher.group(2)};
  }
}
