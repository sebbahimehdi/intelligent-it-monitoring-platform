import { Activity, AlertTriangle, Clock3, Network } from 'lucide-react'

const icons = { health: Network, incidents: AlertTriangle, events: Activity, latency: Clock3 }
export default function KpiCard({ label, value, detail, tone = 'baseline', kind }) {
  const Icon = icons[kind] || Activity
  return <article className={`noc-kpi ${tone}`}>
    <div className="noc-kpi-label"><span>{label}</span><Icon size={16} aria-hidden="true"/></div>
    <strong>{value}</strong>
    <small>{detail}</small>
  </article>
}
