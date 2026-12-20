import type { Execution, Workflow } from '../types/api'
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

export function fetchExecutions(id: string) {
  return api<Execution[]>(`/workflows/${id}/executions`)
}
