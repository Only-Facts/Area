package com.area.execution.application;

import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component("scheduler")
class SchedulerHealthIndicator implements HealthIndicator {
  private final ExecutionService executions;
  private final Duration tolerance;
  private final Instant startedAt = Instant.now();

  SchedulerHealthIndicator(
    ExecutionService executions,
    @Value("${area.poll-interval}") Duration pollInterval,
    @Value("${area.poll-lease}") Duration pollLease
  ) {
    this.executions = executions;
    this.tolerance = pollInterval.multipliedBy(3).plus(pollLease);
  }

  @Override
  public Health health() {
    var lastCycle = executions.lastCycleCompletedAt();
    if (Instant.now().isAfter(lastCycle.orElse(startedAt).plus(tolerance))) {
      return Health.down().build();
    }
    return lastCycle.isPresent() ? Health.up().build() : Health.unknown().build();
  }
}
