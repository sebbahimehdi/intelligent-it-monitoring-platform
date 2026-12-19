import apiClient from './client.js'

export async function getActions() {
  const { data } = await apiClient.get('/api/actions')
  if (!Array.isArray(data)) throw new Error('Remediation API returned an unexpected response.')
  return data
}

export async function approveAction(id) {
  const { data } = await apiClient.post(`/api/actions/${id}/approve`)
  return data
}

export async function rejectAction(id) {
  const { data } = await apiClient.post(`/api/actions/${id}/reject`)
  return data
}
