import type { Condition, Execution, Step, Workflow } from './types/api'

const operatorLabels: Record<Condition['operator'], string> = {
  EQUALS: 'equals',
  NOT_EQUALS: 'does not equal',
  CONTAINS: 'contains',
  GREATER_THAN: 'is greater than',
  LESS_THAN: 'is less than',
  EXISTS: 'exists',
}

export function stepLabel(step: Step) {
  return `${step.service} · ${step.operation.replaceAll('_', ' ')}`
}

export function conditionLabel(condition: Condition) {
  const operator = operatorLabels[condition.operator]
  return condition.operator === 'EXISTS'
    ? `${condition.left} ${operator}`
    : `${condition.left} ${operator} “${condition.right}”`
}

export function flowSummary(workflow: Workflow) {
  const services = [workflow.action, ...workflow.reactions].map((step) => step.service)
  const summary = services.join(' → ')
  return workflow.condition ? `${summary} → if ${conditionLabel(workflow.condition)}` : summary
}

export function triggerLabel(execution: Execution) {
  return execution.trigger.title ?? Object.values(execution.trigger)[0] ?? 'Trigger event'
}
