import type { Workflow } from '../types/api'
import { api } from './client'

export function fetchWorkflows() {
  return api<Workflow[]>('/workflows')
}

export function fetchWorkflow(id: string) {
  return api<Workflow>(`/workflows/${id}`)
}

export function setWorkflowEnabled(id: string, enabled: boolean) {
  return api<Workflow>(`/workflows/${id}/enabled`, { method: 'PATCH', json: { enabled } })
}

export function deleteWorkflow(id: string) {
  return api<undefined>(`/workflows/${id}`, { method: 'DELETE' })
}
