import { useI18n } from '../i18n/context'

export default function LanguageSwitch() {
  const { language, setLanguage, t } = useI18n()
  return (
    <label className="inline-flex items-center gap-2 text-sm text-muted">
      <span className="sr-only">{t('nav.language')}</span>
      <select
        value={language}
        onChange={(event) => setLanguage(event.target.value === 'fr' ? 'fr' : 'en')}
        className="h-8 rounded-md border border-line bg-canvas px-2 text-[13px] text-fg hover:border-line-strong"
      >
        <option value="en">EN</option>
        <option value="fr">FR</option>
      </select>
    </label>
  )
}
