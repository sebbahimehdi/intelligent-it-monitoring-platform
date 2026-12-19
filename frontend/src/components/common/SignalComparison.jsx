const pathways = [
  ['Authentication access denial', /auth|login|den(y|ied)|access denied/i],
  ['Interface link flap', /link.*(down|up)|interface.*(down|up|flap)/i],
  ['Syslog warning burst', /warning|warn/i],
  ['ICMP / UDP saturation', /icmp|udp|saturat/i],
]

export default function SignalComparison({ logs = [] }) {
  const rows = pathways.map(([name, pattern]) => ({ name, count: logs.filter((log) => pattern.test(`${log.message || ''} ${log.rawPayload || ''}`)).length }))
  const max = Math.max(1, ...rows.map((row) => row.count))
  return <div className="signal-comparison"><div className="comparison-head"><span>Pathway</span><span>Observed logs · returned set</span><span>Rate (Δ)</span><span>Human (Δ)</span></div>{rows.map((row) => <div className="comparison-row" key={row.name}><b>{row.name}</b><span className="comparison-track"><i style={{ width: `${row.count ? Math.max(8, row.count / max * 100) : 0}%` }}/></span><span>{row.count || '—'}</span><span>Not provided</span></div>)}<p className="comparison-note">Counts are matched from returned log messages. Baseline and human comparison metrics are not exposed by the APIs.</p></div>
}
