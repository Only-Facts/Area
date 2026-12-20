import { useMutation, useQueryClient } from '@tanstack/react-query'
import { useState, type FormEvent } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { googleLoginUrl, login, register } from '../../api/auth'
import ErrorAlert from '../../components/ErrorAlert'
import { buttonClass } from '../../components/buttonClass'
import { Alert, Button, TextField } from '../../components/ui'
import { useProviders } from '../../hooks/useSession'
import { useI18n } from '../../i18n/context'
import CheckEmail from './CheckEmail'

export default function AuthForm({ mode }: { mode: 'login' | 'register' }) {
  const { t } = useI18n()
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const [params] = useSearchParams()
  const providers = useProviders()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [registered, setRegistered] = useState<string | null>(null)
  const submit = useMutation({
    mutationFn: async () => {
      if (mode === 'register') {
        await register({ email, password })
        setRegistered(email)
        return
      }
      queryClient.setQueryData(['account'], await login({ email, password }))
      void navigate('/workflows', { replace: true })
    },
  })
  const oauthError = params.get('error')

  function onSubmit(event: FormEvent) {
    event.preventDefault()
    submit.mutate()
  }

  if (registered) return <CheckEmail email={registered} />

  return (
    <form className="flex flex-col gap-5" onSubmit={onSubmit}>
      <div className="flex flex-col gap-1">
        <h1 className="text-xl font-semibold tracking-[-0.01em]">
          {mode === 'login' ? t('auth.signIn') : t('auth.createAccount')}
        </h1>
        <p className="text-sm text-muted">{mode === 'login' ? t('auth.signInLead') : t('auth.createAccountLead')}</p>
      </div>
      {params.get('verified') && <Alert tone="success">{t('auth.verified')}</Alert>}
      {oauthError && (
        <Alert>{oauthError === 'google_unverified' ? t('auth.googleUnverified') : t('auth.googleFailed')}</Alert>
      )}
      <ErrorAlert error={submit.error} />
      <TextField
        label={t('auth.email')}
        name="email"
        type="email"
        autoComplete="email"
        required
        value={email}
        onChange={(event) => setEmail(event.target.value)}
      />
      <TextField
        label={t('auth.password')}
        name="password"
        type="password"
        required
        minLength={8}
        maxLength={100}
        autoComplete={mode === 'login' ? 'current-password' : 'new-password'}
        value={password}
        onChange={(event) => setPassword(event.target.value)}
      />
      <Button type="submit" loading={submit.isPending}>
        {mode === 'login' ? t('auth.signIn') : t('auth.createAccountAction')}
      </Button>
      {providers.data?.google && (
        <>
          <div className="flex items-center gap-3 text-xs text-subtle">
            <span className="h-px flex-1 bg-line" />
            {t('auth.or')}
            <span className="h-px flex-1 bg-line" />
          </div>
          <a href={googleLoginUrl} className={buttonClass('secondary')}>
            {t('auth.google')}
          </a>
        </>
      )}
      <p className="text-center text-sm text-muted">
        {mode === 'login' ? t('auth.noAccount') : t('auth.alreadyRegistered')}{' '}
        <Link
          className="font-medium text-fg underline decoration-line-strong underline-offset-4 hover:decoration-fg"
          to={mode === 'login' ? '/register' : '/login'}
        >
          {mode === 'login' ? t('auth.signUp') : t('auth.signIn')}
        </Link>
      </p>
    </form>
  )
}
