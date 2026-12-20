import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react'
import { I18nContext, type Language } from './context'
import { en, fr, type MessageKey } from './messages'

const storageKey = 'area.language'
const dictionaries: Record<Language, Record<MessageKey, string>> = { en, fr }

function storedLanguage() {
  try {
    return localStorage.getItem(storageKey)
  } catch {
    return null
  }
}

function initialLanguage(): Language {
  const stored = storedLanguage()
  if (stored === 'en' || stored === 'fr') return stored
  return navigator.language.startsWith('fr') ? 'fr' : 'en'
}

export default function I18nProvider({ children }: { children: ReactNode }) {
  const [language, setLanguageState] = useState<Language>(initialLanguage)

  const setLanguage = useCallback((next: Language) => {
    setLanguageState(next)
    try {
      localStorage.setItem(storageKey, next)
    } catch {
      return
    }
  }, [])

  useEffect(() => {
    document.documentElement.lang = language
  }, [language])

  const value = useMemo(() => {
    const t = (key: MessageKey, values: Record<string, string> = {}) =>
      dictionaries[language][key].replace(/\{(\w+)\}/g, (match, name: string) => values[name] ?? match)
    return { language, setLanguage, t }
  }, [language, setLanguage])

  return <I18nContext.Provider value={value}>{children}</I18nContext.Provider>
}
