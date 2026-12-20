package com.area.execution;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.area.execution.application.ExecutionService;
import com.area.execution.domain.Execution;
import com.area.execution.domain.ExecutionStatus;
import com.area.execution.domain.ReactionResult;
import com.area.execution.domain.ReactionStatus;
import com.area.execution.persistence.ExecutionRepository;
import com.area.execution.persistence.ReactionResultRepository;
import com.area.integration.domain.TriggerEvent;
import com.area.support.FakeProviders;
import com.area.support.PostgresIntegrationTest;
import com.area.workflow.application.WorkflowService;
import com.area.workflow.domain.Condition;
import com.area.workflow.domain.ConditionOperator;
import com.area.workflow.domain.Step;
import com.area.workflow.domain.Workflow;
import com.area.workflow.domain.WorkflowDefinition;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.support.TransactionTemplate;

class ExecutionIntegrationTest extends PostgresIntegrationTest {
  private static final Step TRIGGER = new Step(null, "test", "event", Map.of("value", "x"));

  @Autowired
  ExecutionService executionService;
  @Autowired
  WorkflowService workflows;
  @Autowired
  ExecutionRepository executions;
  @Autowired
  ReactionResultRepository reactionResults;
  @Autowired
  TransactionTemplate transactions;
  @Autowired
  FakeProviders.Fake fake;

  @BeforeEach
  void reset() {
    fake.reset();
  }

  @Test
  void linearWorkflowRunsReactionsInOrderWithTriggerAndStepOutputs() throws Exception {
    var workflow = create(new WorkflowDefinition(TRIGGER,
      List.of(record("first", "got {{title}}"), record("second", "after {{first.id}}")), null));
    fake.pending.add(event("issue:1", "Bug"));

    executionService.pollEnabledWorkflows();

    assertEquals(List.of("got Bug -> owner@example.com", "after result-1 -> owner@example.com"), fake.messages);
    mvc.perform(get("/api/v1/workflows/" + workflow.getId() + "/executions").header("Authorization", token))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.length()").value(1))
      .andExpect(jsonPath("$[0].status").value("SUCCEEDED"))
      .andExpect(jsonPath("$[0].branch").doesNotExist())
      .andExpect(jsonPath("$[0].trigger.title").value("Bug"))
      .andExpect(jsonPath("$[0].reactions[1].stepId").value("second"))
      .andExpect(jsonPath("$[0].reactions[1].status").value("SUCCEEDED"));
  }

  @Test
  void conditionRunsTheTrueBranchAfterSequentialReactions() throws Exception {
    var workflow = create(urgentWorkflow());
    fake.pending.add(event("issue:2", "URGENT: database down"));

    executionService.pollEnabledWorkflows();

    assertEquals(List.of("notify URGENT: database down -> owner@example.com",
      "escalate URGENT: database down -> owner@example.com"), fake.messages);
    mvc.perform(get("/api/v1/workflows/" + workflow.getId() + "/executions").header("Authorization", token))
      .andExpect(jsonPath("$[0].branch").value("TRUE"))
      .andExpect(jsonPath("$[0].reactions.length()").value(2))
      .andExpect(jsonPath("$[0].reactions[1].stepId").value("escalate"));
  }

  @Test
  void conditionRunsTheFalseBranch() throws Exception {
    var workflow = create(urgentWorkflow());
    fake.pending.add(event("issue:3", "Typo in docs"));

    executionService.pollEnabledWorkflows();

    assertEquals(List.of("notify Typo in docs -> owner@example.com", "follow up result-1 -> owner@example.com"),
      fake.messages);
    mvc.perform(get("/api/v1/workflows/" + workflow.getId() + "/executions").header("Authorization", token))
      .andExpect(jsonPath("$[0].branch").value("FALSE"))
      .andExpect(jsonPath("$[0].reactions[1].stepId").value("standard"));
  }

  @Test
  void missingRuntimeValuesAreHandledDeterministically() {
    var exists = new Condition("{{count}}", ConditionOperator.EXISTS, "",
      List.of(record("present", "present")), List.of(record("absent", "absent")));
    var greater = new Condition("{{count}}", ConditionOperator.GREATER_THAN, "5",
      List.of(record("big", "big")), List.of(record("small", "small")));
    var existsWorkflow = create(new WorkflowDefinition(TRIGGER, List.of(), exists));
    var greaterWorkflow = create(new WorkflowDefinition(TRIGGER, List.of(), greater));
    fake.pending.add(new TriggerEvent("e:1", Map.of("title", "no count")));

    executionService.pollEnabledWorkflows();

    assertEquals(List.of("absent -> owner@example.com"), fake.messages);
    var failed = history(greaterWorkflow);
    assertEquals(ExecutionStatus.FAILED, failed.getFirst().getStatus());
    assertEquals("Condition: Missing value for {{count}}", failed.getFirst().getMessage());
    var branched = history(existsWorkflow);
    assertEquals("FALSE", branched.getFirst().getBranch().name());
  }

  @Test
  void duplicateEventsAreProcessedOnce() {
    var workflow = create(new WorkflowDefinition(TRIGGER, List.of(record("only", "hello {{title}}")), null));
    fake.pending.add(event("issue:4", "Same"));

    executionService.pollEnabledWorkflows();
    executionService.pollEnabledWorkflows();
    executionService.process(workflow.getId());

    assertEquals(1, fake.messages.size());
    assertEquals(1, history(workflow)
      .size());
  }

