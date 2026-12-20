import { Button, SelectField, TextField } from '../../components/ui'
import { useI18n } from '../../i18n/context'
import type { Condition, ConditionOperator } from '../../types/api'
import { operators, referenceOf, type Variable } from './definition'

interface Props {
  condition: Condition
  variables: Variable[]
  onChange: (condition: Condition) => void
  onRemove: () => void
}

export default function ConditionEditor({ condition, variables, onChange, onRemove }: Props) {
  const { t } = useI18n()
  const reference = referenceOf(condition.left)
  const numeric = condition.operator === 'GREATER_THAN' || condition.operator === 'LESS_THAN'

  return (
    <div className="flex flex-col gap-4">
      <h2 className="font-medium">{t('condition.title')}</h2>
      <SelectField
        label={t('condition.variable')}
        value={reference}
        required
        onChange={(event) => onChange({ ...condition, left: event.target.value ? `{{${event.target.value}}}` : '' })}
      >
        <option value="">{t('condition.chooseVariable')}</option>
        {variables.map((variable) => (
          <option key={variable.reference} value={variable.reference}>
            {variable.reference}
          </option>
        ))}
      </SelectField>
      <SelectField
        label={t('condition.operator')}
        value={condition.operator}
        onChange={(event) => {
          const operator = event.target.value as ConditionOperator
          onChange({ ...condition, operator, right: operator === 'EXISTS' ? '' : condition.right })
        }}
      >
        {operators.map((operator) => (
          <option key={operator} value={operator}>
            {t(`condition.${operator}`)}
          </option>
        ))}
      </SelectField>
      {condition.operator !== 'EXISTS' && (
        <TextField
          label={t('condition.value')}
          value={condition.right}
          required
          maxLength={500}
          inputMode={numeric ? 'decimal' : undefined}
          onChange={(event) => onChange({ ...condition, right: event.target.value })}
        />
      )}
      <p className="text-[13px] text-muted">{t('condition.caseSensitive')}</p>
      <Button type="button" size="sm" variant="danger" onClick={onRemove}>
        {t('editor.removeCondition')}
      </Button>
    </div>
  )
}
