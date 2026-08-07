console.log('\n=== 10-2A-1 JavaScript 项目必备基础 ===\n')

// 1. const 与 let
// const 表示变量不能重新赋值，项目中默认优先使用 const。
// let 表示变量后续还需要被重新赋值。
const username = 'serein'
let loginCount = 0
loginCount = loginCount + 1

console.log('1. const / let')
console.log({ username, loginCount })

// 2. 对象：将同一个事物的多个字段组织在一起。
const user = {
  id: 1,
  username: 'serein',
  email: 'serein@example.com',
  role: 'USER',
}

console.log('\n2. 对象与属性')
console.log(user.username)
console.log(user['email'])

// 3. 数组：保存一组同类数据。
const users = [
  user,
  { id: 2, username: 'alice', email: 'alice@example.com', role: 'USER' },
  { id: 3, username: 'admin', email: 'admin@example.com', role: 'ADMIN' },
]

console.log('\n3. 数组')
console.log(`用户数量：${users.length}`)
console.log(`第一个用户：${users[0].username}`)

// 4. 函数：给一段可复用的逻辑命名。
function formatUser(currentUser) {
  return `${currentUser.username}（${currentUser.role}）`
}

// 箭头函数常用于数组处理和回调函数。
const isAdmin = (currentUser) => currentUser.role === 'ADMIN'

console.log('\n4. 普通函数与箭头函数')
console.log(formatUser(user))
console.log(`当前用户是管理员吗：${isAdmin(user)}`)

// 5. 解构：从对象中一次取出多个字段。
const { email, role } = user

console.log('\n5. 对象解构')
console.log({ email, role })

// 6. 展开运算符：复制对象并覆盖指定字段。
// 这不会修改原 user，而是创建一个新对象。
const updatedUser = {
  ...user,
  email: 'new-email@example.com',
}

console.log('\n6. 展开运算符')
console.log(`原邮箱：${user.email}`)
console.log(`新邮箱：${updatedUser.email}`)

// 7. find：找到第一个满足条件的元素。
const admin = users.find((item) => item.role === 'ADMIN')

// 8. filter：保留所有满足条件的元素。
const normalUsers = users.filter((item) => item.role === 'USER')

// 9. map：把数组中的每个元素转换成另一种数据。
const usernames = users.map((item) => item.username)

console.log('\n7. find / filter / map')
console.log(`管理员：${admin.username}`)
console.log(`普通用户数量：${normalUsers.length}`)
console.log(`全部用户名：${usernames.join(', ')}`)

// 10. 可选链 ?. 与空值合并 ??
// user.profile 不存在时，?. 会得到 undefined，而不是直接报错。
// ?? 在左边为 null 或 undefined 时使用右边的默认值。
const displayName = user.profile?.nickname ?? user.username

console.log('\n8. 可选链与默认值')
console.log(`显示名称：${displayName}`)

console.log('\n=== 示例运行结束：接下来完成 exercises 中的 5 道题 ===\n')

