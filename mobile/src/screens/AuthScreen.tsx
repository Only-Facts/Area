import { useState } from 'react'
import { Pressable, Text, View } from 'react-native'
import { login, register } from '../api/auth'
import Button from '../components/Button'
import Card from '../components/Card'
import Message from '../components/Message'
import Screen from '../components/Screen'
import TextField from '../components/TextField'
import type { Navigate } from '../types/navigation'

export default function AuthScreen({ mode, navigate }: { mode: 'login' | 'register'; navigate: Navigate }) {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<unknown>()
  const [hint, setHint] = useState('')

  async function submit() {
    if (!email.trim() || password.length < 8) {
      setHint('Enter your email and a password of at least 8 characters.')
      return
    }
    setHint('')
    setBusy(true)
    setError(undefined)
    try {
      if (mode === 'login') {
        await login({ email: email.trim(), password })
        return
      }
      await register({ email: email.trim(), password })
      setPassword('')
      setHint(`We sent a confirmation link to ${email.trim()}. Open it, then sign in.`)
      setBusy(false)
    } catch (failure) {
      setError(failure)
      setBusy(false)
    }
  }

  return (
    <Screen title={mode === 'login' ? 'Sign in' : 'Create account'}>
      <Text className="-mt-3 text-base text-muted">
        {mode === 'login'
          ? 'Welcome back. Your workflows are waiting.'
          : 'Connect services and automate the boring parts.'}
      </Text>
      <Card>
        <TextField
          label="Email"
          keyboardType="email-address"
          autoComplete="email"
          value={email}
          onChangeText={setEmail}
        />
        <TextField
          label="Password"
          secureTextEntry
          value={password}
          onChangeText={setPassword}
          autoComplete={mode === 'login' ? 'current-password' : 'new-password'}
        />
        <Message error={error} text={hint} />
        <Button label={mode === 'login' ? 'Sign in' : 'Create account'} busy={busy} onPress={() => void submit()} />
      </Card>
      <View className="items-center gap-1">
        <Pressable
          accessibilityRole="link"
          hitSlop={8}
          className="px-2 py-2 active:opacity-60"
          onPress={() => navigate({ name: mode === 'login' ? 'register' : 'login' })}
        >
          <Text className="text-center text-muted">
            {mode === 'login' ? 'No account? ' : 'Already registered? '}
            <Text className="font-semibold text-fg underline">{mode === 'login' ? 'Sign up' : 'Sign in'}</Text>
          </Text>
        </Pressable>
        <Pressable
          accessibilityRole="link"
          hitSlop={8}
          className="px-2 py-2 active:opacity-60"
          onPress={() => navigate({ name: 'settings' })}
        >
          <Text className="text-center text-sm text-subtle">Backend settings</Text>
        </Pressable>
      </View>
    </Screen>
  )
}
