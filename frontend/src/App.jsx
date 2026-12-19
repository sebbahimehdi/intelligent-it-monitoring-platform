import { lazy, Suspense } from 'react'
import { Navigate, Route, Routes } from 'react-router-dom'

const AppShell = lazy(() => import('./components/layout/AppShell.jsx'))
const Overview = lazy(() => import('./pages/Overview.jsx'))
const Incidents = lazy(() => import('./pages/Incidents.jsx'))
const IncidentDetails = lazy(() => import('./pages/IncidentDetails.jsx'))
const Topology = lazy(() => import('./pages/Topology.jsx'))
const Logs = lazy(() => import('./pages/Logs.jsx'))
const AIAnalysis = lazy(() => import('./pages/AIAnalysis.jsx'))
const Remediation = lazy(() => import('./pages/Remediation.jsx'))
const Notifications = lazy(() => import('./pages/Notifications.jsx'))
const Reports = lazy(() => import('./pages/Reports.jsx'))
const Settings = lazy(() => import('./pages/Settings.jsx'))

export default function App() {
  return (
    <Suspense fallback={<div className="route-loading"><span className="spin"/> Loading console…</div>}>
    <Routes>
      <Route element={<AppShell />}>
        <Route index element={<Overview />} />
        <Route path="incidents" element={<Incidents />} />
        <Route path="incidents/:id" element={<IncidentDetails />} />
        <Route path="topology" element={<Topology />} />
        <Route path="logs" element={<Logs />} />
        <Route path="ai-analysis" element={<AIAnalysis />} />
        <Route path="remediation" element={<Remediation />} />
        <Route path="notifications" element={<Notifications />} />
        <Route path="reports" element={<Reports />} />
        <Route path="settings" element={<Settings />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Route>
    </Routes>
    </Suspense>
  )
}
