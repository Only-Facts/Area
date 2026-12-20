import { useQuery } from '@tanstack/react-query'
import { Link, useParams } from 'react-router-dom'
import { fetchWorkflow } from '../api/workflows'
import ErrorAlert from '../components/ErrorAlert'
import { Alert, PageHeader } from '../components/ui'
import ExecutionList from '../features/workflows/ExecutionList'
import WorkflowEditor from '../features/workflows/WorkflowEditor'
import { useConnections, useServices } from '../hooks/useCatalogue'
import { useI18n } from '../i18n/context'

export default function WorkflowEditorPage() {
  const { t } = useI18n()
  const { id } = useParams()
  const services = useServices()
  const connections = useConnections()
  const workflow = useQuery({
    queryKey: ['workflow', id],
    queryFn: () => fetchWorkflow(id ?? ''),
    enabled: Boolean(id),
  })
  const ready = services.data && connections.data && (!id || workflow.data)

  return (
    <div className="flex flex-col gap-8">
      <div className="flex flex-col gap-2">
        <Link to="/workflows" className="w-fit rounded text-sm text-muted transition-colors duration-150 hover:text-fg">
          {t('workflows.all')}
        </Link>
        <PageHeader title={id ? (workflow.data?.name ?? t('workflows.untitled')) : t('workflows.new')} />
      </div>
      <ErrorAlert error={services.error ?? connections.error ?? workflow.error} />
      {workflow.data?.lastError && <Alert tone="warning">{workflow.data.lastError}</Alert>}
      {ready ? (
        <WorkflowEditor
          key={workflow.data?.updatedAt ?? 'new'}
          services={services.data}
          connections={connections.data}
          workflow={workflow.data}
        />
      ) : (
        <p role="status" className="text-sm text-muted">
          {t('common.loading')}
        </p>
      )}
      {id && <ExecutionList workflowId={id} />}
    </div>
  )
}
