import { Link } from 'react-router-dom'
import { buttonClass } from '../components/buttonClass'
import { useI18n } from '../i18n/context'

export default function NotFoundPage() {
  const { t } = useI18n()
  return (
    <main className="mx-auto flex min-h-screen max-w-md flex-col items-start justify-center gap-4 px-4">
      <p className="text-sm font-medium tabular-nums text-subtle">404</p>
      <h1 className="text-2xl font-semibold tracking-[-0.02em]">{t('notFound.title')}</h1>
      <Link className={buttonClass('secondary')} to="/workflows">
        {t('notFound.back')}
      </Link>
    </main>
  )
}
