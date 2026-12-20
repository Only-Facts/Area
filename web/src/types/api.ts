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

export interface Connection {
  service: string
  connectedAt: string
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
