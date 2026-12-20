package com.area.workflow.api.dto;

import com.area.workflow.domain.WorkflowDefinition;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record WorkflowRequest(
  @NotBlank @Size(max = 100) String name,
  boolean enabled,
  @NotNull @Valid StepDto action,
  @NotNull List<@NotNull @Valid StepDto> reactions,
  @Valid ConditionDto condition
) {
  public WorkflowDefinition definition() {
    return new WorkflowDefinition(action.toStep(), reactions.stream().map(StepDto::toStep).toList(),
      condition == null ? null : condition.toCondition());
  }
}
