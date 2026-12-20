import { ActivityIndicator, Pressable, Text } from 'react-native'
import palette from '../theme'

interface Props {
  label: string
  onPress: () => void
  variant?: 'primary' | 'secondary' | 'danger'
  disabled?: boolean
  busy?: boolean
}

const styles = {
  primary: { box: 'bg-fg active:bg-muted', text: 'text-canvas', spinner: palette.canvas },
  secondary: { box: 'border border-line-strong bg-surface active:bg-raised', text: 'text-fg', spinner: palette.fg },
  danger: { box: 'border border-danger/30 active:bg-danger/10', text: 'text-danger', spinner: palette.danger },
}

export default function Button({ label, onPress, variant = 'primary', disabled = false, busy = false }: Props) {
  const style = styles[variant]
  return (
    <Pressable
      accessibilityRole="button"
      accessibilityState={{ disabled: disabled || busy, busy }}
      disabled={disabled || busy}
      onPress={onPress}
      className={`min-h-12 flex-row items-center justify-center gap-2 rounded-xl px-4 active:scale-[0.97] ${style.box} ${disabled ? 'opacity-50' : ''}`}
    >
      {busy && <ActivityIndicator size="small" color={style.spinner} />}
      <Text className={`text-base font-semibold ${style.text}`}>{label}</Text>
    </Pressable>
  )
}
