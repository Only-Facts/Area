package com.area.workflow.application;

import com.area.workflow.domain.Workflow;
import com.area.workflow.domain.WorkflowDefinition;
import com.area.workflow.domain.exception.WorkflowNotFoundException;
import com.area.workflow.persistence.WorkflowRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkflowService {
  private final WorkflowRepository workflows;
  private final WorkflowValidator validator;

  public WorkflowService(WorkflowRepository workflows, WorkflowValidator validator) {
    this.workflows = workflows;
    this.validator = validator;
  }

  @Transactional(readOnly = true)
  public List<Workflow> list(UUID ownerId) {
    return workflows.findByOwnerIdOrderByCreatedAtDescIdDesc(ownerId);
  }

  @Transactional(readOnly = true)
  public Workflow get(UUID ownerId, UUID id) {
    return workflows.findByIdAndOwnerId(id, ownerId).orElseThrow(WorkflowNotFoundException::new);
  }

  @Transactional
  public Workflow create(UUID ownerId, String name, boolean enabled, WorkflowDefinition definition) {
    return workflows.save(new Workflow(ownerId, name.trim(), enabled, validator.validate(ownerId, definition)));
  }

  @Transactional
  public Workflow update(UUID ownerId, UUID id, String name, boolean enabled, WorkflowDefinition definition) {
    Workflow workflow = get(ownerId, id);
    workflow.update(name.trim(), enabled, validator.validate(ownerId, definition));
    return workflow;
  }

  @Transactional
  public Workflow changeEnabled(UUID ownerId, UUID id, boolean enabled) {
    Workflow workflow = get(ownerId, id);
    if (workflow.isEnabled() != enabled) {
      workflow.changeEnabled(enabled);
    }
    return workflow;
  }

  @Transactional
  public void delete(UUID ownerId, UUID id) {
    workflows.delete(get(ownerId, id));
  }

  @Transactional(readOnly = true)
  public List<UUID> enabledIds() {
    return workflows.findEnabledIds();
  }

  @Transactional(readOnly = true)
  public Optional<Workflow> findEnabled(UUID id) {
    return workflows.findByIdAndEnabledTrue(id);
  }

  @Transactional
  public boolean claimPoll(UUID id, Duration lease) {
    Instant now = Instant.now();
    return workflows.claimPoll(id, now, now.plus(lease)) == 1;
  }

  @Transactional
  public void releasePoll(UUID id) {
    workflows.releasePoll(id);
  }

  @Transactional
  public boolean recordPoll(Workflow workflow, String state, String error, boolean triggered) {
    return workflows.recordPoll(workflow.getId(), workflow.getUpdatedAt(), state, error, triggered, Instant.now()) == 1;
  }
}
