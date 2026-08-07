import { apiClient } from './http'

export const interviewApi = {
  async createSession(payload) {
    const { data } = await apiClient.post('/interview/sessions', payload)
    return data
  },

  async getSession(id) {
    const { data } = await apiClient.get(`/interview/sessions/${id}`)
    return data
  },

  async submitAnswer(id, payload) {
    const { data } = await apiClient.post(`/interview/sessions/${id}/answers`, payload)
    return data
  },

  async completeSession(id) {
    const { data } = await apiClient.post(`/interview/sessions/${id}/complete`)
    return data
  },

  async listHistory(page = 1, pageSize = 10) {
    const { data } = await apiClient.get('/interview/sessions', { params: { page, pageSize } })
    return data
  },

  async getStatistics() {
    const { data } = await apiClient.get('/interview/sessions/statistics')
    return data
  },
}

