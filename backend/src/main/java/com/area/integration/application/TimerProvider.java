package com.area.integration.application;

import com.area.integration.domain.Field;
import com.area.integration.domain.Operation;
import com.area.integration.domain.PollResult;
import com.area.integration.domain.ServiceDefinition;
import com.area.integration.domain.ServiceProvider;
import com.area.integration.domain.TriggerEvent;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
class TimerProvider implements ServiceProvider {
  private static final ServiceDefinition DEFINITION = new ServiceDefinition(
    "timer", "Timer", "Trigger workflows on a schedule", null,
    List.of(
      new Operation("interval", "Every N minutes",
        List.of(Field.number("minutes", "Minutes", 1, 10080)), List.of("time")),
      new Operation("daily", "Every day at a UTC time",
        List.of(Field.time("time", "Time (UTC, HH:mm)")), List.of("time", "date"))),
    List.of());

  private final Clock clock;

  TimerProvider(Clock clock) {
    this.clock = clock;
  }

  @Override
  public ServiceDefinition definition() {
    return DEFINITION;
  }

  @Override
  public PollResult poll(String action, Map<String, String> params, String state, String credential) {
    Instant now = clock.instant();
    return action.equals("interval") ? interval(now, params, state) : daily(now, params, state);
  }

  private static PollResult interval(Instant now, Map<String, String> params, String state) {
    if (state == null) {
      return PollResult.quiet(Long.toString(now.getEpochSecond()));
    }
    long due = Long.parseLong(state) + Long.parseLong(params.get("minutes")) * 60;
    if (now.getEpochSecond() < due) {
      return PollResult.quiet(state);
    }
    var event = new TriggerEvent("interval:" + due, Map.of("time", now.toString()));
    return new PollResult(Long.toString(now.getEpochSecond()), List.of(event));
  }

  private static PollResult daily(Instant now, Map<String, String> params, String state) {
    LocalTime target = LocalTime.parse(params.get("time"));
    LocalDate today = LocalDate.ofInstant(now, ZoneOffset.UTC);
    boolean due = !LocalTime.ofInstant(now, ZoneOffset.UTC).isBefore(target);
    if (!due || today.toString().equals(state)) {
      return PollResult.quiet(state);
    }
    if (state == null) {
      return PollResult.quiet(today.toString());
    }
    var event = new TriggerEvent("daily:" + today, Map.of("time", now.toString(), "date", today.toString()));
    return new PollResult(today.toString(), List.of(event));
  }
}
