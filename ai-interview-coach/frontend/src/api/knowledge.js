import { apiClient } from './http'

export const knowledgeApi = {
  async listDocuments() {
    const { data } = await apiClient.get('/knowledge/documents')
    return data
  },

  async uploadDocument(file) {
    const formData = new FormData()
    formData.append('file', file)
    const { data } = await apiClient.post('/knowledge/documents/upload', formData)
    return data
  },

  async updateDocument(id, payload) {
    const { data } = await apiClient.put(`/knowledge/documents/${id}`, payload)
    return data
  },

  async deleteDocument(id) {
    await apiClient.delete(`/knowledge/documents/${id}`)
  },
}
