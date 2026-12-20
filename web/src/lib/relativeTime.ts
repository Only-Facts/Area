const units: [Intl.RelativeTimeFormatUnit, number][] = [
  ['day', 86_400_000],
  ['hour', 3_600_000],
  ['minute', 60_000],
]

export function relativeTime(iso: string, locale: string, now = Date.now()) {
  const elapsed = new Date(iso).getTime() - now
  if (Math.abs(elapsed) >= 7 * 86_400_000) return new Date(iso).toLocaleDateString(locale)
  const format = new Intl.RelativeTimeFormat(locale, { numeric: 'auto' })
  for (const [unit, size] of units) {
    if (Math.abs(elapsed) >= size) return format.format(Math.round(elapsed / size), unit)
  }
  return format.format(0, 'minute')
}
