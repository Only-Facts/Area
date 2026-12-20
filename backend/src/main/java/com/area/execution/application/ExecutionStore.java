package com.area.execution.application;

import com.area.execution.domain.Branch;
import com.area.execution.domain.Execution;
import com.area.execution.domain.ExecutionStatus;
import com.area.execution.domain.ReactionResult;
import com.area.execution.domain.ReactionStatus;
import com.area.execution.persistence.ExecutionRepository;
import com.area.execution.persistence.ReactionResultRepository;
import com.area.integration.domain.PollResult;
import com.area.integration.domain.TriggerEvent;
import com.area.workflow.application.WorkflowService;
import com.area.workflow.domain.Step;
import com.area.workflow.domain.Workflow;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Component
class ExecutionStore {
  private static final JsonMapper JSON = JsonMapper.builder().build();
  private final ExecutionRepository executions;
  private final ReactionResultRepository reactions;
  private final WorkflowService workflows;

  ExecutionStore(ExecutionRepository executions, ReactionResultRepository reactions, WorkflowService workflows) {
    this.executions = executions;
    this.reactions = reactions;
    this.workflows = workflows;
  }

  @Transactional
  public void recordEvents(Workflow workflow, PollResult result) {
    if (!workflows.recordPoll(workflow, result.state(), null, !result.events().isEmpty())) {
      return;
    }
    Instant now = Instant.now();
    for (TriggerEvent event : result.events()) {
      executions.insertPending(workflow.getId(), workflow.getOwnerId(), event.key(),
        JSON.writeValueAsString(event.data()), now);
    }
  }

  @Transactional(readOnly = true)
  public List<Execution> pending(UUID workflowId) {
    return executions.findByWorkflowIdAndStatusOrderByCreatedAt(workflowId, ExecutionStatus.PENDING);
  }

  @Transactional
  public boolean claim(UUID executionId) {
    return executions.claim(executionId, Instant.now()) == 1;
  }

  @Transactional
  public UUID startReaction(UUID executionId, int position, Step step) {
    var result = new ReactionResult(executionId, position, step.id(), step.service(), step.operation());
    return reactions.saveAndFlush(result).getId();
  }

  @Transactional
  public void finishReaction(UUID resultId, ReactionStatus status, String message) {
    reactions.findById(resultId).orElseThrow().finish(status, message);
  }

  @Transactional
  public void selectBranch(UUID executionId, Branch branch) {
    executions.findById(executionId).orElseThrow().selectBranch(branch);
  }

  @Transactional
  public void finish(UUID executionId, ExecutionStatus status, String message) {
    executions.findById(executionId).orElseThrow().finish(status, message);
  }

  @Transactional
  public void recoverInterrupted() {
    Instant now = Instant.now();
    executions.cancelPendingOfDisabledWorkflows(now);
    executions.markInterruptedReactionsUnknown(now);
    executions.failInterruptedExecutions(now);
  }
}
