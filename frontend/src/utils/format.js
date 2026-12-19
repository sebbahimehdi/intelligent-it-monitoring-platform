export function formatDate(value, options = {}) {
  if (!value) return '—'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return '—'
  return new Intl.DateTimeFormat(undefined, {
    month: 'short', day: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit', ...options,
  }).format(date)
}

export function relativeTime(value) {
  if (!value) return 'Time unavailable'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return 'Time unavailable'
  const seconds = Math.round((date.getTime() - Date.now()) / 1000)
  const formatter = new Intl.RelativeTimeFormat(undefined, { numeric: 'auto' })
  if (Math.abs(seconds) < 60) return formatter.format(seconds, 'second')
  if (Math.abs(seconds) < 3600) return formatter.format(Math.round(seconds / 60), 'minute')
  if (Math.abs(seconds) < 86400) return formatter.format(Math.round(seconds / 3600), 'hour')
  return formatter.format(Math.round(seconds / 86400), 'day')
}

export function levelOf(value) {
  const raw = String(value ?? '').toUpperCase()
  if (['CRITICAL', 'ERROR', 'FATAL', 'SEVERE', '0', '1', '2', '3'].includes(raw)) return 'CRITICAL'
  if (['WARNING', 'WARN', '4', '5'].includes(raw)) return 'WARNING'
  if (['INFO', 'DEBUG', 'TRACE', '6', '7'].includes(raw)) return 'INFO'
  return raw || 'UNKNOWN'
}

export function deviceName(record) {
  if (!record) return 'Unknown device'
  if (record.device) return record.device
  try {
    const payload = typeof record.rawPayload === 'string' ? JSON.parse(record.rawPayload) : record.rawPayload
    if (payload?.device) return payload.device
  } catch {
    // A malformed or opaque raw payload should not hide the original log fields.
  }
  return record.deviceId || record.sourceService || 'Unknown device'
}

export function incidentIdLabel(id) {
  if (id === null || id === undefined) return 'INC-—'
  if (typeof id === 'string' && /^INC-/i.test(id)) return id.toUpperCase()
  return `INC-${String(id).padStart(3, '0')}`
}

export function parseRawPayload(raw) {
  if (!raw) return null
  if (typeof raw === 'object') return raw
  try { return JSON.parse(raw) } catch { return raw }
}

export function downloadCsv(filename, rows) {
  if (!rows.length) return false
  const columns = [...new Set(rows.flatMap((row) => Object.keys(row)))]
  const escape = (value) => `"${String(value ?? '').replaceAll('"', '""')}"`
  const csv = [columns.map(escape).join(','), ...rows.map((row) => columns.map((column) => escape(row[column])).join(','))].join('\r\n')
  const link = document.createElement('a')
  link.href = URL.createObjectURL(new Blob([csv], { type: 'text/csv;charset=utf-8' }))
  link.download = filename
  link.click()
  URL.revokeObjectURL(link.href)
  return true
}
