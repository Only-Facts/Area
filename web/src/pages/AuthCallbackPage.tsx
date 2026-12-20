import { useMutation, useQueryClient } from '@tanstack/react-query'
import { useEffect, useRef } from 'react'
import { Link, Navigate, useSearchParams } from 'react-router-dom'
import { exchangeLoginCode } from '../api/auth'
import ErrorAlert from '../components/ErrorAlert'
import { useI18n } from '../i18n/context'

export default function AuthCallbackPage() {
  const { t } = useI18n()
  const queryClient = useQueryClient()
  const [params] = useSearchParams()
  const code = params.get('code') ?? ''
  const { mutate, isSuccess, error } = useMutation({
    mutationFn: exchangeLoginCode,
    onSuccess: (account) => queryClient.setQueryData(['account'], account),
  })

  const started = useRef(false)

  useEffect(() => {
    if (started.current) return
    started.current = true
    mutate(code)
  }, [mutate, code])

  if (isSuccess) return <Navigate to="/workflows" replace />
  return (
    <div className="flex flex-col gap-4">
      <h1 className="text-xl font-semibold tracking-[-0.01em]">{t('auth.completing')}</h1>
      <ErrorAlert error={error} />
      {Boolean(error) && (
        <Link className="text-sm text-muted underline underline-offset-4 hover:text-fg" to="/login">
          {t('auth.backToSignIn')}
        </Link>
      )}
    </div>
  )
}
