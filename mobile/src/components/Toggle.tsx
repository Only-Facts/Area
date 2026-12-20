import { Switch } from 'react-native'
import palette from '../theme'

interface Props {
  label: string
  value: boolean
  onChange: (value: boolean) => void
  disabled?: boolean
}

export default function Toggle({ label, value, onChange, disabled = false }: Props) {
  return (
    <Switch
      accessibilityLabel={label}
      value={value}
      disabled={disabled}
      onValueChange={onChange}
      trackColor={{ false: palette['line-strong'], true: palette.accent }}
      thumbColor={value ? palette.canvas : palette.muted}
      ios_backgroundColor={palette['line-strong']}
    />
  )
}
