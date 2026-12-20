package com.area.integration.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ProviderTest {
  private static TimerProvider timerAt(String instant) {
    return new TimerProvider(Clock.fixed(Instant.parse(instant), ZoneOffset.UTC));
  }

  @Test
  void intervalFiresAfterThePeriodElapses() {
    var params = Map.of("minutes", "5");
    var start = timerAt("2026-01-01T10:00:00Z").poll("interval", params, null, null);
    assertTrue(start.events().isEmpty());
    assertTrue(timerAt("2026-01-01T10:04:59Z").poll("interval", params, start.state(), null).events().isEmpty());
    var fired = timerAt("2026-01-01T10:05:00Z").poll("interval", params, start.state(), null);
    assertEquals(1, fired.events().size());
    assertEquals("2026-01-01T10:05:00Z", fired.events().getFirst().data().get("time"));
    var replayed = timerAt("2026-01-01T10:06:00Z").poll("interval", params, start.state(), null);
    assertEquals(fired.events().getFirst().key(), replayed.events().getFirst().key());
  }

  @Test
  void dailyFiresOncePerDayAfterTheTargetTime() {
    var params = Map.of("time", "09:00");
    var baseline = timerAt("2026-01-01T10:00:00Z").poll("daily", params, null, null);
    assertTrue(baseline.events().isEmpty());
    assertEquals("2026-01-01", baseline.state());
    assertTrue(timerAt("2026-01-02T08:59:00Z").poll("daily", params, baseline.state(), null).events().isEmpty());
    var fired = timerAt("2026-01-02T09:00:00Z").poll("daily", params, baseline.state(), null);
    assertEquals(1, fired.events().size());
    assertTrue(timerAt("2026-01-02T12:00:00Z").poll("daily", params, fired.state(), null).events().isEmpty());
  }

  @Test
  void weatherFiresOnlyWhenCrossingTheThreshold() {
    var params = Map.of("latitude", "48.8", "longitude", "2.3", "threshold", "20");
    var hot = WeatherProvider.evaluate("temperature_above", 25, 20, null, params);
    assertEquals(1, hot.events().size());
    assertEquals("25.0", hot.events().getFirst().data().get("temperature"));
    assertEquals("temperature_above:1", hot.events().getFirst().key());
    assertTrue(WeatherProvider.evaluate("temperature_above", 26, 20, hot.state(), params).events().isEmpty());
    var cooled = WeatherProvider.evaluate("temperature_above", 18, 20, hot.state(), params);
    assertTrue(cooled.events().isEmpty());
    assertEquals(1, WeatherProvider.evaluate("temperature_above", 21, 20, cooled.state(), params).events().size());
    assertEquals(1, WeatherProvider.evaluate("temperature_below", 5, 10, null, params).events().size());
  }
}
