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
