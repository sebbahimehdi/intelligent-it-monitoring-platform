import apiClient from './client.js'

export async function getGatewayHealth() {
  const { data } = await apiClient.get('/actuator/health')
  return data
}
