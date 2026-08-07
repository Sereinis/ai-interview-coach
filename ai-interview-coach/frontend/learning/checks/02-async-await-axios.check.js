import {
  delayedValue,
  postAndReadData,
  readDelayedValue,
  withFallback,
} from '../exercises/02-async-await-axios.exercise.js'

let passed = 0
let failed = 0

function check(name, actual, expected) {
  const actualText = JSON.stringify(actual)
  const expectedText = JSON.stringify(expected)
  if (actualText === expectedText) {
    passed += 1
    console.log(`✅ ${name}`)
  } else {
    failed += 1
    console.log(`❌ ${name}`)
    console.log(`   期望：${expectedText}`)
    console.log(`   实际：${actualText}`)
  }
}

console.log('\n=== Promise、async/await 与 Axios 练习检查 ===\n')

check('练习 1：延迟 Promise', await delayedValue('hello', 1), { value: 'hello' })
check('练习 2：await 读取结果', await readDelayedValue('hello'), '结果：hello')
check(
  '练习 3：成功时返回任务结果',
  await withFallback(Promise.resolve('success'), 'fallback'),
  'success',
)
const rejectedTask = Promise.reject(new Error('network error'))
// 在练习未完成时也提前标记该 Promise，避免 Node 把预期中的失败当成未处理异常。
rejectedTask.catch(() => {})
check(
  '练习 3：失败时返回备用值',
  await withFallback(rejectedTask, 'fallback'),
  'fallback',
)

const calls = []
const fakeClient = {
  async post(url, payload) {
    calls.push({ url, payload })
    return { status: 200, data: { accessToken: 'access-token', user: payload.username } }
  },
}
const data = await postAndReadData(fakeClient, '/auth/login', { username: 'serein' })
check('练习 4：读取 response.data', data, { accessToken: 'access-token', user: 'serein' })
check('练习 4：请求 URL 正确', calls[0]?.url, '/auth/login')

console.log(`\n检查结束：通过 ${passed} 项，失败 ${failed} 项。`)
if (failed > 0) {
  console.log('先阅读示例，再修改 exercises/02-async-await-axios.exercise.js。\n')
  process.exitCode = 1
} else {
  console.log('🎉 第二节练习全部通过，可以进入 Vue 响应式基础。\n')
}
