import { useCallback, useEffect, useState } from 'react'

interface Resource<T> {
  data?: T
  error?: unknown
  loading: boolean
}

export function useResource<T>(load: () => Promise<T>) {
  const [resource, setResource] = useState<Resource<T>>({ loading: true })

  const reload = useCallback(
    () =>
      load().then(
        (data) => setResource({ data, loading: false }),
        (error: unknown) => setResource((current) => ({ ...current, error, loading: false })),
      ),
    [load],
  )

  useEffect(() => {
    let active = true
    load().then(
      (data) => {
        if (active) setResource({ data, loading: false })
      },
      (error: unknown) => {
        if (active) setResource({ error, loading: false })
      },
    )
    return () => {
      active = false
    }
  }, [load])

  return { ...resource, reload }
}
