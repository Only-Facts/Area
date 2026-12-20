import { Link } from 'react-router-dom'
import { Button, Switch } from '../../components/ui'
import { useI18n } from '../../i18n/context'
import type { MessageKey } from '../../i18n/messages'
import { relativeTime } from '../../lib/relativeTime'
import type { Service, Workflow } from '../../types/api'
import FlowPreview from './FlowPreview'

interface Props {
  workflow: Workflow
  services: Service[]
  onToggle: () => void
  onDelete: () => void
}

interface Status {
  dot: string
  text: string
  key: MessageKey
  values: Record<string, string>
}

function status({ enabled, lastError, lastTriggeredAt }: Workflow, language: string): Status {
  if (lastError) return { dot: 'bg-danger', text: 'text-danger', key: 'workflows.failed', values: { error: lastError } }
  if (!enabled) return { dot: 'bg-subtle', text: 'text-subtle', key: 'workflows.paused', values: {} }
  if (lastTriggeredAt) {
    const time = relativeTime(lastTriggeredAt, language)
    return { dot: 'bg-accent', text: 'text-muted', key: 'workflows.ran', values: { time } }
  }
  return { dot: 'bg-subtle', text: 'text-muted', key: 'workflows.waiting', values: {} }
}

export default function WorkflowCard({ workflow, services, onToggle, onDelete }: Props) {
  const { t, language } = useI18n()
  const current = status(workflow, language)
  return (
    <article className="group relative flex w-full flex-col gap-4 rounded-xl border border-line bg-surface p-4 transition-colors duration-150 hover:border-line-strong">
      <div className="flex items-start justify-between gap-3">
        <h2 className="min-w-0 truncate font-medium">
          <Link to={`/workflows/${workflow.id}`} className="rounded after:absolute after:inset-0 after:rounded-xl">
            {workflow.name}
          </Link>
        </h2>
        <div className="relative z-10">
          <Switch
            accessibleLabel={t('workflows.enable', { name: workflow.name })}
            checked={workflow.enabled}
            onChange={onToggle}
          />
        </div>
      </div>
      <div className={`transition-opacity duration-150 ${workflow.enabled ? '' : 'opacity-50'}`}>
        <FlowPreview services={services} workflow={workflow} />
      </div>
      <div className="mt-auto flex items-center justify-between gap-3 border-t border-line pt-3">
        <p className={`flex min-w-0 items-center gap-2 text-[13px] ${current.text}`}>
          <span aria-hidden className={`size-1.5 shrink-0 rounded-full ${current.dot}`} />
          <span className="truncate">{t(current.key, current.values)}</span>
        </p>
        <Button
          size="sm"
          variant="ghost"
          aria-label={t('workflows.deleteNamed', { name: workflow.name })}
          className="relative z-10 -my-1 -mr-2 hover:text-danger"
          onClick={onDelete}
        >
          {t('common.delete')}
        </Button>
      </div>
    </article>
  )
}
