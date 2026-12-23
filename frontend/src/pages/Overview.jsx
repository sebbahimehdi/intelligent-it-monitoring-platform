import { ArrowRight, Bot, FileText, Radio, RefreshCw, ShieldAlert } from 'lucide-react'
import { Link } from 'react-router-dom'
import Panel from '../components/common/Panel.jsx'
import KpiCard from '../components/common/KpiCard.jsx'
import ResourceState from '../components/common/ResourceState.jsx'
import StatusBadge from '../components/common/StatusBadge.jsx'
import TopologyGraph from '../components/topology/TopologyGraph.jsx'
import { usePlatform } from '../context/PlatformContext.jsx'
import { deviceName, formatDate, incidentIdLabel, levelOf } from '../utils/format.js'
import './noc-dashboard.css'

export default function Overview() {
  const { resources, refresh } = usePlatform()
  const logs=resources.logs.data||[], incidents=resources.incidents.data||[], decisions=resources.decisions.data||[], actions=resources.actions.data||[]
  const latest=[...incidents].sort((a,b)=>new Date(b.openedAt||0)-new Date(a.openedAt||0))[0]
  const decision=latest&&decisions.find(item=>String(item.incidentId)===String(latest.id))
  const action=latest&&actions.find(item=>String(item.incidentId)===String(latest.id))
  const evidence=latest?logs.filter(log=>deviceName(log).toLowerCase()===deviceName(latest).toLowerCase()):[]
  const warningCount=incidents.filter(item=>levelOf(item.severity)==='WARNING').length
  const criticalCount=incidents.filter(item=>levelOf(item.severity)==='CRITICAL').length

  return <div className="noc-overview">
    <header className="noc-page-heading"><div><span className="eyebrow">NETWORK OPERATIONS CENTER</span><h1>Infrastructure overview</h1><p>Service data from the API Gateway <span>/</span> {resources.gateway.status==='success'?'Gateway checked '+formatDate(resources.gateway.updatedAt):'Gateway connection unavailable'}</p></div><button className="noc-refresh" onClick={()=>refresh()} aria-label="Refresh dashboard data"><RefreshCw size={15}/> Refresh</button></header>

    <section className="noc-kpi-grid" aria-label="Platform indicators">
      <KpiCard kind="health" label="NETWORK HEALTH" value="—" detail="Device health telemetry unavailable" tone="baseline"/>
      <KpiCard kind="incidents" label="DETECTED INCIDENTS" value={resources.incidents.status==='success'?String(incidents.length).padStart(2,'0'):'—'} detail={`${criticalCount} critical · ${warningCount} warning · lifecycle status unavailable`} tone={criticalCount?'anomaly':'baseline'}/>
      <KpiCard kind="events" label="EVENTS / MIN" value="—" detail="Ingestion rate is not exposed by the API" tone="baseline"/>
      <KpiCard kind="latency" label="AVG. LATENCY" value="—" detail="Latency telemetry unavailable" tone="baseline"/>
    </section>

    <section className="noc-workspace">
      <Panel title="Live network topology" eyebrow="INTERACTIVE INFRASTRUCTURE MAP" className="noc-topology-panel" action={<div className="noc-legend"><span><i className="healthy-dot"/>Healthy</span><span><i className="anomaly-dot"/>Anomaly</span><span><i className="baseline-dot"/>Baseline</span></div>}>
        <TopologyGraph incidents={incidents} logs={logs}/>
      </Panel>
      <aside className="noc-side-stack">
        <Panel title="Incident analysis" eyebrow="LATEST DETECTION" className="noc-incident-panel" action={latest&&<StatusBadge value={latest.severity}/> }>
          <ResourceState resource={resources.incidents} label="incident data" onRetry={()=>refresh('incidents')} empty={!latest}/>
          {latest&&<div className="noc-incident-content"><h2>{latest.event||latest.reason||'Detected incident'}</h2><p className="noc-subline">{deviceName(latest)} <span>·</span> {incidentIdLabel(latest.id)}</p><div className="noc-separator"/><dl className="noc-definition-list"><div><dt>Probable cause</dt><dd>{latest.reason||'Not supplied by Detection Service'}</dd></div><div><dt>Decision confidence</dt><dd>{decision?.confidence ?? 'Not provided by AI Agent API'}</dd></div><div><dt>Evidence</dt><dd>{evidence.length} matching device log{evidence.length===1?'':'s'}</dd></div><div><dt>Detected</dt><dd>{formatDate(latest.openedAt)}</dd></div></dl></div>}
          <Link to="/incidents" className="noc-panel-link">Incident records <ArrowRight size={14}/></Link>
        </Panel>
        <Panel title="AI response" eyebrow="REMEDIATION ADVISORY" action={<span className={`noc-ready ${decision?'':'unavailable'}`}><i/>{decision?'DECISION READY':'NO DECISION'}</span>} className="noc-ai-panel">
          <ResourceState resource={resources.decisions} label="AI decision" onRetry={()=>refresh('decisions')} empty={!decision}/>
          {decision&&<div className="noc-ai-content"><span className="noc-overline">Recommended action</span><h2>{decision.action||'No action supplied'}</h2><p>{decision.diagnosis||'No diagnosis supplied.'}</p><small>{decision.device||deviceName(latest)} {decision.status&&<>· <StatusBadge value={decision.status}/></>}</small><div className="noc-action-buttons"><Link className="noc-button primary" to={action?'/remediation':'/ai-analysis'}>{action?'Review action':'Review decision'}</Link><Link className="noc-button secondary" to="/logs"><FileText size={14}/> View evidence</Link></div></div>}
        </Panel>
      </aside>
    </section>

    <section className="noc-bottom-grid">
      <Panel title="Recent network events" eyebrow="MONITORING SERVICE" action={<Link className="noc-panel-link" to="/logs">All evidence <ArrowRight size={13}/></Link>}>
        <ResourceState resource={resources.logs} label="logs" onRetry={()=>refresh('logs')} empty={!logs.length}/>
        {!!logs.length&&<div className="noc-event-list">{logs.slice(0,4).map(log=><div className="noc-event" key={log.id}><span className="noc-event-icon"><Radio size={14}/></span><span className="noc-event-copy"><b>{log.message||'Network event'}</b><small>{deviceName(log)} · {formatDate(log.eventTimestamp||log.receivedAt)}</small></span><StatusBadge value={log.level}/></div>)}</div>}
      </Panel>
      <Panel title="Response history" eyebrow="REMEDIATION SERVICE" action={<Link className="noc-panel-link" to="/remediation">Action history <ArrowRight size={13}/></Link>}>
        <ResourceState resource={resources.actions} label="remediation actions" onRetry={()=>refresh('actions')} empty={!actions.length}/>
        {!!actions.length&&<div className="noc-event-list">{actions.slice(0,4).map(item=><div className="noc-event" key={item.id}><span className="noc-event-icon response"><Bot size={14}/></span><span className="noc-event-copy"><b>{item.action||item.event||'Remediation action'}</b><small>{item.device||'Device unavailable'} · {formatDate(item.updatedAt||item.createdAt)}</small></span><StatusBadge value={item.status}/></div>)}</div>}
      </Panel>
      <Panel title="Incident timeline" eyebrow="DETECTION SERVICE" action={<ShieldAlert size={16} className="noc-section-icon"/>}>
        <ResourceState resource={resources.incidents} label="incidents" onRetry={()=>refresh('incidents')} empty={!incidents.length}/>
        {!!incidents.length&&<div className="noc-event-list">{[...incidents].sort((a,b)=>new Date(b.openedAt||0)-new Date(a.openedAt||0)).slice(0,4).map(item=><Link className="noc-event timeline" to={`/incidents/${item.id}`} key={item.id}><span className={`timeline-dot ${levelOf(item.severity).toLowerCase()}`}/><span className="noc-event-copy"><b>{item.event||item.reason||'Incident detected'}</b><small>{deviceName(item)} · {formatDate(item.openedAt)}</small></span><StatusBadge value={item.severity}/></Link>)}</div>}
      </Panel>
    </section>
  </div>
}
