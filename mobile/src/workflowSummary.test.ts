import { describe, expect, it } from 'vitest'
import type { Condition, Execution, Workflow } from './types/api'
import { conditionLabel, flowSummary, triggerLabel } from './workflowSummary'

const condition: Condition = {
  left: '{{title}}',
  operator: 'CONTAINS',
  right: 'URGENT',
  whenTrue: [{ id: 'email1', service: 'email', operation: 'send_email', params: {} }],
  whenFalse: [{ id: 'discord2', service: 'discord', operation: 'send_message', params: {} }],
}

const workflow: Workflow = {
  id: '1',
  name: 'Triage',
  enabled: true,
  action: { service: 'github', operation: 'new_issue', params: {} },
  reactions: [{ id: 'discord1', service: 'discord', operation: 'send_message', params: {} }],
  condition,
  lastError: null,
  lastTriggeredAt: null,
}

describe('workflow summary', () => {
  it('describes the execution order including the condition', () => {
    expect(flowSummary(workflow)).toBe('github → discord → if {{title}} contains “URGENT”')
    expect(conditionLabel({ ...condition, operator: 'EXISTS', right: '' })).toBe('{{title}} exists')
  })

  it('labels executions by their trigger data', () => {
    const execution: Execution = {
      id: 'e1',
      status: 'SUCCEEDED',
      branch: 'TRUE',
      message: null,
      trigger: { title: 'URGENT: down' },
      reactions: [],
      createdAt: '2026-12-20T10:00:00Z',
    }
    expect(triggerLabel(execution)).toBe('URGENT: down')
    expect(triggerLabel({ ...execution, trigger: {} })).toBe('Trigger event')
  })
})
