package com.area.workflow.api.dto;

import com.area.workflow.domain.Workflow;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record WorkflowResponse(
  UUID id,
  String name,
  boolean enabled,
  StepDto action,
  List<StepDto> reactions,
  ConditionDto condition,
  String lastError,
  Instant lastTriggeredAt,
  Instant createdAt,
  Instant updatedAt
) {
  public static WorkflowResponse from(Workflow workflow) {
    var definition = workflow.definition();
    return new WorkflowResponse(workflow.getId(), workflow.getName(), workflow.isEnabled(),
      StepDto.from(definition.action()), definition.reactions().stream().map(StepDto::from).toList(),
      definition.condition() == null ? null : ConditionDto.from(definition.condition()),
      workflow.getLastError(), workflow.getLastTriggeredAt(), workflow.getCreatedAt(), workflow.getUpdatedAt());
  }
}
