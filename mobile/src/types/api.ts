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

export interface Workflow {
  id: string
  name: string
  enabled: boolean
  action: Step
  reactions: Step[]
  condition: Condition | null
  lastError: string | null
  lastTriggeredAt: string | null
}

export type ExecutionStatus = 'PENDING' | 'RUNNING' | 'SUCCEEDED' | 'FAILED' | 'CANCELLED'
export type ReactionStatus = 'STARTED' | 'SUCCEEDED' | 'FAILED' | 'UNKNOWN'

export interface ReactionResult {
  stepId: string
  service: string
  operation: string
  status: ReactionStatus
  message: string | null
}

export interface Execution {
  id: string
  status: ExecutionStatus
  branch: 'TRUE' | 'FALSE' | null
  message: string | null
  trigger: Record<string, string>
  reactions: ReactionResult[]
  createdAt: string
}
