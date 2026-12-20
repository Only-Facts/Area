const baseUrl = (import.meta.env.VITE_API_BASE_URL ?? '').replace(/\/+$/, '')
const unsafeMethods = new Set(['POST', 'PUT', 'PATCH', 'DELETE'])

let csrf: Promise<{ headerName: string; token: string }> | null = null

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
  method?: 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE'
  json?: unknown
  signal?: AbortSignal
}

function loadCsrf() {
  csrf ??= request<{ headerName: string; token: string }>('/auth/csrf', {}, false).catch((error: unknown) => {
    csrf = null
    throw error
  })
  return csrf
}

async function request<T>(path: string, { method = 'GET', json, signal }: ApiOptions, withCsrf: boolean): Promise<T> {
  const headers = new Headers({ Accept: 'application/json' })
  if (json !== undefined) headers.set('Content-Type', 'application/json')
  if (withCsrf) {
    const { headerName, token } = await loadCsrf()
    headers.set(headerName, token)
  }
  const response = await fetch(`${baseUrl}/api/v1${path}`, {
    method,
    headers,
    signal,
    credentials: 'same-origin',
    body: json === undefined ? undefined : JSON.stringify(json),
  })
  if (response.status === 204 || response.status === 202) return undefined as T
  const body: unknown = await response.json().catch(() => undefined)
  if (response.ok) return body as T
  if (
    typeof body === 'object' &&
    body !== null &&
    'code' in body &&
    'message' in body &&
    typeof body.code === 'string' &&
    typeof body.message === 'string'
  ) {
    throw new ApiError(response.status, body.code, body.message)
  }
  throw new ApiError(response.status, 'REQUEST_FAILED', 'The request could not be completed.')
}

export async function api<T>(path: `/${string}`, options: ApiOptions = {}): Promise<T> {
  const withCsrf = unsafeMethods.has(options.method ?? 'GET')
  try {
    return await request<T>(path, options, withCsrf)
  } catch (error) {
    if (!withCsrf || !(error instanceof ApiError) || error.code !== 'FORBIDDEN') throw error
    csrf = null
    return request<T>(path, options, true)
  }
}

export function resetCsrf() {
  csrf = null
}
