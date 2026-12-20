package com.area.execution.domain;

import com.area.execution.persistence.TriggerDataConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "executions")
public class Execution {
  private static final int MAX_MESSAGE = 500;

  @Id
  private UUID id;

  @Column(name = "workflow_id", nullable = false)
  private UUID workflowId;

  @Column(name = "owner_id", nullable = false)
  private UUID ownerId;

  @Column(name = "event_key", nullable = false)
  private String eventKey;

  @Convert(converter = TriggerDataConverter.class)
  @Column(name = "trigger_data", nullable = false)
  private Map<String, String> triggerData;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ExecutionStatus status;

  @Enumerated(EnumType.STRING)
  private Branch branch;

  private String message;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  @Column(name = "started_at")
  private Instant startedAt;

  @Column(name = "finished_at")
  private Instant finishedAt;

  protected Execution() {
  }

  public void selectBranch(Branch branch) {
    this.branch = branch;
  }

  public void finish(ExecutionStatus status, String message) {
    this.status = status;
    this.message = truncate(message);
    this.finishedAt = Instant.now();
  }

  public static String truncate(String message) {
    return message == null || message.length() <= MAX_MESSAGE ? message : message.substring(0, MAX_MESSAGE);
  }

  public UUID getId() {
    return id;
  }

  public Map<String, String> getTriggerData() {
    return triggerData;
  }

  public ExecutionStatus getStatus() {
    return status;
  }

  public Branch getBranch() {
    return branch;
  }

  public String getMessage() {
    return message;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getStartedAt() {
    return startedAt;
  }

  public Instant getFinishedAt() {
    return finishedAt;
  }
}
