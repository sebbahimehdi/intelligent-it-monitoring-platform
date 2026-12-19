import { AlertTriangle, LoaderCircle, RefreshCw, Radio } from 'lucide-react'

export default function ResourceState({ resource, refresh, onRetry, noun, label, empty = false, compact = false, children }) {
  const name = label || noun || 'data'
  if (!resource || resource.status === 'loading') {
    return <div className={`resource-state ${compact ? 'resource-state-compact' : ''}`}><LoaderCircle className="spin" size={20} /><span>Loading {name}…</span></div>
  }
  if (resource.status === 'error') {
    return (
      <div className={`resource-state resource-error ${compact ? 'resource-state-compact' : ''}`}>
        <AlertTriangle size={19} />
        <div><strong>Couldn’t load {name}</strong><small>{resource.error}</small></div>
        {(onRetry || refresh) && <button className="button button-subtle button-small" onClick={onRetry || refresh}><RefreshCw size={14} /> Retry</button>}
      </div>
    )
  }
  if (empty) return <div className={`resource-state resource-empty ${compact ? 'resource-state-compact' : ''}`}><Radio size={19} /><span>No {name} have been reported by the Gateway yet.</span></div>
  return children || null
}
