/**
 * 练习 1：模板字符串与对象属性
 *
 * 输入：{ username: 'serein', role: 'USER' }
 * 返回：'serein（USER）'
 */
export function formatUser(user) {
  // TODO 1：删除下一行，并写出你的代码。
  return `${user.username}（${user.role}）`
}

/**
 * 练习 2：find
 *
 * 从 users 中找到 id 等于 userId 且 status 等于 ACTIVE 的用户。
 * 找不到时，find 会自然返回 undefined。
 */
export function findActiveUser(users, userId) {
  // TODO 2
  return users.find((user) => user.id === userId && user.status === 'ACTIVE')
}

/**
 * 练习 3：filter + map
 *
 * 先筛选 enabled 为 true 的模块，再只返回模块名称。
 * 输入：[{ name: '知识库', enabled: true }, { name: '面试', enabled: false }]
 * 返回：['知识库']
 */
export function getEnabledModuleNames(modules) {
  // TODO 3
  return modules.filter((module) => module.enabled === true).map((module) => module.name)
}

/**
 * 练习 4：展开运算符
 *
 * 返回一个邮箱已更新的新对象，不允许修改原 user。
 */
export function updateEmail(user, newEmail) {
  // TODO 4
  return {...user, email: newEmail}
}

/**
 * 练习 5：可选链与空值合并
 *
 * 有 profile.nickname 时返回 nickname，否则返回 username。
 */
export function getDisplayName(user) {
  // TODO 5
  return user.profile?.nickname ?? user.username
}
