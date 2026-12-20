package com.area.integration.domain;

import java.util.List;

public record Operation(String name, String description, List<Field> fields, List<String> variables) {
  public Operation {
    fields = List.copyOf(fields);
    variables = List.copyOf(variables);
  }
}
