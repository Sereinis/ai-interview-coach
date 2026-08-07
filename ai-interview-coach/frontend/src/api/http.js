import axios from 'axios'
import { API_BASE_URL } from './config'
import {
  clearSession,
  getAccessToken,
  getRefreshToken,
  saveSession,
} from '../utils/tokenStorage'

export const publicClient = axios.create({
  baseURL: API_BASE_URL,
  timeout: 30_000,
  headers: { 'Content-Type': 'application/json' },
})

export const apiClient = axios.create({
  baseURL: API_BASE_URL,
  timeout: 30_000,
  headers: { 'Content-Type': 'application/json' },
})

apiClient.interceptors.request.use((config) => {
  const accessToken = getAccessToken()
  if (accessToken) {
    config.headers.Authorization = `Bearer ${accessToken}`
  }

  // JSON 是默认请求类型；FormData 必须让浏览器自动生成 multipart boundary。
  if (typeof FormData !== 'undefined' && config.data instanceof FormData) {
    delete config.headers['Content-Type']
  }

  return config
})

let refreshPromise = null

async function refreshTokens() {
  const refreshToken = getRefreshToken()
  if (!refreshToken) throw new Error('Missing refresh token')

  const { data } = await publicClient.post('/auth/refresh', { refreshToken })
  saveSession(data)
  return data.accessToken
}

function expireSession() {
  clearSession()
  window.dispatchEvent(new CustomEvent('auth:session-expired'))
}

apiClient.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config
    const shouldRefresh =
      error.response?.status === 401 &&
      originalRequest &&
      !originalRequest._retry &&
      Boolean(getRefreshToken())

    if (!shouldRefresh) {
      if (error.response?.status !== 401) {
        window.dispatchEvent(new CustomEvent('api:request-failed', { detail: error }))
      }
      return Promise.reject(error)
    }

    originalRequest._retry = true

    try {
      if (!refreshPromise) {
        refreshPromise = refreshTokens().finally(() => {
          refreshPromise = null
        })
      }

      const accessToken = await refreshPromise
      originalRequest.headers.Authorization = `Bearer ${accessToken}`
      return apiClient(originalRequest)
    } catch (refreshError) {
      expireSession()
      return Promise.reject(refreshError)
    }
  },
)
