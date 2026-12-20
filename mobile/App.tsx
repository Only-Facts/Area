import { Text } from 'react-native'
import { SafeAreaProvider, SafeAreaView } from 'react-native-safe-area-context'

export default function App() {
  return (
    <SafeAreaProvider>
      <SafeAreaView className="flex-1 items-center justify-center bg-canvas">
        <Text accessibilityRole="header" className="text-3xl font-semibold text-fg">
          AREA
        </Text>
      </SafeAreaView>
    </SafeAreaProvider>
  )
}
