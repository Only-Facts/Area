package com.area.integration.application;

import com.area.integration.domain.Field;
import com.area.integration.domain.Operation;
import com.area.integration.domain.PollResult;
import com.area.integration.domain.ServiceDefinition;
import com.area.integration.domain.ServiceProvider;
import com.area.integration.domain.TriggerEvent;
import com.area.integration.domain.exception.IntegrationException;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
class WeatherProvider implements ServiceProvider {
  private static final List<Field> FIELDS = List.of(
    Field.number("latitude", "Latitude", -90, 90),
    Field.number("longitude", "Longitude", -180, 180),
    Field.number("threshold", "Threshold (°C)", -100, 100));
  private static final List<String> VARIABLES = List.of("temperature", "latitude", "longitude");
  private static final ServiceDefinition DEFINITION = new ServiceDefinition(
    "weather", "Weather", "Current conditions from Open-Meteo", null,
    List.of(
      new Operation("temperature_above", "Temperature rises above a threshold", FIELDS, VARIABLES),
      new Operation("temperature_below", "Temperature drops below a threshold", FIELDS, VARIABLES)),
    List.of());

  private final ExternalApi api;
  private final String apiUrl;

  WeatherProvider(ExternalApi api, @Value("${area.weather.api-url}") String apiUrl) {
    this.api = api;
    this.apiUrl = apiUrl;
  }

  @Override
  public ServiceDefinition definition() {
    return DEFINITION;
  }

  @Override
  public PollResult poll(String action, Map<String, String> params, String state, String credential) {
    var response = api.get("Open-Meteo", headers -> {},
      apiUrl + "/v1/forecast?latitude={lat}&longitude={lon}&current=temperature_2m",
      params.get("latitude"), params.get("longitude"));
    var temperature = response.path("current").path("temperature_2m");
    if (!temperature.isNumber()) {
      throw new IntegrationException("Open-Meteo returned no temperature");
    }
    return evaluate(action, temperature.asDouble(), Double.parseDouble(params.get("threshold")), state, params);
  }

  static PollResult evaluate(
    String action, double temperature, double threshold, String state,
    Map<String, String> params
  ) {
    boolean matches = action.equals("temperature_above") ? temperature > threshold : temperature < threshold;
    boolean matched = state != null && state.startsWith("true");
    long crossings = crossings(state);
    if (!matches || matched) {
      return PollResult.quiet(matches + ":" + crossings);
    }
    long crossing = crossings + 1;
    var event = new TriggerEvent(action + ":" + crossing, Map.of(
      "temperature", Double.toString(temperature),
      "latitude", params.get("latitude"),
      "longitude", params.get("longitude")));
    return new PollResult("true:" + crossing, List.of(event));
  }

  private static long crossings(String state) {
    if (state == null || !state.contains(":")) {
      return 0;
    }
    return Long.parseLong(state.substring(state.indexOf(':') + 1));
  }
}
