import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react'
import { getLogs } from '../api/logsApi.js'
import { getIncidents } from '../api/incidentsApi.js'
import { getNotifications } from '../api/notificationsApi.js'
import { getDecisions } from '../api/aiApi.js'
import { getActions } from '../api/remediationApi.js'
import { getGatewayHealth } from '../api/healthApi.js'
import { getApiError } from '../api/client.js'

const PlatformContext = createContext(null)
const fetchers = { logs: getLogs, incidents: getIncidents, notifications: getNotifications, decisions: getDecisions, actions: getActions, gateway: getGatewayHealth }
const initialResources = Object.fromEntries(Object.keys(fetchers).map((key) => [key, { data: null, status: 'loading', error: null, updatedAt: null }]))

export function PlatformProvider({ children }) {
  const [resources, setResources] = useState(initialResources)
  const inFlight = useRef(null)

  const refresh = useCallback(async (only = null) => {
    if (inFlight.current) return inFlight.current
    const keys = only ? [only] : Object.keys(fetchers)
    setResources((current) => {
      const next = { ...current }
      for (const key of keys) next[key] = { ...current[key], status: 'loading', error: null }
      return next
    })

    inFlight.current = Promise.all(keys.map(async (key) => {
      try {
        const data = await fetchers[key]()
        setResources((current) => ({
          ...current,
          [key]: { data, status: 'success', error: null, updatedAt: new Date() },
        }))
      } catch (error) {
        setResources((current) => ({
          ...current,
          [key]: { ...current[key], status: 'error', error: getApiError(error) },
        }))
      }
    })).finally(() => { inFlight.current = null })
    return inFlight.current
  }, [])

  useEffect(() => {
    refresh()
    const timer = window.setInterval(() => {
      if (document.visibilityState === 'visible') refresh()
    }, 20000)
    return () => window.clearInterval(timer)
  }, [refresh])

  const value = useMemo(() => ({ resources, refresh }), [resources, refresh])
  return <PlatformContext.Provider value={value}>{children}</PlatformContext.Provider>
}

export function usePlatform() {
  const value = useContext(PlatformContext)
  if (!value) throw new Error('usePlatform must be used inside PlatformProvider')
  return value
}
