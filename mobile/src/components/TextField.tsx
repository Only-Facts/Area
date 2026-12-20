import { useState } from 'react'
import { Text, TextInput, View, type TextInputProps } from 'react-native'
import palette from '../theme'

interface Props extends Omit<TextInputProps, 'className'> {
  label: string
}

export default function TextField({ label, multiline, onFocus, onBlur, ...props }: Props) {
  const [focused, setFocused] = useState(false)
  return (
    <View className="gap-1.5">
      <Text className="text-sm font-medium text-muted">{label}</Text>
      <TextInput
        accessibilityLabel={label}
        autoCapitalize="none"
        autoCorrect={false}
        multiline={multiline}
        placeholderTextColor={palette.subtle}
        selectionColor={palette.accent}
        cursorColor={palette.fg}
        onFocus={(event) => {
          setFocused(true)
          onFocus?.(event)
        }}
        onBlur={(event) => {
          setFocused(false)
          onBlur?.(event)
        }}
        className={`rounded-xl border bg-canvas px-4 py-3 text-base text-fg ${focused ? 'border-fg' : 'border-line-strong'} ${multiline ? 'min-h-24' : ''}`}
        textAlignVertical={multiline ? 'top' : 'center'}
        {...props}
      />
    </View>
  )
}
