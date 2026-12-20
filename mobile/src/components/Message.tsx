import { Text, View } from 'react-native'
import { errorMessage } from '../api/client'

export default function Message({ error, text }: { error?: unknown; text?: string }) {
  if (error) {
    return (
      <View accessibilityLiveRegion="polite" className="rounded-xl border border-danger/25 bg-danger/5 px-4 py-3">
        <Text className="text-sm text-danger">{errorMessage(error)}</Text>
      </View>
    )
  }
  if (text)
    return (
      <Text accessibilityLiveRegion="polite" className="text-sm text-muted">
        {text}
      </Text>
    )
  return null
}
