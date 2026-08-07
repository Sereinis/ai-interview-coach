import {
  findActiveUser,
  formatUser,
  getDisplayName,
  getEnabledModuleNames,
  updateEmail,
} from '../exercises/01-javascript-basics.exercise.js'

let passed = 0
let failed = 0

function check(name, actual, expected) {
  const actualText = JSON.stringify(actual)
  const expectedText = JSON.stringify(expected)

  if (actualText === expectedText) {
    passed += 1
    console.log(`✅ ${name}`)
    return
  }

  failed += 1
  console.log(`❌ ${name}`)
  console.log(`   期望：${expectedText}`)
  console.log(`   实际：${actualText}`)
}

console.log('\n=== JavaScript 基础练习检查 ===\n')

check(
  '练习 1：格式化用户',
  formatUser({ username: 'serein', role: 'USER' }),
  'serein（USER）',
)

const users = [
  { id: 1, username: 'disabled-user', status: 'DISABLED' },
  { id: 2, username: 'active-user', status: 'ACTIVE' },
]
check('练习 2：查找正常用户', findActiveUser(users, 2), users[1])
check('练习 2：排除禁用用户', findActiveUser(users, 1), undefined)

const modules = [
  { name: '知识库', enabled: true },
  { name: 'RAG 问答', enabled: true },
  { name: '模拟面试', enabled: false },
]
check('练习 3：筛选并转换模块', getEnabledModuleNames(modules), ['知识库', 'RAG 问答'])

const originalUser = { id: 1, username: 'serein', email: 'old@example.com' }
const updatedUser = updateEmail(originalUser, 'new@example.com')
check('练习 4：新对象邮箱已更新', updatedUser?.email, 'new@example.com')
check('练习 4：原对象不能被修改', originalUser.email, 'old@example.com')
check('练习 4：必须返回新对象', updatedUser === originalUser, false)

check(
  '练习 5：优先使用昵称',
  getDisplayName({ username: 'serein', profile: { nickname: '小赛' } }),
  '小赛',
)
check(
  '练习 5：没有昵称时使用用户名',
  getDisplayName({ username: 'serein' }),
  'serein',
)

console.log(`\n检查结束：通过 ${passed} 项，失败 ${failed} 项。`)

if (failed > 0) {
  console.log('先回到示例文件理解对应语法，再继续修改练习。\n')
  process.exitCode = 1
} else {
  console.log('🎉 第一节练习全部通过，可以进入 async/await 与 Axios。\n')
}

