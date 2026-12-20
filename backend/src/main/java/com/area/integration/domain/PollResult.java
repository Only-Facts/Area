package com.area.integration.domain;

import java.util.List;

public record PollResult(String state, List<TriggerEvent> events) {
  public PollResult {
    events = List.copyOf(events);
  }

  public static PollResult quiet(String state) {
    return new PollResult(state, List.of());
  }
}
