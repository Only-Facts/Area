package com.area.workflow.persistence;

import com.area.workflow.domain.Workflow;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WorkflowRepository extends JpaRepository<Workflow, UUID> {
  List<Workflow> findByOwnerIdOrderByCreatedAtDescIdDesc(UUID ownerId);

  Optional<Workflow> findByIdAndOwnerId(UUID id, UUID ownerId);

  Optional<Workflow> findByIdAndEnabledTrue(UUID id);

  @Query("select w.id from Workflow w where w.enabled = true order by w.createdAt")
  List<UUID> findEnabledIds();

  @Modifying
  @Query(value = """
    update workflows set poll_lease_until = :until
    where id = :id and enabled and (poll_lease_until is null or poll_lease_until < :now)
    """, nativeQuery = true)
  int claimPoll(@Param("id") UUID id, @Param("now") Instant now, @Param("until") Instant until);

  @Modifying
  @Query(value = "update workflows set poll_lease_until = null where id = :id", nativeQuery = true)
  void releasePoll(@Param("id") UUID id);

  @Modifying
  @Query("""
    update Workflow w
    set w.triggerState = :state, w.lastError = :error,
      w.lastTriggeredAt = case when :triggered = true then :now else w.lastTriggeredAt end
    where w.id = :id and w.updatedAt = :version
    """)
  int recordPoll(
    @Param("id") UUID id, @Param("version") Instant version, @Param("state") String state,
    @Param("error") String error, @Param("triggered") boolean triggered, @Param("now") Instant now
  );
}
