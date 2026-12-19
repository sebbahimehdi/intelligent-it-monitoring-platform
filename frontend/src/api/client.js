import axios from 'axios'

export const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').replace(/\/$/, '')

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  headers: { Accept: 'application/json' },
})

export function getApiError(error) {
  if (!error?.response) {
    return error?.code === 'ECONNABORTED'
      ? 'The API Gateway request timed out.'
      : 'Cannot reach the API Gateway. Confirm it is running at the configured URL.'
  }
  const status = error.response.status
  const statusMessage = ({
    401: 'Authentication is required to access this service.',
    403: 'You do not have permission to perform this request.',
    404: 'The requested Gateway endpoint was not found.',
    500: 'The backend service encountered an internal error.',
    502: 'The Gateway could not get a valid response from the backend service.',
    503: 'The backend service is currently unavailable.',
  })[status]
  return error?.response?.data?.message
    || error?.response?.data?.detail
    || statusMessage
    || error?.message
    || 'The request could not be completed.'
}

export default apiClient
