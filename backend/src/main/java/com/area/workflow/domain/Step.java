package com.area.workflow.domain;

import java.util.Map;

public record Step(String id, String service, String operation, Map<String, String> params) {
  public Step {
    params = params == null ? Map.of() : Map.copyOf(params);
  }

  public String label() {
    return service + "." + operation;
  }
}
