import { useMutation, useQueryClient } from '@tanstack/react-query'
import { Navigate, NavLink, Outlet } from 'react-router-dom'
import { logout } from '../api/auth'
import LanguageSwitch from '../components/LanguageSwitch'
import Logo from '../components/Logo'
import { Button } from '../components/ui'
import { useAccount } from '../hooks/useSession'
import { useI18n } from '../i18n/context'

const linkBase = 'rounded-md px-3 py-1.5 text-sm font-medium transition-colors duration-150'
const linkClass = ({ isActive }: { isActive: boolean }) =>
  `${linkBase} ${isActive ? 'bg-raised text-fg' : 'text-muted hover:text-fg'}`

export default function AppLayout() {
  const { t } = useI18n()
  const queryClient = useQueryClient()
  const account = useAccount()
  const signOut = useMutation({
    mutationFn: logout,
    onSettled: () => {
      queryClient.clear()
      queryClient.setQueryData(['account'], null)
    },
  })
  if (account.isPending) {
    return (
      <p role="status" className="p-10 text-sm text-muted">
        {t('common.loading')}
      </p>
    )
  }
  if (!account.data) return <Navigate to="/login" replace />
  return (
    <>
      <header className="sticky top-0 z-10 border-b border-line bg-canvas/80 backdrop-blur-md">
        <nav className="mx-auto flex h-14 max-w-7xl items-center gap-1 px-4 sm:px-6" aria-label="Main navigation">
          <NavLink
            to="/workflows"
            className="mr-3 rounded-lg transition-transform duration-150 ease-out motion-safe:active:scale-[0.94]"
          >
            <Logo />
          </NavLink>
          <NavLink to="/workflows" className={linkClass}>
            {t('nav.workflows')}
          </NavLink>
          <NavLink to="/services" className={linkClass}>
            {t('nav.services')}
          </NavLink>
          <a href="/client.apk" className={`${linkBase} hidden text-muted hover:text-fg sm:block`}>
            {t('nav.android')}
          </a>
          <div className="ml-auto flex items-center gap-2">
            <LanguageSwitch />
            <Button size="sm" variant="ghost" loading={signOut.isPending} onClick={() => signOut.mutate()}>
              {t('nav.signOut')}
            </Button>
          </div>
        </nav>
      </header>
      <main className="mx-auto max-w-7xl px-4 py-10 sm:px-6">
        <Outlet />
      </main>
    </>
  )
}
