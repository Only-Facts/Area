package com.area.execution.api.dto;

import com.area.execution.domain.ReactionResult;
import com.area.execution.domain.ReactionStatus;
import java.time.Instant;

public record ReactionResultResponse(
  String stepId,
  String service,
  String operation,
  ReactionStatus status,
  String message,
  Instant startedAt,
  Instant finishedAt
) {
  public static ReactionResultResponse from(ReactionResult result) {
    return new ReactionResultResponse(result.getStepId(), result.getService(), result.getOperation(),
      result.getStatus(), result.getMessage(), result.getStartedAt(), result.getFinishedAt());
  }
}
