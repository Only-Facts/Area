import { useMutation } from '@tanstack/react-query'
import { useEffect, useRef } from 'react'
import { Link, Navigate, useSearchParams } from 'react-router-dom'
import { verifyEmail } from '../api/auth'
import ErrorAlert from '../components/ErrorAlert'
import { useI18n } from '../i18n/context'

export default function VerifyEmailPage() {
  const { t } = useI18n()
  const [params] = useSearchParams()
  const token = params.get('token') ?? ''
  const { mutate, isSuccess, error } = useMutation({ mutationFn: verifyEmail })

  const started = useRef(false)

  useEffect(() => {
    if (started.current) return
    started.current = true
    mutate(token)
  }, [mutate, token])

  if (isSuccess) return <Navigate to="/login?verified=1" replace />
  return (
    <div className="flex flex-col gap-4">
      <h1 className="text-xl font-semibold tracking-[-0.01em]">{t('auth.verifying')}</h1>
      <ErrorAlert error={error} />
      {Boolean(error) && (
        <Link className="text-sm text-muted underline underline-offset-4 hover:text-fg" to="/login">
          {t('auth.backToSignIn')}
        </Link>
      )}
    </div>
  )
}
