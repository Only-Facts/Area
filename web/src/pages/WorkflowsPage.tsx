import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { deleteWorkflow, fetchWorkflows, setWorkflowEnabled } from '../api/workflows'
import ErrorAlert from '../components/ErrorAlert'
import { buttonClass } from '../components/buttonClass'
import { PageHeader } from '../components/ui'
import WorkflowCard from '../features/workflows/WorkflowCard'
import { useServices } from '../hooks/useCatalogue'
import { useI18n } from '../i18n/context'

export default function WorkflowsPage() {
  const { t } = useI18n()
  const queryClient = useQueryClient()
  const workflows = useQuery({ queryKey: ['workflows'], queryFn: fetchWorkflows, refetchInterval: 30_000 })
  const services = useServices()
  const refresh = () => queryClient.invalidateQueries({ queryKey: ['workflows'] })
  const toggle = useMutation({
    mutationFn: ({ id, enabled }: { id: string; enabled: boolean }) => setWorkflowEnabled(id, enabled),
    onSuccess: refresh,
  })
  const remove = useMutation({ mutationFn: deleteWorkflow, onSuccess: refresh })

  return (
    <div className="flex flex-col gap-6">
      <PageHeader title={t('workflows.title')}>
        <Link to="/workflows/new" className={buttonClass()}>
          {t('workflows.new')}
        </Link>
      </PageHeader>
      <ErrorAlert error={workflows.error ?? toggle.error ?? remove.error} />
      {workflows.isPending && (
        <p role="status" className="text-sm text-muted">
          {t('workflows.loading')}
        </p>
      )}
      {workflows.data?.length === 0 && (
        <div className="flex flex-col items-start gap-4 rounded-xl border border-dashed border-line-strong p-8">
          <div className="flex flex-col gap-1">
            <h2 className="font-medium">{t('workflows.emptyTitle')}</h2>
            <p className="text-sm text-muted">{t('workflows.emptyLead')}</p>
          </div>
          <Link to="/workflows/new" className={buttonClass('secondary', 'sm')}>
            {t('workflows.createFirst')}
          </Link>
        </div>
      )}
      {Boolean(workflows.data?.length) && (
        <ul className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
          {workflows.data?.map((workflow) => (
            <li key={workflow.id} className="flex">
              <WorkflowCard
                workflow={workflow}
                services={services.data ?? []}
                onToggle={() => toggle.mutate({ id: workflow.id, enabled: !workflow.enabled })}
                onDelete={() => remove.mutate(workflow.id)}
              />
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}
