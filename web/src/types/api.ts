export type FieldType = 'TEXT' | 'TEXTAREA' | 'NUMBER' | 'TIME'

export interface Field {
  name: string
  label: string
  type: FieldType
  required: boolean
  pattern: string | null
  min: number | null
  max: number | null
}

export interface Operation {
  name: string
  description: string
  fields: Field[]
  variables: string[]
}

export interface Service {
  name: string
  displayName: string
  description: string
  credentialLabel: string | null
  actions: Operation[]
  reactions: Operation[]
}

export interface Step {
  id?: string | null
  service: string
  operation: string
  params: Record<string, string>
}

export type ConditionOperator = 'EQUALS' | 'NOT_EQUALS' | 'CONTAINS' | 'GREATER_THAN' | 'LESS_THAN' | 'EXISTS'

export interface Condition {
  left: string
  operator: ConditionOperator
  right: string
  whenTrue: Step[]
  whenFalse: Step[]
}

export interface WorkflowDefinition {
  action: Step
  reactions: Step[]
  condition: Condition | null
}

export interface WorkflowInput extends WorkflowDefinition {
  name: string
  enabled: boolean
}

export interface Workflow extends WorkflowInput {
  id: string
  lastError: string | null
  lastTriggeredAt: string | null
  createdAt: string
  updatedAt: string
}

export interface Connection {
  service: string
  connectedAt: string
}

export type ExecutionStatus = 'PENDING' | 'RUNNING' | 'SUCCEEDED' | 'FAILED' | 'CANCELLED'
export type ReactionStatus = 'STARTED' | 'SUCCEEDED' | 'FAILED' | 'UNKNOWN'

export interface ReactionResult {
  stepId: string
  service: string
  operation: string
  status: ReactionStatus
  message: string | null
  startedAt: string
  finishedAt: string | null
}

export interface Execution {
  id: string
  status: ExecutionStatus
  branch: 'TRUE' | 'FALSE' | null
  message: string | null
  trigger: Record<string, string>
  reactions: ReactionResult[]
  createdAt: string
  startedAt: string | null
  finishedAt: string | null
}

export interface Account {
  id: string
  email: string
  emailVerified: boolean
  createdAt: string
}

export interface AuthProviders {
  google: boolean
  githubOAuth: boolean
}
