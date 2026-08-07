const SESSION_KEY = 'ai-interview-coach.session'

export function getSession() {
  const rawSession = localStorage.getItem(SESSION_KEY)
  if (!rawSession) return null

  try {
    return JSON.parse(rawSession)
  } catch {
    localStorage.removeItem(SESSION_KEY)
    return null
  }
}

export function saveSession(tokenResponse) {
  const session = {
    accessToken: tokenResponse.accessToken,
    refreshToken: tokenResponse.refreshToken,
    tokenType: tokenResponse.tokenType ?? 'Bearer',
    expiresIn: tokenResponse.expiresIn,
    refreshExpiresIn: tokenResponse.refreshExpiresIn,
  }

  localStorage.setItem(SESSION_KEY, JSON.stringify(session))
  return session
}

export function clearSession() {
  localStorage.removeItem(SESSION_KEY)
}

export function getAccessToken() {
  return getSession()?.accessToken ?? null
}

export function getRefreshToken() {
  return getSession()?.refreshToken ?? null
}

export function hasAccessToken() {
  return Boolean(getAccessToken())
}

