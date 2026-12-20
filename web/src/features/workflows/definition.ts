import type { MessageKey } from '../../i18n/messages'
import type { Condition, ConditionOperator, Operation, Service, Step } from '../../types/api'

export type Section = 'reactions' | 'whenTrue' | 'whenFalse'

export type Selection =
  { kind: 'trigger' } | { kind: 'condition' } | { kind: 'reaction'; section: Section; index: number } | null

export interface Draft {
  action: Step | null
  reactions: Step[]
  condition: Condition | null
}

export interface Variable {
  reference: string
  owner: string
}

export interface Problem {
  message: MessageKey
  field?: string
  selection: Selection
}

export interface LayoutNode {
  id: string
  kind: 'trigger' | 'reaction' | 'condition'
  selection: Selection
  step: Step | null
  x: number
  y: number
}

export interface LayoutEdge {
  id: string
  source: string
  target: string
  branch?: 'true' | 'false'
}

export const operators: ConditionOperator[] = [
  'EQUALS',
  'NOT_EQUALS',
  'CONTAINS',
  'GREATER_THAN',
  'LESS_THAN',
  'EXISTS',
]

const columnWidth = 300
const branchOffset = 120

export function findOperation(services: Service[], step: Step, kind: 'actions' | 'reactions'): Operation | undefined {
  return services.find((service) => service.name === step.service)?.[kind].find((op) => op.name === step.operation)
}

export function sectionSteps(draft: Draft, section: Section): Step[] {
  if (section === 'reactions') return draft.reactions
  return draft.condition?.[section] ?? []
}

export function withSection(draft: Draft, section: Section, steps: Step[]): Draft {
  if (section === 'reactions') return { ...draft, reactions: steps }
  if (!draft.condition) return draft
  return { ...draft, condition: { ...draft.condition, [section]: steps } }
}

export function allReactions(draft: Draft): Step[] {
  return [...draft.reactions, ...(draft.condition?.whenTrue ?? []), ...(draft.condition?.whenFalse ?? [])]
}

export function nextStepId(draft: Draft, service: string): string {
  const used = new Set(allReactions(draft).map((step) => step.id))
  const base =
    service
      .toLowerCase()
      .replace(/[^a-z0-9_]/g, '')
      .replace(/^[^a-z]+/, '') || 'step'
  let index = 1
  while (used.has(`${base}${index}`)) index += 1
  return `${base}${index}`
}

export function availableVariables(
  services: Service[],
  draft: Draft,
  target: { kind: 'condition' } | { kind: 'reaction'; section: Section; index: number },
): Variable[] {
  if (!draft.action) return []
  const trigger = findOperation(services, draft.action, 'actions')
  const variables: Variable[] = (trigger?.variables ?? []).map((name) => ({ reference: name, owner: 'trigger' }))
  const previous = (steps: Step[]) =>
    steps.flatMap((step) =>
      (findOperation(services, step, 'reactions')?.variables ?? []).map((name) => ({
        reference: `${step.id}.${name}`,
        owner: step.id ?? '',
      })),
    )
  if (target.kind === 'reaction' && target.section === 'reactions') {
    return [...variables, ...previous(draft.reactions.slice(0, target.index))]
  }
  const beforeCondition = [...variables, ...previous(draft.reactions)]
  if (target.kind === 'condition') return beforeCondition
  return [...beforeCondition, ...previous(sectionSteps(draft, target.section).slice(0, target.index))]
}

export function firstProblem(services: Service[], draft: Draft): Problem | null {
  if (!draft.action || allReactions(draft).length === 0) return { message: 'editor.incomplete', selection: null }
  const missingTrigger = missingField(services, draft.action, 'actions')
  if (missingTrigger) return { message: 'editor.missingField', field: missingTrigger, selection: { kind: 'trigger' } }
  const condition = draft.condition
  if (condition) {
    if (!condition.left || (condition.operator !== 'EXISTS' && !condition.right.trim())) {
      return { message: 'editor.conditionIncomplete', selection: { kind: 'condition' } }
    }
    if (condition.whenTrue.length === 0 || condition.whenFalse.length === 0) {
      return { message: 'editor.branchEmpty', selection: { kind: 'condition' } }
    }
  }
  for (const section of ['reactions', 'whenTrue', 'whenFalse'] as const) {
    const steps = sectionSteps(draft, section)
    for (const [index, step] of steps.entries()) {
      const field = missingField(services, step, 'reactions')
      if (field) return { message: 'editor.missingField', field, selection: { kind: 'reaction', section, index } }
    }
  }
  return null
}

export function layoutWorkflow(draft: Draft): { nodes: LayoutNode[]; edges: LayoutEdge[] } {
  const nodes: LayoutNode[] = [
    { id: 'trigger', kind: 'trigger', selection: { kind: 'trigger' }, step: draft.action, x: 0, y: 0 },
  ]
  const edges: LayoutEdge[] = []
  const chain = (section: Section, startColumn: number, y: number, from: string, branch?: 'true' | 'false') => {
    let previous = from
    sectionSteps(draft, section).forEach((step, index) => {
      const id = `${section}-${index}`
      nodes.push({
        id,
        kind: 'reaction',
        selection: { kind: 'reaction', section, index },
        step,
        x: (startColumn + index) * columnWidth,
        y,
      })
      edges.push({ id: `${previous}->${id}`, source: previous, target: id, branch: index === 0 ? branch : undefined })
      previous = id
    })
    return previous
  }
  const last = chain('reactions', 1, 0, 'trigger')
  if (draft.condition) {
    const column = draft.reactions.length + 1
    nodes.push({
      id: 'condition',
      kind: 'condition',
      selection: { kind: 'condition' },
      step: null,
      x: column * columnWidth,
      y: 0,
    })
    edges.push({ id: `${last}->condition`, source: last, target: 'condition' })
    chain('whenTrue', column + 1, -branchOffset, 'condition', 'true')
    chain('whenFalse', column + 1, branchOffset, 'condition', 'false')
  }
  return { nodes, edges }
}

export function describeCondition(condition: Condition, operatorLabel: string): string {
  return `${condition.left} ${operatorLabel}${condition.operator === 'EXISTS' ? '' : ` “${condition.right}”`}`
}

export function referenceOf(template: string): string {
  return /^\{\{\s*([a-z][a-z0-9_]*(?:\.[a-z][a-z0-9_]*)?)\s*}}$/.exec(template.trim())?.[1] ?? ''
}

function missingField(services: Service[], step: Step, kind: 'actions' | 'reactions'): string | undefined {
  return findOperation(services, step, kind)?.fields.find((field) => field.required && !step.params[field.name]?.trim())
    ?.label
}
