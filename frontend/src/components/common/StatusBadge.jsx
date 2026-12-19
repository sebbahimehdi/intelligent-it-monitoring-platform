export default function StatusBadge({ value, className = '' }) {
  const normalized = String(value || 'unknown').toLowerCase().replaceAll(/[^a-z0-9]+/g, '-')
  const tone = normalized.includes('critical') || normalized.includes('failed') || normalized.includes('unavailable')
    ? 'danger'
    : normalized.includes('warning') || normalized.includes('pending') || normalized.includes('approval') || normalized.includes('new')
      ? 'warning'
      : normalized.includes('info') || normalized.includes('observed') || normalized.includes('auto')
        ? 'blue'
        : normalized.includes('up') || normalized.includes('read') || normalized.includes('complete') || normalized.includes('executed')
          ? 'success'
          : 'neutral'
  return <span className={`badge badge-${tone} ${className}`}>{value || 'Unknown'}</span>
}
