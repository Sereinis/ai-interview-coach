<script setup>
import { computed, reactive, ref, watchEffect } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { getApiErrorMessage } from '../utils/apiError'

const router = useRouter()
const authStore = useAuthStore()
const profileForm = reactive({ email: '' })
const passwordForm = reactive({ currentPassword: '', newPassword: '' })
const profileMessage = ref('')
const passwordMessage = ref('')
const errorMessage = ref('')
const profileLoading = ref(false)
const passwordLoading = ref(false)

const createdAt = computed(() => {
  if (!authStore.user?.createdAt) return '-'
  return new Intl.DateTimeFormat('zh-CN', { dateStyle: 'long' }).format(new Date(authStore.user.createdAt))
})

watchEffect(() => {
  profileForm.email = authStore.user?.email ?? ''
})

async function updateProfile() {
  profileLoading.value = true
  profileMessage.value = ''
  errorMessage.value = ''
  try {
    await authStore.updateProfile({ email: profileForm.email })
    profileMessage.value = '邮箱已更新'
  } catch (error) {
    errorMessage.value = getApiErrorMessage(error, '资料更新失败')
  } finally {
    profileLoading.value = false
  }
}

async function changePassword() {
  passwordLoading.value = true
  passwordMessage.value = ''
  errorMessage.value = ''
  try {
    await authStore.changePassword(passwordForm)
    passwordMessage.value = '密码修改成功，请使用新密码重新登录'
    setTimeout(() => router.replace({ name: 'login' }), 800)
  } catch (error) {
    errorMessage.value = getApiErrorMessage(error, '密码修改失败')
  } finally {
    passwordLoading.value = false
  }
}
</script>

<template>
  <section class="page-container profile-page">
    <div class="section-heading">
      <div>
        <span class="eyebrow">ACCOUNT</span>
        <h1>个人资料</h1>
        <p>查看账号信息并管理登录安全。</p>
      </div>
    </div>

    <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>

    <div class="profile-grid">
      <article class="content-card account-summary">
        <div class="avatar">{{ authStore.user?.username?.slice(0, 1)?.toUpperCase() }}</div>
        <h2>{{ authStore.user?.username }}</h2>
        <span class="role-badge">{{ authStore.user?.role }}</span>
        <dl>
          <div><dt>账号状态</dt><dd>{{ authStore.user?.status }}</dd></div>
          <div><dt>注册时间</dt><dd>{{ createdAt }}</dd></div>
        </dl>
      </article>

      <div class="settings-stack">
        <article class="content-card">
          <h2>联系邮箱</h2>
          <p class="muted">该邮箱用于你的账户资料。</p>
          <form class="inline-form" @submit.prevent="updateProfile">
            <input v-model.trim="profileForm.email" type="email" required />
            <button class="secondary-button" :disabled="profileLoading">
              {{ profileLoading ? '保存中…' : '保存修改' }}
            </button>
          </form>
          <p v-if="profileMessage" class="success-message">{{ profileMessage }}</p>
        </article>

        <article class="content-card">
          <h2>修改密码</h2>
          <p class="muted">修改后所有 Refresh Token 都会失效，需要重新登录。</p>
          <form class="form-stack compact" @submit.prevent="changePassword">
            <label>
              <span>当前密码</span>
              <input v-model="passwordForm.currentPassword" type="password" autocomplete="current-password" required />
            </label>
            <label>
              <span>新密码</span>
              <input v-model="passwordForm.newPassword" type="password" autocomplete="new-password" minlength="8" maxlength="64" required />
            </label>
            <button class="secondary-button" :disabled="passwordLoading">
              {{ passwordLoading ? '修改中…' : '修改密码' }}
            </button>
          </form>
          <p v-if="passwordMessage" class="success-message">{{ passwordMessage }}</p>
        </article>
      </div>
    </div>
  </section>
</template>

