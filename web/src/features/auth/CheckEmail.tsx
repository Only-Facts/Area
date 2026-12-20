import { useMutation } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { resendVerification } from '../../api/auth'
import ErrorAlert from '../../components/ErrorAlert'
import { Button } from '../../components/ui'
import { useI18n } from '../../i18n/context'

export default function CheckEmail({ email }: { email: string }) {
  const { t } = useI18n()
  const resend = useMutation({ mutationFn: () => resendVerification(email) })
  return (
    <div className="flex flex-col gap-5">
      <div className="flex flex-col gap-1">
        <h1 className="text-xl font-semibold tracking-[-0.01em]">{t('auth.checkEmail')}</h1>
        <p className="text-sm text-muted">{t('auth.checkEmailLead', { email })}</p>
      </div>
      <ErrorAlert error={resend.error} />
      <p role="status" className="text-sm text-accent empty:hidden">
        {resend.isSuccess ? t('auth.resent') : ''}
      </p>
      <Button type="button" variant="secondary" loading={resend.isPending} onClick={() => resend.mutate()}>
        {t('auth.resend')}
      </Button>
      <Link className="text-center text-sm text-muted underline underline-offset-4 hover:text-fg" to="/login">
        {t('auth.backToSignIn')}
      </Link>
    </div>
  )
}
