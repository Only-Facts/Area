package com.area.workflow.api.dto;

import com.area.workflow.domain.Step;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Map;

public record StepDto(
  @Size(max = 32) String id,
  @NotBlank @Size(max = 64) String service,
  @NotBlank @Size(max = 64) String operation,
  @Size(max = 20) Map<@NotBlank String, @NotNull String> params
) {
  public Step toStep() {
    return new Step(id, service, operation, params);
  }

  public static StepDto from(Step step) {
    return new StepDto(step.id(), step.service(), step.operation(), step.params());
  }
}
