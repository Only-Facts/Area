import { useI18n } from '../../i18n/context'
import type { Service, Step, Workflow } from '../../types/api'
import { describeCondition, findOperation } from './definition'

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
  const { t } = useI18n()
  const condition = workflow.condition
  return (
    <div aria-hidden className="flex flex-col gap-1.5">
      <Chip services={services} step={workflow.action} kind="actions" />
      {workflow.reactions.map((reaction) => (
        <Chip key={reaction.id} services={services} step={reaction} kind="reactions" />
      ))}
      {condition && (
        <div className="flex flex-col gap-1.5 rounded-lg border border-warning/30 px-2.5 py-1.5">
          <p className="truncate text-xs font-medium text-warning">
            {t('editor.if')} {describeCondition(condition, t(`condition.${condition.operator}`))}
          </p>
          <div className="grid grid-cols-2 gap-1.5">
            {(['whenTrue', 'whenFalse'] as const).map((branch) => (
              <div key={branch} className="flex min-w-0 flex-col gap-1">
                <p className="text-[11px] text-subtle">{t(branch === 'whenTrue' ? 'editor.true' : 'editor.false')}</p>
                {condition[branch].map((reaction) => (
                  <Chip key={reaction.id} services={services} step={reaction} kind="reactions" />
                ))}
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  )
}
