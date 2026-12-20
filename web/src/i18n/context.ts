import { createContext, useContext } from 'react'
import type { MessageKey } from './messages'

export type Language = 'en' | 'fr'

interface I18n {
  language: Language
  setLanguage: (language: Language) => void
  t: (key: MessageKey, values?: Record<string, string>) => string
}

export const I18nContext = createContext<I18n | null>(null)

export function useI18n() {
  const context = useContext(I18nContext)
  if (!context) throw new Error('useI18n must be used inside I18nProvider')
  return context
}
