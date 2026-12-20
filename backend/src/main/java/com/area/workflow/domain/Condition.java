package com.area.workflow.domain;

import com.area.workflow.domain.exception.UnresolvedValueException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record Condition(
  String left,
  ConditionOperator operator,
  String right,
  List<Step> whenTrue,
  List<Step> whenFalse
) {
  public Condition {
    right = right == null ? "" : right;
    whenTrue = List.copyOf(whenTrue);
    whenFalse = List.copyOf(whenFalse);
  }

  public boolean matches(Map<String, String> values) {
    String reference = Template.singleReference(left).orElseThrow();
    String value = values.get(reference);
    if (operator == ConditionOperator.EXISTS) {
      return value != null && !value.isBlank();
    }
    if (value == null) {
      throw new UnresolvedValueException("Missing value for {{" + reference + "}}");
    }
    return switch (operator) {
      case EQUALS -> value.equals(right);
      case NOT_EQUALS -> !value.equals(right);
      case CONTAINS -> value.contains(right);
      case GREATER_THAN -> number(reference, value).compareTo(new BigDecimal(right)) > 0;
      case LESS_THAN -> number(reference, value).compareTo(new BigDecimal(right)) < 0;
      case EXISTS -> throw new IllegalStateException();
    };
  }

  public List<Step> branch(boolean result) {
    return result ? whenTrue : whenFalse;
  }

  private static BigDecimal number(String reference, String value) {
    try {
      return new BigDecimal(value.trim());
    } catch (NumberFormatException exception) {
      throw new UnresolvedValueException("{{" + reference + "}} is not a number");
    }
  }
}
