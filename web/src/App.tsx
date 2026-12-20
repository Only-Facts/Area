import { Navigate, Route, Routes } from 'react-router-dom'
import { useI18n } from './i18n/context'
import AppLayout from './layouts/AppLayout'
import NotFoundPage from './pages/NotFoundPage'

function WorkflowsHeading() {
  const { t } = useI18n()
  return <h1 className="text-2xl font-semibold">{t('nav.workflows')}</h1>
}

export default function App() {
  return (
    <Routes>
      <Route index element={<Navigate to="/workflows" replace />} />
      <Route element={<AppLayout />}>
        <Route path="/workflows" element={<WorkflowsHeading />} />
      </Route>
      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  )
}
