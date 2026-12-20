import { useSyncExternalStore } from 'react'
import { session } from '../api/client'

export function useSession() {
  return useSyncExternalStore(
    (listener) => session.subscribe(listener),
    () => session.get(),
  )
}
