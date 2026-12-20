package com.area.integration.domain;

import java.util.List;
import java.util.Optional;

public record ServiceDefinition(
  String name,
  String displayName,
  String description,
  String credentialLabel,
  List<Operation> actions,
  List<Operation> reactions
) {
  public ServiceDefinition {
    actions = List.copyOf(actions);
    reactions = List.copyOf(reactions);
  }

  public boolean requiresConnection() {
    return credentialLabel != null;
  }

  public Optional<Operation> action(String operation) {
    return actions.stream().filter(action -> action.name().equals(operation)).findFirst();
  }

  public Optional<Operation> reaction(String operation) {
    return reactions.stream().filter(reaction -> reaction.name().equals(operation)).findFirst();
  }
}
