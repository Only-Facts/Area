package com.area.workflow.application;

import com.area.catalogue.application.ServiceCatalogue;
import com.area.catalogue.domain.StepKind;
import com.area.connection.application.ConnectionService;
import com.area.integration.domain.Operation;
import com.area.workflow.domain.Condition;
import com.area.workflow.domain.ConditionOperator;
import com.area.workflow.domain.Step;
import com.area.workflow.domain.Template;
import com.area.workflow.domain.WorkflowDefinition;
import com.area.workflow.domain.exception.ConnectionRequiredException;
import com.area.workflow.domain.exception.InvalidWorkflowException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
class WorkflowValidator {
  private static final Pattern STEP_ID = Pattern.compile("[a-z][a-z0-9_]{0,31}");
  private static final int MAX_CONDITION_VALUE = 500;
  private final ServiceCatalogue catalogue;
  private final ConnectionService connections;

  WorkflowValidator(ServiceCatalogue catalogue, ConnectionService connections) {
    this.catalogue = catalogue;
    this.connections = connections;
  }

  WorkflowDefinition validate(UUID ownerId, WorkflowDefinition definition) {
    Step action = validateStep(ownerId, StepKind.ACTION, definition.action());
    Set<String> available = new HashSet<>(operation(StepKind.ACTION, action).variables());
    Set<String> stepIds = new HashSet<>();
    List<Step> reactions = validateSequence(ownerId, definition.reactions(), available, stepIds);
    Condition condition = definition.condition() == null
      ? null
      : validateCondition(ownerId, definition.condition(), available, stepIds);
    var validated = new WorkflowDefinition(action, reactions, condition);
    if (validated.allReactions().isEmpty()) {
      throw new InvalidWorkflowException("Add at least one reaction");
    }
    return validated;
  }

  private Condition validateCondition(UUID ownerId, Condition condition, Set<String> available, Set<String> stepIds) {
    if (condition.operator() == null) {
      throw new InvalidWorkflowException("Choose a condition operator");
    }
    String left = condition.left() == null ? "" : condition.left().trim();
    String reference = Template.singleReference(left)
      .orElseThrow(() -> new InvalidWorkflowException("The condition must compare a single {{variable}}"));
    requireAvailable(reference, available);
    String right = validateConditionValue(condition);
    if (condition.whenTrue().isEmpty() || condition.whenFalse().isEmpty()) {
      throw new InvalidWorkflowException("Both condition branches need at least one reaction");
    }
    var whenTrue = validateSequence(ownerId, condition.whenTrue(), new HashSet<>(available), stepIds);
    var whenFalse = validateSequence(ownerId, condition.whenFalse(), new HashSet<>(available), stepIds);
    return new Condition(left, condition.operator(), right, whenTrue, whenFalse);
  }

  private static String validateConditionValue(Condition condition) {
    String right = condition.right().trim();
    if (condition.operator() == ConditionOperator.EXISTS) {
      if (!right.isEmpty()) {
        throw new InvalidWorkflowException("The exists operator takes no value");
      }
      return right;
    }
    if (right.isEmpty() || right.length() > MAX_CONDITION_VALUE || right.contains("{{")) {
      throw new InvalidWorkflowException("Enter a plain condition value of at most 500 characters");
    }
    if (condition.operator().isNumeric()) {
      try {
        new BigDecimal(right);
      } catch (NumberFormatException exception) {
        throw new InvalidWorkflowException("The condition value must be a number");
      }
    }
    return right;
  }

  private List<Step> validateSequence(UUID ownerId, List<Step> steps, Set<String> available, Set<String> stepIds) {
    List<Step> validated = new ArrayList<>();
    for (Step step : steps) {
      if (step.id() == null || !STEP_ID.matcher(step.id()).matches()) {
        throw new InvalidWorkflowException("Reaction ids must match " + STEP_ID.pattern());
      }
      if (!stepIds.add(step.id())) {
        throw new InvalidWorkflowException("Duplicate reaction id " + step.id());
      }
      Step reaction = validateStep(ownerId, StepKind.REACTION, step);
      reaction.params().values().forEach(value -> Template.references(value)
        .forEach(reference -> requireAvailable(reference, available)));
      operation(StepKind.REACTION, reaction).variables()
        .forEach(variable -> available.add(reaction.id() + "." + variable));
      validated.add(reaction);
    }
    return validated;
  }

  private static void requireAvailable(String reference, Set<String> available) {
    if (!available.contains(reference)) {
      throw new InvalidWorkflowException("Unknown or inaccessible variable {{" + reference + "}}");
    }
  }

  private Step validateStep(UUID ownerId, StepKind kind, Step step) {
    var params = catalogue.validate(kind, step.service(), step.operation(), step.params());
    var definition = catalogue.definition(step.service());
    if (definition.requiresConnection() && !connections.isConnected(ownerId, step.service())) {
      throw new ConnectionRequiredException(definition.displayName());
    }
    return new Step(kind == StepKind.ACTION ? null : step.id(), step.service(), step.operation(), params);
  }

  private Operation operation(StepKind kind, Step step) {
    return catalogue.operation(kind, step.service(), step.operation());
  }
}
