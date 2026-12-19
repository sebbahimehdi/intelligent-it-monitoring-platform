import { lazy, Suspense } from 'react'
import { Network } from 'lucide-react'

const NetworkTopology3D = lazy(() => import('./NetworkTopology3D.jsx'))

export default function TopologyGraph({ incidents = [], logs = [], compact = false }) {
  return <div className={`topology-wrap ${compact ? 'compact' : ''}`}>
    <div className="topology-caption"><span><Network size={14}/> Packet Tracer reference layout</span><small>Device placement is illustrative; live discovery is not exposed by the API</small></div>
    <Suspense fallback={<div className="topology-3d-fallback">Loading interactive network scene…</div>}>
      <NetworkTopology3D incidents={incidents} logs={logs}/>
    </Suspense>
  </div>
}
