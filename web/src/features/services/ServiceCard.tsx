import { useMutation, useQueryClient } from '@tanstack/react-query'
import { useState, type FormEvent } from 'react'
import { authorizeGithub, connect, disconnect } from '../../api/services'
import ErrorAlert from '../../components/ErrorAlert'
import { Badge, Button, Panel, TextField } from '../../components/ui'
import { useI18n } from '../../i18n/context'
import type { Connection, Service } from '../../types/api'

interface Props {
  service: Service
  connection?: Connection
  oauth: boolean
}

export default function ServiceCard({ service, connection, oauth }: Props) {
  const { t } = useI18n()
  const queryClient = useQueryClient()
  const [secret, setSecret] = useState('')
  const refresh = () => queryClient.invalidateQueries({ queryKey: ['connections'] })
  const save = useMutation({
    mutationFn: () => connect(service.name, secret),
    onSuccess: () => {
      setSecret('')
      return refresh()
    },
  })
  const remove = useMutation({ mutationFn: () => disconnect(service.name), onSuccess: refresh })
  const authorize = useMutation({
    mutationFn: authorizeGithub,
    onSuccess: ({ url }) => window.location.assign(url),
  })

  function onSubmit(event: FormEvent) {
    event.preventDefault()
    save.mutate()
  }

  return (
    <Panel className="flex flex-col gap-5 p-5">
      <div className="flex items-start justify-between gap-4">
        <div className="flex flex-col gap-1">
          <h2 className="font-medium">{service.displayName}</h2>
          <p className="text-sm text-muted">{service.description}</p>
        </div>
        {service.credentialLabel && (
          <Badge tone={connection ? 'success' : 'neutral'}>
            {connection ? t('services.connected') : t('services.notConnected')}
          </Badge>
        )}
      </div>
      <ul className="flex flex-col gap-1.5 text-sm">
        {service.actions.map((action) => (
          <li key={action.name} className="flex gap-2">
            <span className="w-12 shrink-0 text-subtle">{t('services.when')}</span>
            <span className="text-muted">{action.description}</span>
          </li>
        ))}
        {service.reactions.map((reaction) => (
          <li key={reaction.name} className="flex gap-2">
            <span className="w-12 shrink-0 text-subtle">{t('services.then')}</span>
            <span className="text-muted">{reaction.description}</span>
          </li>
        ))}
      </ul>
      {service.credentialLabel && (
        <form className="mt-auto flex flex-col gap-3 border-t border-line pt-5" onSubmit={onSubmit}>
          <ErrorAlert error={save.error ?? remove.error ?? authorize.error} />
          {oauth && (
            <>
              <Button type="button" loading={authorize.isPending} onClick={() => authorize.mutate()}>
                {t('services.githubOAuth')}
              </Button>
              <p className="text-[13px] text-muted">{t('services.orToken')}</p>
            </>
          )}
          <TextField
            label={service.credentialLabel}
            type="password"
            autoComplete="off"
            required
            value={secret}
            onChange={(event) => setSecret(event.target.value)}
          />
          <div className="flex gap-2">
            <Button type="submit" size="sm" variant={oauth ? 'secondary' : 'primary'} loading={save.isPending}>
              {connection ? t('services.replace') : t('services.connect')}
            </Button>
            {connection && (
              <Button
                type="button"
                size="sm"
                variant="danger"
                loading={remove.isPending}
                onClick={() => remove.mutate()}
              >
                {t('services.disconnect')}
              </Button>
            )}
          </div>
        </form>
      )}
    </Panel>
  )
}
