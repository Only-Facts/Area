import type { ReactNode } from 'react'
import { View } from 'react-native'

export default function Card({ children }: { children: ReactNode }) {
  return <View className="gap-3 rounded-2xl border border-line bg-surface p-4">{children}</View>
}
