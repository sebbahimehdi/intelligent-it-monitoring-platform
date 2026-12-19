import apiClient from './client.js'

export async function getLogs() {
  const { data } = await apiClient.get('/api/logs')
  if (!Array.isArray(data)) throw new Error('Logs API returned an unexpected response.')
  return data
}
