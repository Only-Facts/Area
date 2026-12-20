package com.area.execution.persistence;

import com.area.execution.domain.ReactionResult;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReactionResultRepository extends JpaRepository<ReactionResult, UUID> {
  List<ReactionResult> findByExecutionIdInOrderByPosition(Collection<UUID> executionIds);
}
