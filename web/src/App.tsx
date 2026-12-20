import { Link, Navigate, Route, Routes } from 'react-router-dom'

export default function App() {
  return (
    <Routes>
      <Route index element={<Navigate to="/workflows" replace />} />
      <Route path="/workflows" element={<h1>Workflows</h1>} />
      <Route path="*" element={<Link to="/workflows">Go to your workflows</Link>} />
    </Routes>
  )
}
