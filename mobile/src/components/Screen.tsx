import type { ReactNode } from 'react'
import { Pressable, ScrollView, StatusBar, Text, View } from 'react-native'
import { SafeAreaView } from 'react-native-safe-area-context'

interface Props {
  title: string
  onBack?: () => void
  actions?: ReactNode
  children: ReactNode
}

export default function Screen({ title, onBack, actions, children }: Props) {
  return (
    <SafeAreaView className="flex-1 bg-canvas">
      <StatusBar barStyle="light-content" />
      <ScrollView keyboardShouldPersistTaps="handled" contentContainerClassName="gap-5 px-5 pb-12 pt-4">
        {onBack && (
          <Pressable
            accessibilityRole="button"
            accessibilityLabel="Back"
            hitSlop={12}
            onPress={onBack}
            className="-ml-1 self-start rounded-lg px-1 py-2 active:opacity-60"
          >
            <Text className="text-base text-muted">‹ Back</Text>
          </Pressable>
        )}
        <View className="flex-row flex-wrap items-center justify-between gap-3 pt-2">
          <Text accessibilityRole="header" className="text-3xl font-semibold tracking-tight text-fg">
            {title}
          </Text>
          {actions}
        </View>
        {children}
      </ScrollView>
    </SafeAreaView>
  )
}
