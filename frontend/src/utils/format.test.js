import { describe, expect, it } from 'vitest'
import { deviceName, incidentIdLabel, levelOf, parseRawPayload } from './format.js'

describe('monitoring data formatting', () => {
  it('normalizes the supported event severities', () => {
    expect(levelOf('critical')).toBe('CRITICAL')
    expect(levelOf('WARNING')).toBe('WARNING')
    expect(levelOf('INFO')).toBe('INFO')
    expect(levelOf('5')).toBe('WARNING')
    expect(levelOf('7')).toBe('INFO')
    expect(levelOf('')).toBe('UNKNOWN')
  })

  it('uses the device field, then a parsed raw payload, then source service', () => {
    expect(deviceName({ device: 'Router-2911', sourceService: 'monitoring' })).toBe('Router-2911')
    expect(deviceName({ rawPayload: '{"device":"Switch-2960"}' })).toBe('Switch-2960')
    expect(deviceName({ rawPayload: 'not-json', sourceService: 'syslog' })).toBe('syslog')
    expect(deviceName(null)).toBe('Unknown device')
  })

  it('keeps raw payloads usable whether JSON or text', () => {
    expect(parseRawPayload('{"message":"link down"}')).toEqual({ message: 'link down' })
    expect(parseRawPayload('opaque payload')).toBe('opaque payload')
    expect(parseRawPayload(null)).toBeNull()
  })

  it('formats incident identifiers without changing their underlying IDs', () => {
    expect(incidentIdLabel(5)).toBe('INC-005')
    expect(incidentIdLabel('inc-005')).toBe('INC-005')
    expect(incidentIdLabel(null)).toBe('INC-—')
  })
})
