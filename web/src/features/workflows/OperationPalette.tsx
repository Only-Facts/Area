import { Link } from 'react-router-dom'
import { useI18n } from '../../i18n/context'
import type { Connection, Service } from '../../types/api'
import type { Section } from './definition'

interface Props {
  services: Service[]
  connections: Connection[]
  target: Section
  hasCondition: boolean
  onTargetChange: (section: Section) => void
  onPickTrigger: (service: string, operation: string) => void
  onPickReaction: (service: string, operation: string) => void
  onAddCondition: () => void
}

const sections: Section[] = ['reactions', 'whenTrue', 'whenFalse']
const itemClass =
  'w-full rounded-lg border border-line bg-surface px-3 py-2 text-left text-sm transition-colors duration-150 ' +
  'hover:border-line-strong hover:bg-raised disabled:cursor-not-allowed disabled:opacity-50'

export default function OperationPalette(props: Props) {
  const { services, connections, target, hasCondition, onTargetChange, onPickTrigger, onPickReaction, onAddCondition } =
    props
  const { t } = useI18n()
  const sectionLabel = (section: Section) => {
    if (section === 'whenTrue') return t('editor.whenTrue')
    if (section === 'whenFalse') return t('editor.whenFalse')
    return hasCondition ? t('editor.main') : t('editor.mainNoCondition')
  }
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
        {hasCondition ? (
          <fieldset className="flex flex-col gap-1">
            <legend className="mb-1 text-[13px] text-muted">{t('editor.addTo')}</legend>
            <div className="grid grid-cols-3 gap-1 rounded-lg bg-raised p-1">
              {sections.map((section) => (
                <label
                  key={section}
                  className={`cursor-pointer rounded-md px-2 py-1 text-center text-xs font-medium transition-colors duration-150 has-[:focus-visible]:outline has-[:focus-visible]:outline-2 has-[:focus-visible]:outline-fg ${target === section ? 'bg-surface text-fg' : 'text-muted hover:text-fg'}`}
                >
                  <input
                    type="radio"
                    name="target"
                    className="sr-only"
                    checked={target === section}
                    onChange={() => onTargetChange(section)}
                  />
                  {sectionLabel(section)}
                </label>
              ))}
            </div>
          </fieldset>
        ) : (
          <button type="button" className={itemClass} onClick={onAddCondition}>
            <span className="block font-medium text-warning">{t('editor.addCondition')}</span>
            <span className="text-muted">{t('editor.addConditionLead')}</span>
          </button>
        )}
        {list('reactions', onPickReaction)}
      </section>
    </div>
  )
}
