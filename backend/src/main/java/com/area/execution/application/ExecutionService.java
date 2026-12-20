package com.area.execution.application;

import com.area.catalogue.application.ServiceCatalogue;
import com.area.catalogue.domain.StepKind;
import com.area.catalogue.domain.exception.InvalidStepException;
import com.area.connection.application.ConnectionService;
import com.area.execution.domain.Branch;
import com.area.execution.domain.Execution;
import com.area.execution.domain.ExecutionStatus;
import com.area.execution.domain.ReactionResult;
import com.area.execution.domain.ReactionStatus;
import com.area.execution.domain.exception.ReactionFailedException;
import com.area.execution.persistence.ExecutionRepository;
import com.area.execution.persistence.ReactionResultRepository;
import com.area.identity.application.UserService;
import com.area.integration.domain.ReactionContext;
import com.area.integration.domain.ServiceDefinition;
import com.area.integration.domain.ServiceProvider;
import com.area.integration.domain.exception.IntegrationException;
import com.area.workflow.application.WorkflowService;
import com.area.workflow.domain.Step;
import com.area.workflow.domain.Template;
import com.area.workflow.domain.Workflow;
import com.area.workflow.domain.exception.UnresolvedValueException;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExecutionService {
  private static final Logger LOG = LoggerFactory.getLogger(ExecutionService.class);
  private final WorkflowService workflows;
  private final ServiceCatalogue catalogue;
  private final ConnectionService connections;
  private final UserService users;
  private final ExecutionStore store;
  private final ExecutionRepository executions;
  private final ReactionResultRepository reactionResults;
  private final Duration pollLease;
  private volatile Instant lastCycleCompletedAt;

  public ExecutionService(
    WorkflowService workflows,
    ServiceCatalogue catalogue,
    ConnectionService connections,
    UserService users,
    ExecutionStore store,
    ExecutionRepository executions,
    ReactionResultRepository reactionResults,
    @Value("${area.poll-lease}") Duration pollLease
  ) {
    this.workflows = workflows;
    this.catalogue = catalogue;
    this.connections = connections;
    this.users = users;
    this.store = store;
    this.executions = executions;
    this.reactionResults = reactionResults;
    this.pollLease = pollLease;
  }

  @Transactional(readOnly = true)
  public List<ExecutionDetails> history(UUID ownerId, UUID workflowId) {
    workflows.get(ownerId, workflowId);
    var recent = executions.findTop50ByWorkflowIdAndOwnerIdOrderByCreatedAtDesc(workflowId, ownerId);
    var results = reactionResults.findByExecutionIdInOrderByPosition(recent.stream().map(Execution::getId).toList())
      .stream().collect(Collectors.groupingBy(ReactionResult::getExecutionId));
    return recent.stream()
      .map(execution -> new ExecutionDetails(execution, results.getOrDefault(execution.getId(), List.of())))
      .toList();
  }

  public Optional<Instant> lastCycleCompletedAt() {
    return Optional.ofNullable(lastCycleCompletedAt);
  }

  @Scheduled(fixedDelayString = "${area.poll-interval}", initialDelayString = "${area.poll-interval}")
  public void pollEnabledWorkflows() {
    store.recoverInterrupted();
    workflows.enabledIds().forEach(this::process);
    lastCycleCompletedAt = Instant.now();
  }

  public void process(UUID workflowId) {
    if (!workflows.claimPoll(workflowId, pollLease)) {
      return;
    }
    try {
      workflows.findEnabled(workflowId).ifPresent(workflow -> {
        pollTrigger(workflow);
        runPending(workflow);
      });
    } finally {
      workflows.releasePoll(workflowId);
    }
  }

  private void pollTrigger(Workflow workflow) {
    Step action = workflow.getAction();
    try {
      ServiceProvider provider = provider(action.service());
      String credential = credential(workflow.getOwnerId(), provider.definition());
      store.recordEvents(workflow, provider.poll(action.operation(), action.params(), workflow.getTriggerState(),
        credential));
    } catch (IntegrationException exception) {
      workflows.recordPoll(workflow, workflow.getTriggerState(), exception.getMessage(), false);
    } catch (RuntimeException exception) {
      LOG.warn("Workflow {} trigger failed", workflow.getId(), exception);
      workflows.recordPoll(workflow, workflow.getTriggerState(), "Unexpected error while checking the trigger", false);
    }
  }

  private void runPending(Workflow workflow) {
    for (Execution execution : store.pending(workflow.getId())) {
      if (store.claim(execution.getId())) {
        run(workflow, execution);
      }
    }
  }

  private void run(Workflow workflow, Execution execution) {
    var definition = workflow.definition();
    var run = new Run(execution.getId(), workflow.getOwnerId(), users.get(workflow.getOwnerId()).getEmail(),
      new HashMap<>(execution.getTriggerData()));
    try {
      definition.reactions().forEach(step -> runReaction(run, step));
      var condition = definition.condition();
      if (condition != null) {
        boolean result = condition.matches(run.values);
        store.selectBranch(execution.getId(), result ? Branch.TRUE : Branch.FALSE);
        condition.branch(result).forEach(step -> runReaction(run, step));
      }
      store.finish(execution.getId(), ExecutionStatus.SUCCEEDED, null);
    } catch (ReactionFailedException exception) {
      store.finish(execution.getId(), ExecutionStatus.FAILED, exception.getMessage());
    } catch (UnresolvedValueException exception) {
      store.finish(execution.getId(), ExecutionStatus.FAILED, "Condition: " + exception.getMessage());
    } catch (RuntimeException exception) {
      LOG.warn("Workflow {} execution {} failed", workflow.getId(), execution.getId(), exception);
      store.finish(execution.getId(), ExecutionStatus.FAILED, "Unexpected error");
    }
  }

  private void runReaction(Run run, Step step) {
    UUID resultId = store.startReaction(run.executionId, run.position++, step);
    try {
      Map<String, String> params = new HashMap<>();
      step.params().forEach((name, value) -> params.put(name, Template.render(value, run.values)));
      catalogue.validateResolved(step.service(), step.operation(), params);
      ServiceProvider provider = provider(step.service());
      String credential = credential(run.ownerId, provider.definition());
      var outputs = provider.react(step.operation(), params, new ReactionContext(run.email, credential));
      catalogue.operation(StepKind.REACTION, step.service(), step.operation()).variables().stream()
        .filter(outputs::containsKey)
        .forEach(variable -> run.values.put(step.id() + "." + variable, outputs.get(variable)));
      store.finishReaction(resultId, ReactionStatus.SUCCEEDED, null);
    } catch (IntegrationException exception) {
      var status = exception.isOutcomeUnknown() ? ReactionStatus.UNKNOWN : ReactionStatus.FAILED;
      throw fail(resultId, status, step, exception.getMessage());
    } catch (InvalidStepException | UnresolvedValueException exception) {
      throw fail(resultId, ReactionStatus.FAILED, step, exception.getMessage());
    } catch (RuntimeException exception) {
      LOG.warn("Reaction {} of execution {} failed", step.label(), run.executionId, exception);
      throw fail(resultId, ReactionStatus.FAILED, step, "unexpected error");
    }
  }

  private ReactionFailedException fail(UUID resultId, ReactionStatus status, Step step, String message) {
    store.finishReaction(resultId, status, message);
    return new ReactionFailedException(step.label() + ": " + message);
  }

  private ServiceProvider provider(String service) {
    return catalogue.provider(service).orElseThrow(() -> new IntegrationException(service + " is no longer available"));
  }

  private String credential(UUID ownerId, ServiceDefinition definition) {
    if (!definition.requiresConnection()) {
      return null;
    }
    return connections.credential(ownerId, definition.name())
      .orElseThrow(() -> new IntegrationException("Connect " + definition.displayName() + " to run this workflow"));
  }

  private static final class Run {
    private final UUID executionId;
    private final UUID ownerId;
    private final String email;
    private final Map<String, String> values;
    private int position;

    private Run(UUID executionId, UUID ownerId, String email, Map<String, String> values) {
      this.executionId = executionId;
      this.ownerId = ownerId;
      this.email = email;
      this.values = values;
    }
  }
}
