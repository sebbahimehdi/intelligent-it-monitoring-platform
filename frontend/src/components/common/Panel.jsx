export default function Panel({ title, eyebrow, action, children, className = '' }) {
  return <section className={`panel ${className}`}><header className="panel-head">{eyebrow && <span className="eyebrow">{eyebrow}</span>}<div className="panel-title-row"><h2>{title}</h2>{action}</div></header>{children}</section>
}
