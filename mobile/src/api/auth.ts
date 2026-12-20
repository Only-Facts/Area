import { api, session } from './client'

interface Credentials {
  email: string
  password: string
}

export async function login(credentials: Credentials) {
  const { accessToken } = await api<{ accessToken: string }>('/auth/login', { method: 'POST', json: credentials })
  await session.setToken(accessToken)
}

export async function register(credentials: Credentials) {
  await api('/auth/register', { method: 'POST', json: credentials })
}

export function logout() {
  return session.setToken(null)
}

export async function checkBackend(baseUrl: string) {
  try {
    const providers = await api<{ google?: unknown }>('/auth/providers', { baseUrl })
    return typeof providers.google === 'boolean'
  } catch {
    return false
  }
}
