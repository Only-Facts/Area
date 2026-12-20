import type { ExpoConfig } from 'expo/config'

const allowHttp = process.env.EXPO_PUBLIC_ALLOW_HTTP === 'true'

const config: ExpoConfig = {
  name: 'AREA',
  slug: 'area',
  version: '0.1.0',
  platforms: ['android'],
  userInterfaceStyle: 'dark',
  android: {
    package: 'org.onlyfacts.area',
  },
  plugins: ['expo-secure-store', ['expo-build-properties', { android: { usesCleartextTraffic: allowHttp } }]],
}

export default config
