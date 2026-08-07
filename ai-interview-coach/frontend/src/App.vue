<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from './stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const toast = ref(null)
let toastTimer = null

const showNavigation = computed(() => !route.meta.guestOnly)

async function handleLogout() {
  await authStore.logout()
  await router.replace({ name: 'login' })
}

function showToast(event) {
  toast.value = event.detail?.message || '请求失败，请稍后重试'
  clearTimeout(toastTimer)
  toastTimer = setTimeout(() => { toast.value = null }, 4200)
}

onMounted(() => window.addEventListener('api:request-failed', showToast))
onBeforeUnmount(() => {
  window.removeEventListener('api:request-failed', showToast)
  clearTimeout(toastTimer)
})
</script>

<template>
  <div class="app-frame">
    <Transition name="toast">
      <div v-if="toast" class="global-toast" role="status">{{ toast }}</div>
    </Transition>
    <header v-if="showNavigation" class="topbar">
      <RouterLink class="brand" :to="{ name: 'dashboard' }">
        <span class="brand-mark">AI</span>
        <span>Interview Coach</span>
      </RouterLink>

      <nav class="topbar-nav" aria-label="主导航">
        <RouterLink :to="{ name: 'dashboard' }">工作台</RouterLink>
        <RouterLink :to="{ name: 'knowledge' }">知识库</RouterLink>
        <RouterLink :to="{ name: 'rag' }">RAG 问答</RouterLink>
        <RouterLink :to="{ name: 'interview' }">模拟面试</RouterLink>
        <RouterLink :to="{ name: 'profile' }">个人资料</RouterLink>
        <button class="link-button" type="button" @click="handleLogout">退出登录</button>
      </nav>
    </header>

    <main :class="{ 'page-with-nav': showNavigation }">
      <RouterView />
    </main>
  </div>
</template>
