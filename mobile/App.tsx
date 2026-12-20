import { useEffect, useState } from 'react'
import { ActivityIndicator, BackHandler, View } from 'react-native'
import { SafeAreaProvider } from 'react-native-safe-area-context'
import palette from './src/theme'
import { logout } from './src/api/auth'
import { session } from './src/api/client'
import Button from './src/components/Button'
import Screen from './src/components/Screen'
import { useSession } from './src/hooks/useSession'
import AuthScreen from './src/screens/AuthScreen'
import SettingsScreen from './src/screens/SettingsScreen'
import type { Route } from './src/types/navigation'

const publicRoutes = new Set<Route['name']>(['login', 'register', 'settings'])

function Router() {
  const { ready, token } = useSession()
  const [route, setRoute] = useState<Route>({ name: 'workflows' })
  const home: Route = token ? { name: 'workflows' } : { name: 'login' }
  const current = token
    ? route.name === 'login' || route.name === 'register'
      ? home
      : route
    : publicRoutes.has(route.name)
      ? route
      : home
  const atHome = current.name === home.name

  useEffect(() => {
    void session.load()
  }, [])

  useEffect(() => {
    const subscription = BackHandler.addEventListener('hardwareBackPress', () => {
      if (atHome) return false
      setRoute(token ? { name: 'workflows' } : { name: 'login' })
      return true
    })
    return () => subscription.remove()
  }, [atHome, token])

  const back = () => setRoute(home)

  if (!ready) {
    return (
      <View className="flex-1 items-center justify-center bg-canvas">
        <ActivityIndicator color={palette.fg} />
      </View>
    )
  }
  switch (current.name) {
    case 'login':
    case 'register':
      return <AuthScreen key={current.name} mode={current.name} navigate={setRoute} />
    case 'settings':
      return <SettingsScreen onBack={back} />
    default:
      return (
        <Screen
          title="Workflows"
          actions={<Button label="Settings" variant="secondary" onPress={() => setRoute({ name: 'settings' })} />}
        >
          <Button label="Sign out" variant="danger" onPress={() => void logout()} />
        </Screen>
      )
  }
}

export default function App() {
  return (
    <SafeAreaProvider>
      <Router />
    </SafeAreaProvider>
  )
}
