import { Link } from 'react-router-dom'
import { useI18n } from '../../i18n/context'
import type { Connection, Service } from '../../types/api'

interface Props {
  services: Service[]
  connections: Connection[]
  onPickTrigger: (service: string, operation: string) => void
  onPickReaction: (service: string, operation: string) => void
}

const itemClass =
  'w-full rounded-lg border border-line bg-surface px-3 py-2 text-left text-sm transition-colors duration-150 ' +
  'hover:border-line-strong hover:bg-raised disabled:cursor-not-allowed disabled:opacity-50'

export default function OperationPalette({ services, connections, onPickTrigger, onPickReaction }: Props) {
  const { t } = useI18n()
  const locked = (service: Service) =>
    service.credentialLabel !== null && !connections.some((connection) => connection.service === service.name)

  const list = (kind: 'actions' | 'reactions', onPick: (service: string, operation: string) => void) => (
    <ul className="flex flex-col gap-1.5">
      {services.flatMap((service) =>
        service[kind].map((operation) => (
          <li key={`${service.name}.${operation.name}`} className="flex flex-col gap-1">
            <button
              type="button"
              disabled={locked(service)}
              onClick={() => onPick(service.name, operation.name)}
              className={itemClass}
            >
              <span className="block font-medium text-fg">{service.displayName}</span>
              <span className="text-muted">{operation.description}</span>
            </button>
            {locked(service) && (
              <Link
                to="/services"
                className="w-fit rounded px-1 text-xs text-muted underline underline-offset-2 hover:text-fg"
              >
                {t('editor.connect', { service: service.displayName })}
              </Link>
            )}
          </li>
        )),
      )}
    </ul>
  )

  return (
    <div className="flex flex-col gap-6">
      <section className="flex flex-col gap-2">
        <h2 className="text-xs font-medium uppercase tracking-[0.05em] text-subtle">{t('editor.triggers')}</h2>
        {list('actions', onPickTrigger)}
      </section>
      <section className="flex flex-col gap-2">
        <h2 className="text-xs font-medium uppercase tracking-[0.05em] text-subtle">{t('editor.reactions')}</h2>
        {list('reactions', onPickReaction)}
      </section>
    </div>
  )
}
