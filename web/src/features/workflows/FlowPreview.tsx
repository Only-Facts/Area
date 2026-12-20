import type { Service, Step, Workflow } from '../../types/api'
import { findOperation } from './definition'

function Chip({ services, step, kind }: { services: Service[]; step: Step; kind: 'actions' | 'reactions' }) {
  const service = services.find((candidate) => candidate.name === step.service)
  return (
    <div
      className={`min-w-0 rounded-lg border bg-raised px-2.5 py-1.5 ${kind === 'actions' ? 'border-accent/30' : 'border-line-strong'}`}
    >
      <p className="truncate text-xs font-medium text-fg">{service?.displayName ?? step.service}</p>
      <p className="truncate text-[11px] text-subtle">
        {findOperation(services, step, kind)?.description ?? step.operation}
      </p>
    </div>
  )
}

export default function FlowPreview({ services, workflow }: { services: Service[]; workflow: Workflow }) {
  return (
    <div aria-hidden className="flex flex-col gap-1.5">
      <Chip services={services} step={workflow.action} kind="actions" />
      {workflow.reactions.map((reaction) => (
        <Chip key={reaction.id} services={services} step={reaction} kind="reactions" />
      ))}
    </div>
  )
}
