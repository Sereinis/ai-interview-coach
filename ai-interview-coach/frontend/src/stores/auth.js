import { ref } from 'vue'
import { defineStore } from 'pinia'
import { authApi } from '../api/auth'
import {
  clearSession,
  getAccessToken,
  getRefreshToken,
  saveSession,
} from '../utils/tokenStorage'

export const useAuthStore = defineStore('auth', () => {
  const user = ref(null)
  const initialized = ref(false)
  const sessionExpired = ref(false)
  let eventsBound = false

  async function login(credentials) {
    const response = await authApi.login(credentials)
    saveSession(response)
    user.value = response.user
    sessionExpired.value = false
  }

  async function register(payload) {
    await authApi.register(payload)
    await login({ username: payload.username, password: payload.password })
  }

  async function restoreSession() {
    if (!getAccessToken()) {
      initialized.value = true
      return
    }

    try {
      user.value = await authApi.getCurrentUser()
    } catch {
      clearSession()
      user.value = null
    } finally {
      initialized.value = true
    }
  }

  async function logout() {
    const refreshToken = getRefreshToken()

    try {
      if (refreshToken) await authApi.logout(refreshToken)
    } catch {
      // 即使后端暂时不可用，也必须允许用户清除本地登录状态。
    } finally {
      clearSession()
      user.value = null
      sessionExpired.value = false
    }
  }

  async function updateProfile(payload) {
    user.value = await authApi.updateProfile(payload)
  }

  async function changePassword(payload) {
    await authApi.changePassword(payload)
    clearSession()
    user.value = null
  }

  function bindSessionEvents() {
    if (eventsBound) return
    eventsBound = true

    window.addEventListener('auth:session-expired', () => {
      user.value = null
      sessionExpired.value = true
      if (window.location.pathname !== '/login') {
        window.location.assign('/login?expired=1')
      }
    })
  }

  return {
    user,
    initialized,
    sessionExpired,
    login,
    register,
    restoreSession,
    logout,
    updateProfile,
    changePassword,
    bindSessionEvents,
  }
})
