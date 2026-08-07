import axios from 'axios'

console.log('\n=== 10-2A-2 Promise、async/await 与 Axios ===\n')

// Promise 表示“现在还没有结果，但未来会成功或失败”的任务。
function fakeRequest() {
  return new Promise((resolve) => {
    setTimeout(() => resolve({ message: '模拟后端响应', status: 200 }), 300)
  })
}

// async 函数始终返回 Promise。
async function runFakeRequest() {
  console.log('1. 请求开始')

  try {
    // await 让我们用接近同步代码的方式等待 Promise 完成。
    const response = await fakeRequest()
    console.log('2. 收到响应：', response.message)
    return response
  } catch (error) {
    console.log('3. 请求失败：', error.message)
    throw error
  } finally {
    console.log('4. 请求结束')
  }
}

await runFakeRequest()

// 实际项目中，页面不会直接到处拼接 URL，而是复用已经封装好的 apiClient。
// apiClient 的 baseURL 是 /api，Vite 会把它代理给 Spring Boot。
const apiClient = axios.create({
  baseURL: '/api',
  timeout: 30_000,
})

const loginPayload = {
  username: 'demo-user',
  password: 'password123',
}

console.log('\nAxios 登录请求的结构：')
console.log({
  method: 'POST',
  url: `${apiClient.defaults.baseURL}/auth/login`,
  body: loginPayload,
})

console.log('\n当前项目的真实调用位于：src/api/auth.js')
console.log('页面 → authStore.login → authApi.login → publicClient.post → Spring Boot')
console.log('\n=== 示例运行结束 ===\n')

