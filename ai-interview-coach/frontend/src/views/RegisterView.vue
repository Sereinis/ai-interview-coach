<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { getApiErrorMessage } from '../utils/apiError'

const router = useRouter()
const authStore = useAuthStore()
const form = reactive({ username: '', email: '', password: '', confirmPassword: '' })
const loading = ref(false)
const errorMessage = ref('')

async function submit() {
  errorMessage.value = ''
  if (form.password !== form.confirmPassword) {
    errorMessage.value = '两次输入的密码不一致'
    return
  }

  loading.value = true
  try {
    await authStore.register({
      username: form.username,
      email: form.email,
      password: form.password,
    })
    await router.replace({ name: 'dashboard' })
  } catch (error) {
    errorMessage.value = getApiErrorMessage(error, '注册失败，请检查填写内容')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <section class="auth-page">
    <div class="auth-intro">
      <span class="eyebrow">START YOUR PRACTICE</span>
      <h1>创建你的专属<br />AI 面试训练空间。</h1>
      <p>你的文档、检索结果和面试记录都将按账号隔离。</p>
    </div>

    <div class="auth-card">
      <div>
        <span class="brand-mark large">AI</span>
        <h2>创建账号</h2>
        <p class="muted">注册成功后将自动登录</p>
      </div>

      <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>

      <form class="form-stack" @submit.prevent="submit">
        <label>
          <span>用户名</span>
          <input v-model.trim="form.username" autocomplete="username" required minlength="3" maxlength="20" pattern="[A-Za-z0-9_]+" placeholder="3-20 位字母、数字或下划线" />
        </label>
        <label>
          <span>邮箱</span>
          <input v-model.trim="form.email" type="email" autocomplete="email" required placeholder="name@example.com" />
        </label>
        <label>
          <span>密码</span>
          <input v-model="form.password" type="password" autocomplete="new-password" required minlength="8" maxlength="64" placeholder="8-64 位字符" />
        </label>
        <label>
          <span>确认密码</span>
          <input v-model="form.confirmPassword" type="password" autocomplete="new-password" required placeholder="再次输入密码" />
        </label>
        <button class="primary-button" type="submit" :disabled="loading">
          {{ loading ? '创建中…' : '注册并登录' }}
        </button>
      </form>

      <p class="auth-switch">已有账号？<RouterLink to="/login">返回登录</RouterLink></p>
    </div>
  </section>
</template>

