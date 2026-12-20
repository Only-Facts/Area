package com.area.execution.persistence;

import com.area.execution.domain.Execution;
import com.area.execution.domain.ExecutionStatus;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExecutionRepository extends JpaRepository<Execution, UUID> {
  List<Execution> findTop50ByWorkflowIdAndOwnerIdOrderByCreatedAtDesc(UUID workflowId, UUID ownerId);

  List<Execution> findByWorkflowIdAndStatusOrderByCreatedAt(UUID workflowId, ExecutionStatus status);

  @Modifying
  @Query(value = """
    insert into executions (id, workflow_id, owner_id, event_key, trigger_data, status, created_at)
    values (gen_random_uuid(), :workflowId, :ownerId, :eventKey, :triggerData, 'PENDING', :now)
    on conflict (workflow_id, event_key) do nothing
    """, nativeQuery = true)
  int insertPending(
    @Param("workflowId") UUID workflowId, @Param("ownerId") UUID ownerId,
    @Param("eventKey") String eventKey, @Param("triggerData") String triggerData, @Param("now") Instant now
  );

  @Modifying
  @Query(value = """
    update executions set status = 'RUNNING', started_at = :now
    where id = :id and status = 'PENDING'
      and exists (select 1 from workflows w where w.id = executions.workflow_id and w.enabled)
    """, nativeQuery = true)
  int claim(@Param("id") UUID id, @Param("now") Instant now);

  @Modifying
  @Query(value = """
    update executions set status = 'CANCELLED', message = 'Workflow disabled before the run started',
      finished_at = :now
    where status = 'PENDING'
      and not exists (select 1 from workflows w where w.id = executions.workflow_id and w.enabled)
    """, nativeQuery = true)
  int cancelPendingOfDisabledWorkflows(@Param("now") Instant now);

  @Modifying
  @Query(value = """
    update reaction_results set status = 'UNKNOWN', finished_at = :now,
      message = 'Interrupted while running; the outcome is unknown and it was not retried'
    where status = 'STARTED' and execution_id in (
      select e.id from executions e join workflows w on w.id = e.workflow_id
      where e.status = 'RUNNING' and (w.poll_lease_until is null or w.poll_lease_until < :now))
    """, nativeQuery = true)
  int markInterruptedReactionsUnknown(@Param("now") Instant now);

  @Modifying
  @Query(value = """
    update executions set status = 'FAILED', finished_at = :now,
      message = 'Interrupted before completion; unfinished reactions were not retried'
    where status = 'RUNNING' and workflow_id in (
      select w.id from workflows w where w.poll_lease_until is null or w.poll_lease_until < :now)
    """, nativeQuery = true)
  int failInterruptedExecutions(@Param("now") Instant now);
}
