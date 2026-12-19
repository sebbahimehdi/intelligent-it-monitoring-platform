import apiClient from './client.js'

export async function getDecisions() {
  const { data } = await apiClient.get('/api/decisions')
  if (!Array.isArray(data)) throw new Error('AI decisions API returned an unexpected response.')
  return data
}
