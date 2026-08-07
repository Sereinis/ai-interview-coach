import { apiClient, publicClient } from './http'

export const authApi = {
  async register(payload) {
    const { data } = await publicClient.post('/auth/register', payload)
    return data
  },

  async login(payload) {
    const { data } = await publicClient.post('/auth/login', payload)
    return data
  },

  async logout(refreshToken) {
    await publicClient.post('/auth/logout', { refreshToken })
  },

  async getCurrentUser() {
    const { data } = await apiClient.get('/auth/me')
    return data
  },

  async updateProfile(payload) {
    const { data } = await apiClient.put('/auth/me/profile', payload)
    return data
  },

  async changePassword(payload) {
    await apiClient.put('/auth/me/password', payload)
  },
}

