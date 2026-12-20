import { useQuery } from '@tanstack/react-query'
import { fetchAccount, fetchProviders } from '../api/auth'

export function useAccount() {
  return useQuery({ queryKey: ['account'], queryFn: fetchAccount, staleTime: Infinity, retry: false })
}

export function useProviders() {
  return useQuery({ queryKey: ['providers'], queryFn: fetchProviders, staleTime: Infinity })
}
