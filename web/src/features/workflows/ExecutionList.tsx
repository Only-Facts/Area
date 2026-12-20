import { useQuery } from '@tanstack/react-query'
import { fetchExecutions } from '../../api/workflows'
import ErrorAlert from '../../components/ErrorAlert'
import { Badge, Panel } from '../../components/ui'
import { useI18n } from '../../i18n/context'
import type { ExecutionStatus, ReactionStatus } from '../../types/api'

const tones: Record<ExecutionStatus | ReactionStatus, 'success' | 'danger' | 'warning' | 'neutral'> = {
  SUCCEEDED: 'success',
  FAILED: 'danger',
  UNKNOWN: 'warning',
  CANCELLED: 'neutral',
  PENDING: 'neutral',
  RUNNING: 'neutral',
  STARTED: 'neutral',
}

export default function ExecutionList({ workflowId }: { workflowId: string }) {
  const { t, language } = useI18n()
  const executions = useQuery({
    queryKey: ['executions', workflowId],
    queryFn: () => fetchExecutions(workflowId),
    refetchInterval: 15_000,
  })
  return (
    <section className="flex flex-col gap-3">
      <h2 className="font-medium">{t('history.title')}</h2>
      <ErrorAlert error={executions.error} />
      {executions.isPending && <p className="text-sm text-muted">{t('common.loading')}</p>}
      {executions.data?.length === 0 && <p className="text-sm text-muted">{t('history.empty')}</p>}
      {Boolean(executions.data?.length) && (
        <Panel>
          <ul className="divide-y divide-line">
            {executions.data?.map((execution) => (
              <li key={execution.id} className="flex flex-col gap-2 px-4 py-3 text-sm">
                <div className="flex flex-wrap items-center gap-2">
                  <Badge tone={tones[execution.status]}>{t(`status.${execution.status}`)}</Badge>
                  {execution.branch && (
                    <Badge tone="warning">
                      {t('history.branch', { branch: t(execution.branch === 'TRUE' ? 'editor.true' : 'editor.false') })}
                    </Badge>
                  )}
                  <span className="min-w-0 flex-1 truncate text-fg">
                    {execution.trigger.title ?? Object.values(execution.trigger)[0] ?? t('history.trigger')}
                  </span>
                  <time className="text-[13px] tabular-nums text-subtle" dateTime={execution.createdAt}>
                    {new Date(execution.createdAt).toLocaleString(language)}
                  </time>
                </div>
                {execution.message && <p className="text-muted">{execution.message}</p>}
                {execution.reactions.length > 0 && (
                  <ol className="flex flex-col gap-1 border-l border-line pl-3">
                    {execution.reactions.map((reaction) => (
                      <li key={reaction.stepId} className="flex flex-wrap items-center gap-2 text-[13px]">
                        <Badge tone={tones[reaction.status]}>{t(`status.${reaction.status}`)}</Badge>
                        <code className="font-mono text-xs text-subtle">{reaction.stepId}</code>
                        <span className="text-muted">
                          {reaction.service}.{reaction.operation}
                        </span>
                        {reaction.message && <span className="text-muted">· {reaction.message}</span>}
                      </li>
                    ))}
                  </ol>
                )}
              </li>
            ))}
          </ul>
        </Panel>
      )}
    </section>
  )
}
