package com.area.execution.api.dto;

import com.area.execution.application.ExecutionDetails;
import com.area.execution.domain.Branch;
import com.area.execution.domain.ExecutionStatus;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record ExecutionResponse(
  UUID id,
  ExecutionStatus status,
  Branch branch,
  String message,
  Map<String, String> trigger,
  List<ReactionResultResponse> reactions,
  Instant createdAt,
  Instant startedAt,
  Instant finishedAt
) {
  public static ExecutionResponse from(ExecutionDetails details) {
    var execution = details.execution();
    return new ExecutionResponse(execution.getId(), execution.getStatus(), execution.getBranch(),
      execution.getMessage(), execution.getTriggerData(),
      details.reactions().stream().map(ReactionResultResponse::from).toList(),
      execution.getCreatedAt(), execution.getStartedAt(), execution.getFinishedAt());
  }
}
