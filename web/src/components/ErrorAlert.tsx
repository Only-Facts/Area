import { ApiError } from '../api/client'
import { useI18n } from '../i18n/context'
import type { MessageKey } from '../i18n/messages'
import { Alert } from './ui'

const translatedCodes = new Set<string>([
  'EMAIL_NOT_VERIFIED',
  'INVALID_CREDENTIALS',
  'EMAIL_ALREADY_USED',
  'INVALID_TOKEN',
  'MAIL_UNAVAILABLE',
])

export default function ErrorAlert({ error }: { error: unknown }) {
  const { t } = useI18n()
  if (!error) return null
  if (!(error instanceof ApiError)) return <Alert>{t('error.generic')}</Alert>
  const message = translatedCodes.has(error.code) ? t(`error.${error.code}` as MessageKey) : error.message
  return <Alert>{message}</Alert>
}
