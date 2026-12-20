package com.area.integration.application;

import com.area.integration.domain.exception.IntegrationException;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.databind.JsonNode;

@Component
class ExternalApi {
  private static final Duration TIMEOUT = Duration.ofSeconds(10);
  private final RestClient client;

  ExternalApi() {
    var http = HttpClient.newBuilder().connectTimeout(TIMEOUT).followRedirects(HttpClient.Redirect.NEVER).build();
    var factory = new JdkClientHttpRequestFactory(http);
    factory.setReadTimeout(TIMEOUT);
    client = RestClient.builder()
      .requestFactory(factory)
      .defaultHeader(HttpHeaders.USER_AGENT, "AREA")
      .build();
  }

  JsonNode get(String service, Consumer<HttpHeaders> headers, String uri, Object... variables) {
    return call(service, false, () -> client.get().uri(uri, variables).headers(headers)
      .accept(MediaType.APPLICATION_JSON).retrieve().body(JsonNode.class));
  }

  JsonNode post(String service, Consumer<HttpHeaders> headers, Object body, String uri, Object... variables) {
    return call(service, true, () -> client.post().uri(uri, variables).headers(headers)
      .contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)
      .body(body).retrieve().body(JsonNode.class));
  }

  private <T> T call(String service, boolean sideEffect, Supplier<T> request) {
    try {
      return request.get();
    } catch (RestClientResponseException exception) {
      throw new IntegrationException(service + " responded with HTTP " + exception.getStatusCode().value(), exception);
    } catch (RestClientException exception) {
      throw new IntegrationException(service + " did not respond", exception, sideEffect);
    }
  }
}
