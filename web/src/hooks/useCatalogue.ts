import { useQuery } from '@tanstack/react-query'
import { fetchConnections, fetchServices } from '../api/services'

export function useServices() {
  return useQuery({ queryKey: ['services'], queryFn: fetchServices, staleTime: 5 * 60_000 })
}

export function useConnections() {
  return useQuery({ queryKey: ['connections'], queryFn: fetchConnections })
}
