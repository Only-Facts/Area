package com.area.integration.domain;

import java.util.Map;

public record TriggerEvent(String key, Map<String, String> data) {
  public TriggerEvent {
    data = Map.copyOf(data);
  }
}