  @Test
  void concurrentProcessingOfTheSameWorkflowRunsReactionsOnce() throws Exception {
    var workflow = create(new WorkflowDefinition(TRIGGER, List.of(record("only", "once")), null));
    fake.pending.add(event("issue:5", "Race"));
    fake.reactionGate = new CountDownLatch(1);
    var executor = Executors.newSingleThreadExecutor();
    try {
      var first = executor.submit(() -> executionService.process(workflow.getId()));
      awaitRunning(workflow);
      executionService.process(workflow.getId());
      fake.reactionGate.countDown();
      first.get(10, TimeUnit.SECONDS);
    } finally {
      executor.shutdownNow();
    }
    assertEquals(List.of("once -> owner@example.com"), fake.messages);
  }

  @Test
  void disabledWorkflowsAreNotPolledAndPendingRunsAreCancelled() {
    var workflow = create(new WorkflowDefinition(TRIGGER, List.of(record("only", "never")), null));
    transactions.executeWithoutResult(status -> executions.insertPending(workflow.getId(), owner.getId(), "issue:6",
      "{\"title\":\"queued\"}", Instant.now()));
    workflows.changeEnabled(owner.getId(), workflow.getId(), false);
    fake.pending.add(event("issue:7", "Ignored"));

    executionService.pollEnabledWorkflows();
    executionService.process(workflow.getId());

    assertTrue(fake.messages.isEmpty());
    var history = history(workflow);
    assertEquals(1, history.size());
    assertEquals(ExecutionStatus.CANCELLED, history.getFirst().getStatus());
  }

  @Test
  void failedReactionStopsTheSequenceAndIsReported() throws Exception {
    var workflow = create(new WorkflowDefinition(TRIGGER,
      List.of(record("broken", "fail"), record("after", "never")), null));
    fake.pending.add(event("issue:8", "Boom"));

    executionService.pollEnabledWorkflows();

    assertTrue(fake.messages.isEmpty());
    mvc.perform(get("/api/v1/workflows/" + workflow.getId() + "/executions").header("Authorization", token))
      .andExpect(jsonPath("$[0].status").value("FAILED"))
      .andExpect(jsonPath("$[0].message").value("test.record: refused"))
      .andExpect(jsonPath("$[0].reactions.length()").value(1))
      .andExpect(jsonPath("$[0].reactions[0].status").value("FAILED"));
  }

  @Test
  void reactionsWithoutResponseAreMarkedUnknown() {
    var workflow = create(new WorkflowDefinition(TRIGGER, List.of(record("slow", "timeout")), null));
    fake.pending.add(event("issue:9", "Slow"));

    executionService.pollEnabledWorkflows();

    var execution = history(workflow)
      .getFirst();
    assertEquals(ExecutionStatus.FAILED, execution.getStatus());
    var result = reactionResults.findByExecutionIdInOrderByPosition(List.of(execution.getId())).getFirst();
    assertEquals(ReactionStatus.UNKNOWN, result.getStatus());
  }

  @Test
  void interruptedExecutionsAreFailedWithoutRetryingSideEffects() {
    var workflow = create(new WorkflowDefinition(TRIGGER, List.of(record("only", "never")), null));
    var execution = transactions.execute(status -> {
      executions.insertPending(workflow.getId(), owner.getId(), "issue:10", "{\"title\":\"crash\"}", Instant.now());
      var pending = executions.findByWorkflowIdAndStatusOrderByCreatedAt(workflow.getId(), ExecutionStatus.PENDING)
        .getFirst();
      executions.claim(pending.getId(), Instant.now());
      reactionResults.save(new ReactionResult(pending.getId(), 0, "only", "test", "record"));
      return pending;
    });
    assertNotNull(execution);

    executionService.pollEnabledWorkflows();

    assertTrue(fake.messages.isEmpty());
    var recovered = executions.findById(execution.getId()).orElseThrow();
    assertEquals(ExecutionStatus.FAILED, recovered.getStatus());
    var result = reactionResults.findByExecutionIdInOrderByPosition(List.of(execution.getId())).getFirst();
    assertEquals(ReactionStatus.UNKNOWN, result.getStatus());
  }

  @Test
  void historyIsOwnedAndStalePollStateIsDiscarded() throws Exception {
    var workflow = create(new WorkflowDefinition(TRIGGER, List.of(record("only", "m")), null));
    workflows.changeEnabled(owner.getId(), workflow.getId(), false);

    assertFalse(workflows.recordPoll(workflow, "stale", null, false));
    mvc.perform(get("/api/v1/workflows/" + workflow.getId() + "/executions")
      .header("Authorization", bearer(createUser("other@example.com"))))
      .andExpect(status().isNotFound());
  }

  private void awaitRunning(Workflow workflow) throws InterruptedException {
    long deadline = System.nanoTime() + Duration.ofSeconds(10).toNanos();
    while (System.nanoTime() < deadline) {
      var history = history(workflow);
      if (!history.isEmpty() && history.getFirst().getStatus() == ExecutionStatus.RUNNING) {
        return;
      }
      Thread.sleep(20);
    }
    throw new AssertionError("Execution never started");
  }

  private List<Execution> history(Workflow workflow) {
    return executions.findTop50ByWorkflowIdAndOwnerIdOrderByCreatedAtDesc(workflow.getId(), owner.getId());
  }

  private Workflow create(WorkflowDefinition definition) {
    return workflows.create(owner.getId(), "Workflow", true, definition);
  }

  private static WorkflowDefinition urgentWorkflow() {
    var condition = new Condition("{{title}}", ConditionOperator.CONTAINS, "URGENT",
      List.of(record("escalate", "escalate {{title}}")), List.of(record("standard", "follow up {{notify.id}}")));
    return new WorkflowDefinition(TRIGGER, List.of(record("notify", "notify {{title}}")), condition);
  }

  private static Step record(String id, String message) {
    return new Step(id, "test", "record", Map.of("message", message));
  }

  private static TriggerEvent event(String key, String title) {
    return new TriggerEvent(key, Map.of("title", title));
  }
}
