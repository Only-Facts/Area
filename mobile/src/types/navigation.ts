export type Route =
  | { name: 'login' }
  | { name: 'register' }
  | { name: 'settings' }
  | { name: 'workflows' }
  | { name: 'workflow'; id: string }

export type Navigate = (route: Route) => void
