import { describe, expect, it } from 'vitest'
import type { Condition, Service, Step } from '../../types/api'
import { availableVariables, firstProblem, layoutWorkflow, nextStepId, referenceOf, type Draft } from './definition'

const services: Service[] = [
  {
    name: 'github',
    displayName: 'GitHub',
    description: '',
    credentialLabel: 'Token',
    actions: [
      {
        name: 'new_issue',
        description: 'New issue',
        fields: [
          {
            name: 'repository',
            label: 'Repository',
            type: 'TEXT',
            required: true,
            pattern: null,
            min: null,
            max: null,
          },
        ],
        variables: ['title', 'url'],
      },
    ],
    reactions: [{ name: 'create_issue', description: 'Open an issue', fields: [], variables: ['number', 'url'] }],
  },
  {
    name: 'discord',
    displayName: 'Discord',
    description: '',
    credentialLabel: 'Webhook',
    actions: [],
    reactions: [
      {
        name: 'send_message',
        description: 'Send',
        fields: [
          { name: 'content', label: 'Message', type: 'TEXTAREA', required: true, pattern: null, min: null, max: null },
        ],
        variables: [],
      },
    ],
  },
]

const step = (id: string, service: string, operation: string, params: Record<string, string> = {}): Step => ({
  id,
  service,
  operation,
  params,
})

const condition: Condition = {
  left: '{{title}}',
  operator: 'CONTAINS',
  right: 'URGENT',
  whenTrue: [step('github2', 'github', 'create_issue')],
  whenFalse: [step('discord2', 'discord', 'send_message', { content: 'y' })],
}

const draft: Draft = {
  action: step('', 'github', 'new_issue', { repository: 'octo/app' }),
  reactions: [step('github1', 'github', 'create_issue'), step('discord1', 'discord', 'send_message', { content: 'x' })],
  condition,
}

describe('availableVariables', () => {
  it('exposes the trigger and only earlier steps of the same path', () => {
    const references = (target: Parameters<typeof availableVariables>[2]) =>
      availableVariables(services, draft, target).map((variable) => variable.reference)

    expect(references({ kind: 'reaction', section: 'reactions', index: 0 })).toEqual(['title', 'url'])
    expect(references({ kind: 'reaction', section: 'reactions', index: 1 })).toEqual([
      'title',
      'url',
      'github1.number',
      'github1.url',
    ])
    expect(references({ kind: 'condition' })).toEqual(['title', 'url', 'github1.number', 'github1.url'])
    expect(references({ kind: 'reaction', section: 'whenFalse', index: 0 })).not.toContain('github2.url')
  })
})

describe('firstProblem', () => {
  it('accepts a complete conditional workflow', () => {
    expect(firstProblem(services, draft)).toBeNull()
  })

  it('points to the incomplete step or condition', () => {
    const missingContent = { ...draft, reactions: [step('discord1', 'discord', 'send_message')] }
    expect(firstProblem(services, missingContent)?.selection).toEqual({
      kind: 'reaction',
      section: 'reactions',
      index: 0,
    })
    const emptyBranch = { ...draft, condition: { ...condition, whenFalse: [] } }
    expect(firstProblem(services, emptyBranch)?.message).toBe('editor.branchEmpty')
    const noValue = { ...draft, condition: { ...condition, right: ' ' } }
    expect(firstProblem(services, noValue)?.message).toBe('editor.conditionIncomplete')
  })
})

describe('layoutWorkflow', () => {
  it('chains the steps in execution order and splits the branches', () => {
    const { nodes, edges } = layoutWorkflow(draft)
    expect(edges.map((edge) => `${edge.source}>${edge.target}${edge.branch ? `:${edge.branch}` : ''}`)).toEqual([
      'trigger>reactions-0',
      'reactions-0>reactions-1',
      'reactions-1>condition',
      'condition>whenTrue-0:true',
      'condition>whenFalse-0:false',
    ])
    const position = (id: string) => nodes.find((node) => node.id === id) ?? { x: Number.NaN, y: Number.NaN }
    expect(position('whenTrue-0').y).toBeLessThan(0)
    expect(position('whenFalse-0').y).toBeGreaterThan(0)
    expect(position('condition').x).toBeGreaterThan(position('reactions-1').x)
  })
})

describe('helpers', () => {
  it('creates unique step ids and parses single references', () => {
    expect(nextStepId(draft, 'github')).toBe('github3')
    expect(nextStepId(draft, 'email')).toBe('email1')
    expect(referenceOf(' {{ github1.url }} ')).toBe('github1.url')
    expect(referenceOf('{{title}} extra')).toBe('')
  })
})
