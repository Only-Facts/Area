package com.area.workflow.domain;

import com.area.workflow.persistence.ConditionConverter;
import com.area.workflow.persistence.StepConverter;
import com.area.workflow.persistence.StepListConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "workflows")
public class Workflow {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "owner_id", nullable = false)
  private UUID ownerId;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false)
  private boolean enabled;

  @Convert(converter = StepConverter.class)
  @Column(nullable = false)
  private Step action;

  @Convert(converter = StepListConverter.class)
  @Column(nullable = false)
  private List<Step> reactions;

  @Convert(converter = ConditionConverter.class)
  @Column(name = "branch_condition")
  private Condition condition;

  @Column(name = "trigger_state")
  private String triggerState;

  @Column(name = "last_error")
  private String lastError;

  @Column(name = "last_triggered_at")
  private Instant lastTriggeredAt;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  protected Workflow() {
  }

  public Workflow(UUID ownerId, String name, boolean enabled, WorkflowDefinition definition) {
    this.ownerId = ownerId;
    this.createdAt = now();
    update(name, enabled, definition);
  }

  public void update(String name, boolean enabled, WorkflowDefinition definition) {
    this.name = name;
    this.action = definition.action();
    this.reactions = definition.reactions();
    this.condition = definition.condition();
    changeEnabled(enabled);
  }

  public void changeEnabled(boolean enabled) {
    this.enabled = enabled;
    this.triggerState = null;
    this.lastError = null;
    this.updatedAt = now();
  }

  private static Instant now() {
    return Instant.now().truncatedTo(ChronoUnit.MICROS);
  }

  public WorkflowDefinition definition() {
    return new WorkflowDefinition(action, reactions, condition);
  }

  public UUID getId() {
    return id;
  }

  public UUID getOwnerId() {
    return ownerId;
  }

  public String getName() {
    return name;
  }

  public boolean isEnabled() {
    return enabled;
  }

  public Step getAction() {
    return action;
  }

  public String getTriggerState() {
    return triggerState;
  }

  public String getLastError() {
    return lastError;
  }

  public Instant getLastTriggeredAt() {
    return lastTriggeredAt;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }
}
