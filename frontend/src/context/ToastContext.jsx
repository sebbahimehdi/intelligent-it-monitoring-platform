import { createContext, useCallback, useContext, useMemo, useState } from 'react'
import { Check, Info, TriangleAlert, X } from 'lucide-react'

const ToastContext = createContext(null)

export function ToastProvider({ children }) {
  const [toasts, setToasts] = useState([])
  const dismiss = useCallback((id) => setToasts((items) => items.filter((item) => item.id !== id)), [])
  const toast = useCallback((message, type = 'success') => {
    const id = `${Date.now()}-${Math.random()}`
    setToasts((items) => [...items, { id, message, type }])
    window.setTimeout(() => dismiss(id), 4800)
  }, [dismiss])
  const value = useMemo(() => ({
    success: (message) => toast(message, 'success'),
    error: (message) => toast(message, 'error'),
    info: (message) => toast(message, 'info'),
    toasts,
    dismiss,
  }), [toast, toasts, dismiss])

  return (
    <ToastContext.Provider value={value}>
      {children}
      <div className="toast-stack" aria-live="polite" aria-relevant="additions">
        {toasts.map((item) => {
          const Icon = item.type === 'error' ? TriangleAlert : item.type === 'info' ? Info : Check
          return (
            <div className={`toast toast-${item.type}`} key={item.id} role="status">
              <Icon size={17} /> <span>{item.message}</span>
              <button className="icon-button toast-close" aria-label="Dismiss notification" onClick={() => dismiss(item.id)}><X size={15} /></button>
            </div>
          )
        })}
      </div>
    </ToastContext.Provider>
  )
}

export function useToast() {
  const value = useContext(ToastContext)
  if (!value) throw new Error('useToast must be used inside ToastProvider')
  return value
}
