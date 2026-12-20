import * as SecureStore from 'expo-secure-store'

const urlKey = 'area.backendUrl'
const tokenKey = 'area.token'

export interface SessionState {
  ready: boolean
  baseUrl: string
  token: string | null
}

let state: SessionState = { ready: false, baseUrl: '', token: null }
const listeners = new Set<() => void>()

function update(next: Partial<SessionState>) {
  state = { ...state, ...next }
  listeners.forEach((listener) => listener())
}

export const httpAllowed = __DEV__ || process.env.EXPO_PUBLIC_ALLOW_HTTP === 'true'

export function normalizeBackendUrl(value: string) {
  const url = new URL(value.trim())
  const supportedProtocol = url.protocol === 'https:' || (httpAllowed && url.protocol === 'http:')
  if (!supportedProtocol || url.username || url.password || url.search || url.hash) {
    throw new Error('Invalid backend URL')
  }
  return `${url.origin}${url.pathname.replace(/\/+$/, '')}`
}

function configuredBackendUrl() {
  const configured = process.env.EXPO_PUBLIC_BACKEND_URL
  if (configured) return configured
  return __DEV__ ? 'http://10.0.2.2:8080' : ''
}

function defaultBackendUrl(stored: string | null) {
  try {
    return normalizeBackendUrl(stored ?? configuredBackendUrl())
  } catch {
    return ''
  }
}

export const session = {
  get: () => state,
  subscribe(listener: () => void) {
    listeners.add(listener)
    return () => {
      listeners.delete(listener)
    }
  },
  async load() {
    const [storedUrl, token] = await Promise.all([
      SecureStore.getItemAsync(urlKey).catch(() => null),
      SecureStore.getItemAsync(tokenKey).catch(() => null),
    ])
    update({ ready: true, baseUrl: defaultBackendUrl(storedUrl), token })
  },
  async setToken(token: string | null) {
    if (token) await SecureStore.setItemAsync(tokenKey, token)
    else await SecureStore.deleteItemAsync(tokenKey)
    update({ token })
  },
  async setBaseUrl(baseUrl: string) {
    await SecureStore.setItemAsync(urlKey, baseUrl)
    update({ baseUrl })
  },
}

export class ApiError extends Error {
  readonly status: number
  readonly code: string

  constructor(status: number, code: string, message: string) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.code = code
  }
}

interface ApiOptions {
  method?: 'GET' | 'POST' | 'PATCH'
  json?: unknown
  baseUrl?: string
}

export async function api<T>(
  path: `/${string}`,
  { method = 'GET', json, baseUrl = state.baseUrl }: ApiOptions = {},
): Promise<T> {
  if (!baseUrl) throw new ApiError(0, 'NO_BACKEND', 'Set the backend URL in Settings first.')
  const controller = new AbortController()
  const timeout = setTimeout(() => controller.abort(), 10_000)
  const headers: Record<string, string> = { Accept: 'application/json' }
  if (state.token) headers.Authorization = `Bearer ${state.token}`
  if (json !== undefined) headers['Content-Type'] = 'application/json'

  let response: Response
  try {
    response = await fetch(`${baseUrl}/api/v1${path}`, {
      method,
      headers,
      signal: controller.signal,
      body: json === undefined ? undefined : JSON.stringify(json),
    })
  } catch {
    throw new ApiError(0, 'UNREACHABLE', 'Couldn’t reach AREA. Check the backend URL in Settings.')
  } finally {
    clearTimeout(timeout)
  }
  if (response.status === 204) return undefined as T
  const body: unknown = await response.json().catch(() => undefined)
  if (response.ok) return body as T
  if (response.status === 401 && state.token) await session.setToken(null)
  throw new ApiError(
    response.status,
    errorField(body, 'code') ?? 'REQUEST_FAILED',
    errorField(body, 'message') ?? 'The request could not be completed.',
  )
}

function errorField(body: unknown, name: 'code' | 'message') {
  if (typeof body !== 'object' || body === null) return null
  const value: unknown = Reflect.get(body, name)
  return typeof value === 'string' ? value : null
}

export function errorMessage(error: unknown) {
  return error instanceof ApiError ? error.message : 'Something went wrong. Try again.'
}
