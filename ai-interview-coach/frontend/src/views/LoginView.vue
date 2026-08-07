<script setup>
import { computed, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { getApiErrorMessage } from '../utils/apiError'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const form = reactive({ username: '', password: '' })
const loading = ref(false)
const errorMessage = ref('')
const expiredMessage = computed(() =>
  route.query.expired ? '登录状态已过期，请重新登录。' : '',
)

async function submit() {
  loading.value = true
  errorMessage.value = ''

  try {
    await authStore.login(form)
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/'
    await router.replace(redirect)
  } catch (error) {
    errorMessage.value = getApiErrorMessage(error, '用户名或密码错误')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <section class="auth-page">
    <div class="auth-intro">
      <span class="eyebrow">AI INTERVIEW COACH</span>
      <h1>把每一次练习，<br />变成下一次进步。</h1>
      <p>围绕你的知识库进行模拟面试、智能追问和回答评估。</p>
      <div class="feature-pills">
        <span>RAG 知识检索</span>
        <span>模拟面试</span>
        <span>AI 回答评估</span>
      </div>
    </div>

    <div class="auth-card">
      <div>
        <span class="brand-mark large">AI</span>
        <h2>欢迎回来</h2>
        <p class="muted">登录后继续你的面试训练</p>
      </div>

      <p v-if="expiredMessage" class="notice">{{ expiredMessage }}</p>
      <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>

      <form class="form-stack" @submit.prevent="submit">
        <label>
          <span>用户名</span>
          <input v-model.trim="form.username" autocomplete="username" required placeholder="请输入用户名" />
        </label>
        <label>
          <span>密码</span>
          <input v-model="form.password" type="password" autocomplete="current-password" required placeholder="请输入密码" />
        </label>
        <button class="primary-button" type="submit" :disabled="loading">
          {{ loading ? '登录中…' : '登录' }}
        </button>
      </form>

      <p class="auth-switch">还没有账号？<RouterLink to="/register">立即注册</RouterLink></p>
    </div>
  </section>
</template>

