import type { Execution, Workflow, WorkflowInput } from '../types/api'
import { api } from './client'

export function fetchWorkflows() {
  return api<Workflow[]>('/workflows')
}

export function fetchWorkflow(id: string) {
  return api<Workflow>(`/workflows/${id}`)
}

export function saveWorkflow(input: WorkflowInput, id?: string) {
  return id
    ? api<Workflow>(`/workflows/${id}`, { method: 'PUT', json: input })
    : api<Workflow>('/workflows', { method: 'POST', json: input })
}

export function setWorkflowEnabled(id: string, enabled: boolean) {
  return api<Workflow>(`/workflows/${id}/enabled`, { method: 'PATCH', json: { enabled } })
}

export function deleteWorkflow(id: string) {
  return api<undefined>(`/workflows/${id}`, { method: 'DELETE' })
}

export function fetchExecutions(id: string) {
  return api<Execution[]>(`/workflows/${id}/executions`)
}
