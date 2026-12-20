import { useI18n } from '../i18n/context'
import type { Field } from '../types/api'
import { TextArea, TextField } from './ui'

interface Props {
  field: Field
  value: string
  templated: boolean
  onChange: (value: string) => void
}

export default function FieldInput({ field, value, templated, onChange }: Props) {
  const { t } = useI18n()
  const label = field.required ? field.label : t('common.optional', { label: field.label })
  if (field.type === 'TEXTAREA') {
    return (
      <TextArea
        label={label}
        value={value}
        required={field.required}
        onChange={(event) => onChange(event.target.value)}
      />
    )
  }
  const typed = !templated && field.type !== 'TEXT'
  return (
    <TextField
      label={label}
      value={value}
      required={field.required}
      type={typed ? (field.type === 'NUMBER' ? 'number' : 'time') : 'text'}
      inputMode={field.type === 'NUMBER' ? 'decimal' : undefined}
      min={typed ? (field.min ?? undefined) : undefined}
      max={typed ? (field.max ?? undefined) : undefined}
      step={typed && field.type === 'NUMBER' ? 'any' : undefined}
      pattern={templated ? undefined : (field.pattern ?? undefined)}
      onChange={(event) => onChange(event.target.value)}
    />
  )
}
