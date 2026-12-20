import { useState } from 'react'
import FieldInput from '../../components/FieldInput'
import { Button } from '../../components/ui'
import { useI18n } from '../../i18n/context'
import type { Operation, Step } from '../../types/api'
import type { Variable } from './definition'

interface Props {
  step: Step
  operation: Operation | undefined
  variables: Variable[] | null
  onChange: (step: Step) => void
  onRemove?: () => void
}

export default function StepEditor({ step, operation, variables, onChange, onRemove }: Props) {
  const { t } = useI18n()
  const [activeField, setActiveField] = useState<string | null>(null)
  if (!operation) return <p className="text-sm text-muted">{t('editor.unavailable')}</p>
  const target = activeField ?? operation.fields[0]?.name

  const update = (name: string, value: string) => onChange({ ...step, params: { ...step.params, [name]: value } })

  return (
    <div className="flex flex-col gap-4">
      <div className="flex items-baseline justify-between gap-2">
        <h2 className="font-medium">{operation.description}</h2>
        {step.id && <code className="font-mono text-xs text-subtle">{step.id}</code>}
      </div>
      {operation.fields.length === 0 && <p className="text-sm text-muted">{t('editor.noSettings')}</p>}
      {operation.fields.map((field) => (
        <div key={field.name} onFocus={() => setActiveField(field.name)}>
          <FieldInput
            field={field}
            templated={variables !== null}
            value={step.params[field.name] ?? ''}
            onChange={(value) => update(field.name, value)}
          />
        </div>
      ))}
      {variables !== null && target && (
        <div className="flex flex-col gap-1.5">
          <p className="text-[13px] text-muted">
            {variables.length ? t('editor.variables') : t('editor.variablesEmpty')}
          </p>
          <div className="flex flex-wrap gap-1.5">
            {variables.map((variable) => (
              <button
                key={variable.reference}
                type="button"
                className="rounded bg-raised px-1.5 py-0.5 font-mono text-xs text-fg transition-colors duration-150 hover:bg-line-strong"
                onClick={() => update(target, `${step.params[target] ?? ''}{{${variable.reference}}}`)}
              >
                {`{{${variable.reference}}}`}
              </button>
            ))}
          </div>
        </div>
      )}
      {onRemove && (
        <Button type="button" size="sm" variant="danger" onClick={onRemove}>
          {t('editor.removeReaction')}
        </Button>
      )}
    </div>
  )
}
