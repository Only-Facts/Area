import { useSearchParams } from 'react-router-dom'
import ErrorAlert from '../components/ErrorAlert'
import { Alert, PageHeader } from '../components/ui'
import ServiceCard from '../features/services/ServiceCard'
import { useConnections, useServices } from '../hooks/useCatalogue'
import { useProviders } from '../hooks/useSession'
import { useI18n } from '../i18n/context'

export default function ServicesPage() {
  const { t } = useI18n()
  const [params] = useSearchParams()
  const services = useServices()
  const connections = useConnections()
  const providers = useProviders()
  return (
    <div className="flex flex-col gap-6">
      <PageHeader title={t('services.title')} />
      {params.get('connected') === 'github' && <Alert tone="success">{t('services.githubConnected')}</Alert>}
      {params.get('error') === 'github' && <Alert>{t('services.githubFailed')}</Alert>}
      <ErrorAlert error={services.error ?? connections.error} />
      {services.isPending && (
        <p role="status" className="text-sm text-muted">
          {t('services.loading')}
        </p>
      )}
      <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
        {services.data?.map((service) => (
          <ServiceCard
            key={service.name}
            service={service}
            oauth={service.name === 'github' && Boolean(providers.data?.githubOAuth)}
            connection={connections.data?.find((connection) => connection.service === service.name)}
          />
        ))}
      </div>
    </div>
  )
}
