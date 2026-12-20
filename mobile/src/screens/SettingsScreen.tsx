import { useState } from 'react'
import { View } from 'react-native'
import { checkBackend } from '../api/auth'
import { httpAllowed, normalizeBackendUrl, session } from '../api/client'
import Button from '../components/Button'
import Message from '../components/Message'
import Screen from '../components/Screen'
import TextField from '../components/TextField'

export default function SettingsScreen({ onBack }: { onBack: () => void }) {
  const [url, setUrl] = useState(session.get().baseUrl)
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)

  async function save() {
    let backendUrl: string
    try {
      backendUrl = normalizeBackendUrl(url)
    } catch {
      setMessage(
        httpAllowed ? 'Enter a backend URL beginning with http:// or https://.' : 'Enter an HTTPS backend URL.',
      )
      return
    }
    setBusy(true)
    setMessage('Checking connection…')
    try {
      await session.setBaseUrl(backendUrl)
      setUrl(backendUrl)
      setMessage((await checkBackend(backendUrl)) ? 'Connected to AREA.' : 'Address saved. Couldn’t connect to AREA.')
    } catch {
      setMessage('Couldn’t save the address.')
    } finally {
      setBusy(false)
    }
  }

  return (
    <Screen title="Settings" onBack={onBack}>
      <View className="gap-4">
        <TextField
          label="Backend URL"
          keyboardType="url"
          placeholder="https://area.example"
          value={url}
          editable={!busy}
          onChangeText={(value) => {
            setUrl(value)
            setMessage('')
          }}
        />
        <Button label="Save and check connection" disabled={busy} onPress={() => void save()} />
        <Message text={message} />
        {httpAllowed && (
          <Message text="Development connectivity build: plain HTTP backends are allowed. Production builds require HTTPS." />
        )}
      </View>
    </Screen>
  )
}
