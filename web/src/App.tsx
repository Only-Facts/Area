import { Navigate, Route, Routes } from 'react-router-dom'
import { useI18n } from './i18n/context'
import AppLayout from './layouts/AppLayout'
import AuthLayout from './layouts/AuthLayout'
import AuthCallbackPage from './pages/AuthCallbackPage'
import LoginPage from './pages/LoginPage'
import NotFoundPage from './pages/NotFoundPage'
import RegisterPage from './pages/RegisterPage'
import ServicesPage from './pages/ServicesPage'
import VerifyEmailPage from './pages/VerifyEmailPage'

function WorkflowsHeading() {
  const { t } = useI18n()
  return <h1 className="text-2xl font-semibold">{t('nav.workflows')}</h1>
}

export default function App() {
  return (
    <Routes>
      <Route index element={<Navigate to="/workflows" replace />} />
      <Route element={<AuthLayout />}>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/verify-email" element={<VerifyEmailPage />} />
        <Route path="/auth/callback" element={<AuthCallbackPage />} />
      </Route>
      <Route element={<AppLayout />}>
        <Route path="/workflows" element={<WorkflowsHeading />} />
        <Route path="/services" element={<ServicesPage />} />
      </Route>
      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  )
}
