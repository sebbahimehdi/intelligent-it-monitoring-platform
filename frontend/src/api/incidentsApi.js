import apiClient from './client.js'

export async function getIncidents() {
  const { data } = await apiClient.get('/api/incidents')
  if (!Array.isArray(data)) throw new Error('Incidents API returned an unexpected response.')
  return data
}
