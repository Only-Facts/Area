import { Navigate, Outlet, useLocation } from 'react-router-dom'
import LanguageSwitch from '../components/LanguageSwitch'
import Logo from '../components/Logo'
import { Panel } from '../components/ui'
import { useAccount } from '../hooks/useSession'

const publicWhileSignedIn = new Set(['/verify-email', '/auth/callback'])

export default function AuthLayout() {
  const account = useAccount()
  const location = useLocation()
  if (account.data && !publicWhileSignedIn.has(location.pathname)) return <Navigate to="/workflows" replace />
  return (
    <main className="mx-auto flex min-h-screen max-w-sm flex-col justify-center gap-8 px-4 py-12">
      <div className="flex items-center justify-between">
        <Logo className="size-10" />
        <LanguageSwitch />
      </div>
      <Panel className="p-6 sm:p-8">
        <Outlet />
      </Panel>
    </main>
  )
}
