package com.area.workflow.api.dto;

import com.area.workflow.domain.Condition;
import com.area.workflow.domain.ConditionOperator;
import com.area.workflow.domain.Step;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record ConditionDto(
  @NotBlank @Size(max = 100) String left,
  @NotNull ConditionOperator operator,
  @Size(max = 500) String right,
  @NotNull List<@NotNull @Valid StepDto> whenTrue,
  @NotNull List<@NotNull @Valid StepDto> whenFalse
) {
  public Condition toCondition() {
    return new Condition(left, operator, right, steps(whenTrue), steps(whenFalse));
  }

  public static ConditionDto from(Condition condition) {
    return new ConditionDto(condition.left(), condition.operator(), condition.right(),
      condition.whenTrue().stream().map(StepDto::from).toList(),
      condition.whenFalse().stream().map(StepDto::from).toList());
  }

  private static List<Step> steps(List<StepDto> steps) {
    return steps.stream().map(StepDto::toStep).toList();
  }
}
