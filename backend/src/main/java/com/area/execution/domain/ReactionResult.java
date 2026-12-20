package com.area.execution.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reaction_results")
public class ReactionResult {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "execution_id", nullable = false)
  private UUID executionId;

  @Column(nullable = false)
  private int position;

  @Column(name = "step_id", nullable = false)
  private String stepId;

  @Column(nullable = false)
  private String service;

  @Column(nullable = false)
  private String operation;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ReactionStatus status;

  private String message;

  @Column(name = "started_at", nullable = false)
  private Instant startedAt;

  @Column(name = "finished_at")
  private Instant finishedAt;

  protected ReactionResult() {
  }

  public ReactionResult(UUID executionId, int position, String stepId, String service, String operation) {
    this.executionId = executionId;
    this.position = position;
    this.stepId = stepId;
    this.service = service;
    this.operation = operation;
    this.status = ReactionStatus.STARTED;
    this.startedAt = Instant.now();
  }

  public void finish(ReactionStatus status, String message) {
    this.status = status;
    this.message = Execution.truncate(message);
    this.finishedAt = Instant.now();
  }

  public UUID getId() {
    return id;
  }

  public UUID getExecutionId() {
    return executionId;
  }

  public String getStepId() {
    return stepId;
  }

  public String getService() {
    return service;
  }

  public String getOperation() {
    return operation;
  }

  public ReactionStatus getStatus() {
    return status;
  }

  public String getMessage() {
    return message;
  }

  public Instant getStartedAt() {
    return startedAt;
  }

  public Instant getFinishedAt() {
    return finishedAt;
  }
}
