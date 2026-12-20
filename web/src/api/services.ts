import type { Connection, Service } from '../types/api'
import { api } from './client'

export async function fetchServices({ signal }: { signal?: AbortSignal } = {}) {
  const catalogue = await api<{ services: Service[] }>('/services', { signal })
  return catalogue.services
}

export function fetchConnections() {
  return api<Connection[]>('/connections')
}

export function connect(service: string, secret: string) {
  return api<Connection>(`/connections/${encodeURIComponent(service)}`, { method: 'PUT', json: { secret } })
}

export function disconnect(service: string) {
  return api<undefined>(`/connections/${encodeURIComponent(service)}`, { method: 'DELETE' })
}

export function authorizeGithub() {
  return api<{ url: string }>('/connections/github/oauth', { method: 'POST' })
}
