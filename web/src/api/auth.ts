import type { Account, AuthProviders } from '../types/api'
import { api, ApiError, resetCsrf } from './client'

interface Credentials {
  email: string
  password: string
}

export async function login(credentials: Credentials) {
  const account = await api<Account>('/auth/session', { method: 'POST', json: credentials })
  resetCsrf()
  return account
}

export function register(credentials: Credentials) {
  return api<Account>('/auth/register', { method: 'POST', json: credentials })
}

export function verifyEmail(token: string) {
  return api<undefined>('/auth/verify-email', { method: 'POST', json: { token } })
}

export function resendVerification(email: string) {
  return api<undefined>('/auth/verification-email', { method: 'POST', json: { email } })
}

export async function exchangeLoginCode(code: string) {
  const account = await api<Account>('/auth/session/oauth', { method: 'POST', json: { token: code } })
  resetCsrf()
  return account
}

export async function logout() {
  await api<undefined>('/auth/session', { method: 'DELETE' })
  resetCsrf()
}

export function fetchProviders() {
  return api<AuthProviders>('/auth/providers')
}

export async function fetchAccount() {
  try {
    return await api<Account>('/account/me')
  } catch (error) {
    if (error instanceof ApiError && error.status === 401) return null
    throw error
  }
}

export const googleLoginUrl = '/oauth2/authorization/google'
