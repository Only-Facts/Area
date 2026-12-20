package com.area.workflow.domain;

import java.util.List;
import java.util.stream.Stream;

public record WorkflowDefinition(Step action, List<Step> reactions, Condition condition) {
  public WorkflowDefinition {
    reactions = List.copyOf(reactions);
  }

  public List<Step> allReactions() {
    if (condition == null) {
      return reactions;
    }
    return Stream.of(reactions, condition.whenTrue(), condition.whenFalse()).flatMap(List::stream).toList();
  }
}
