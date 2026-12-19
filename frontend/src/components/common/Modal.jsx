import { useEffect } from 'react'
import { AlertTriangle, X } from 'lucide-react'

export default function Modal({ open, title, description, confirmLabel = 'Confirm', tone = 'warning', busy = false, onConfirm, onClose, children }) {
  useEffect(() => {
    if (!open) return undefined
    const onKeyDown = (event) => { if (event.key === 'Escape' && !busy) onClose?.() }
    window.addEventListener('keydown', onKeyDown)
    return () => window.removeEventListener('keydown', onKeyDown)
  }, [open, busy, onClose])

  if (!open) return null
  return (
    <div className="modal-backdrop" role="presentation" onMouseDown={(event) => { if (event.target === event.currentTarget && !busy) onClose?.() }}>
      <section className="modal" role="dialog" aria-modal="true" aria-labelledby="modal-title">
        <button className="icon-button modal-x" aria-label="Close dialog" disabled={busy} onClick={onClose}><X size={18} /></button>
        <div className={`modal-icon modal-icon-${tone}`}><AlertTriangle size={22} /></div>
        <h2 id="modal-title">{title}</h2>
        {description && <p>{description}</p>}
        {children}
        <div className="modal-actions">
          <button className="button button-subtle" disabled={busy} onClick={onClose}>Cancel</button>
          <button className={`button ${tone === 'danger' ? 'button-danger' : 'button-primary'}`} disabled={busy} onClick={onConfirm}>
            {busy ? <span className="button-spinner" /> : null}{busy ? 'Please wait…' : confirmLabel}
          </button>
        </div>
      </section>
    </div>
  )
}
