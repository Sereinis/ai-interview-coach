export function getApiErrorMessage(error, fallback = '请求失败，请稍后重试') {
  const response = error?.response?.data

  if (response?.fieldErrors) {
    const firstFieldError = Object.values(response.fieldErrors)[0]
    if (firstFieldError) return firstFieldError
  }

  return response?.message || fallback
}

