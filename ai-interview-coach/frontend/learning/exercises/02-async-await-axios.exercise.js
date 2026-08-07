/**
 * 练习 1：返回一个延迟完成的 Promise。
 * delayMs 毫秒后 resolve({ value })。
 */
export function delayedValue(value, delayMs = 10) {
  return new Promise(resolve => setTimeout(() => resolve({ value }), delayMs))
}

/**
 * 练习 2：使用 async/await 获取 delayedValue 的结果。
 * 返回字符串：`结果：${value}`
 */
export async function readDelayedValue(value) {
  const result = await delayedValue(value)
  return `结果：${result.value}`
}

/**
 * 练习 3：捕获失败的 Promise。
 * task 成功时返回 task 的结果；失败时返回 fallback。
 */
export async function withFallback(task, fallback) {
  try {
    const result = await task
    return result
  } catch (error) {
    return fallback
  }
}

/**
 * 练习 4：读取 Axios 响应中的 data。
 * fakeClient.post 会返回 Promise<{ data: ... }>，不要返回完整响应对象。
 */
export async function postAndReadData(fakeClient, url, payload) {
  const { data } = await fakeClient.post(url, payload)
  return data
}

