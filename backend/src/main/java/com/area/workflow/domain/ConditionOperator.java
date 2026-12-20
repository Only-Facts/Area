package com.area.workflow.domain;

public enum ConditionOperator {
  EQUALS,
  NOT_EQUALS,
  CONTAINS,
  GREATER_THAN,
  LESS_THAN,
  EXISTS;

  public boolean isNumeric() {
    return this == GREATER_THAN || this == LESS_THAN;
  }
}
