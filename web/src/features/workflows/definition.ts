import type { MessageKey } from '../../i18n/messages'
import type { Operation, Service, Step } from '../../types/api'

export type Selection =
  { kind: 'trigger' } | { kind: 'reaction'; index: number } | null

export interface Draft {
  action: Step | null
  reactions: Step[]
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
  kind: 'trigger' | 'reaction'
  selection: Selection
  step: Step | null
  x: number
  y: number
}

export interface LayoutEdge {
  id: string
  source: string
  target: string
}

const columnWidth = 300

export function findOperation(services: Service[], step: Step, kind: 'actions' | 'reactions'): Operation | undefined {
  return services.find((service) => service.name === step.service)?.[kind].find((op) => op.name === step.operation)
}

export function nextStepId(draft: Draft, service: string): string {
  const used = new Set(draft.reactions.map((step) => step.id))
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
  index: number,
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
  return [...variables, ...previous(draft.reactions.slice(0, index))]
}

export function firstProblem(services: Service[], draft: Draft): Problem | null {
  if (!draft.action || draft.reactions.length === 0) return { message: 'editor.incomplete', selection: null }
  const missingTrigger = missingField(services, draft.action, 'actions')
  if (missingTrigger) return { message: 'editor.missingField', field: missingTrigger, selection: { kind: 'trigger' } }
  for (const [index, step] of draft.reactions.entries()) {
    const field = missingField(services, step, 'reactions')
    if (field) return { message: 'editor.missingField', field, selection: { kind: 'reaction', index } }
  }
  return null
}

export function layoutWorkflow(draft: Draft): { nodes: LayoutNode[]; edges: LayoutEdge[] } {
  const nodes: LayoutNode[] = [
    { id: 'trigger', kind: 'trigger', selection: { kind: 'trigger' }, step: draft.action, x: 0, y: 0 },
  ]
  const edges: LayoutEdge[] = []
  let previous = 'trigger'
  draft.reactions.forEach((step, index) => {
    const id = `reactions-${index}`
    nodes.push({
      id,
      kind: 'reaction',
      selection: { kind: 'reaction', index },
      step,
      x: (index + 1) * columnWidth,
      y: 0,
    })
    edges.push({ id: `${previous}->${id}`, source: previous, target: id })
    previous = id
  })
  return { nodes, edges }
}

function missingField(services: Service[], step: Step, kind: 'actions' | 'reactions'): string | undefined {
  return findOperation(services, step, kind)?.fields.find((field) => field.required && !step.params[field.name]?.trim())
    ?.label
}
