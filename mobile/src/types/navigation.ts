export type Route =
  | { name: 'login' }
  | { name: 'register' }
  | { name: 'settings' }
  | { name: 'workflows' }

export type Navigate = (route: Route) => void
