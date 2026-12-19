import { ArrowRight, Activity, Sparkles, Wrench } from 'lucide-react'
import { Link } from 'react-router-dom'
import Panel from '../components/common/Panel.jsx'
import ResourceState from '../components/common/ResourceState.jsx'
import StatusBadge from '../components/common/StatusBadge.jsx'
import SignalComparison from '../components/common/SignalComparison.jsx'
import TopologyGraph from '../components/topology/TopologyGraph.jsx'
import { usePlatform } from '../context/PlatformContext.jsx'
import { deviceName, formatDate, levelOf } from '../utils/format.js'

export default function Overview() {
  const { resources, refresh } = usePlatform()
  const logs = resources.logs.data || [], incidents = resources.incidents.data || [], decisions = resources.decisions.data || [], actions = resources.actions.data || []
  const latest = [...incidents].sort((a,b)=>new Date(b.openedAt||0)-new Date(a.openedAt||0))[0]
  const decision = latest && decisions.find(item => String(item.incidentId) === String(latest.id))
  const pending = actions.filter(item => /pending|awaiting|approval/i.test(item.status || ''))
  return <><section className="overview-hero reference-hero">
      <div className="hero-copy"><span className="ai-tag"><Sparkles size={14}/> Active incident analysis</span><h2>{latest ? `${deviceName(latest)} anomaly analysis` : 'Network anomaly analysis'}</h2><p>{latest?.reason || latest?.event || 'No incident analysis is currently available from Detection Service.'}</p><div className="hero-facts">{latest && <><span>{levelOf(latest.severity)}</span><span>{formatDate(latest.openedAt)}</span></>}</div><Link className="feature-link" to="/topology"><span className="topology-shortcut-icon"><i/><i/><i/><i/><i/></span><span><b>Network topology</b><small>Packet Tracer reference visualization</small></span><ArrowRight/></Link></div>
      <div className="hero-map"><TopologyGraph compact incidents={incidents} logs={logs}/></div>
      <div className="hero-metrics"><div className="hero-metric blue"><span>Live log ingestion rate</span><b>—</b><small>msg/s · not exposed</small></div><div className="hero-metric green"><span>AI confidence score</span><b>—</b><small>{decision ? 'Not included in decision API' : 'No linked decision'}</small></div><div className="hero-metric orange"><span>WARNING incidents</span><b>{resources.incidents.status==='success'?incidents.filter(x=>levelOf(x.severity)==='WARNING').length:'—'}</b><small>Threshold: not exposed by Detection API</small></div><div className="metric-note">Metrics unavailable from current Gateway contracts are not estimated.</div></div>
    </section>
    <div className="overview-grid reference-lower">
      <Panel title="Remediation & review queue" eyebrow="OPERATOR ACTIONS" action={<Link className="text-link" to="/remediation">Open queue <ArrowRight size={14}/></Link>}><ResourceState resource={resources.actions} label="actions" onRetry={()=>refresh('actions')} empty={!actions.length}><div className="queue-list">{actions.slice(0,5).map((item,index)=><Link to="/remediation" className="queue-row" key={item.id}><span className={`queue-number ${/complete|executed/i.test(item.status||'')?'done':''}`}>{/complete|executed/i.test(item.status||'')?'✓':index+1}</span><span className="queue-text"><b>{item.action||item.event||'Remediation action'}</b><small>{deviceName(item)} · Incident {item.incidentId ?? '—'}</small></span><StatusBadge value={item.status}/></Link>)}</div></ResourceState></Panel>
      <Panel title="Rule & signal comparison" eyebrow="OBSERVED LOG SIGNALS"><SignalComparison logs={logs}/><ResourceState resource={resources.logs} label="logs" onRetry={()=>refresh('logs')} empty={!logs.length}/></Panel>
    </div>
  </>
}
