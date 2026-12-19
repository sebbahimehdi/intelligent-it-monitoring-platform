import apiClient from './client.js'

export async function getNotifications() {
  const { data } = await apiClient.get('/api/notifications', {
    params: { page: 0, size: 100, sort: 'createdAt,desc' },
  })
  if (!data || !Array.isArray(data.content)) throw new Error('Notifications API returned an unexpected page response.')
  return { items: data.content, totalElements: data.totalElements, totalPages: data.totalPages }
}

export async function markNotificationRead(id) {
  const { data } = await apiClient.patch(`/api/notifications/${id}/read`)
  return data
}

export async function getUnreadCount() {
  const { data } = await apiClient.get('/api/notifications/unread-count')
  return data
}
