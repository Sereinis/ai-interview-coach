<script setup>
import { computed } from 'vue'
import { useAuthStore } from '../stores/auth'

const authStore = useAuthStore()
const displayName = computed(() => authStore.user?.username ?? '同学')

const modules = [
  { icon: 'KB', title: '知识库', description: '上传岗位资料和学习文档，构建你的专属面试知识库。', status: '下一阶段接入' },
  { icon: 'QA', title: 'RAG 问答', description: '基于个人知识库进行有依据的问答与知识复习。', status: '后续接入' },
  { icon: 'IV', title: '模拟面试', description: '创建面试会话，接受动态追问和回答评估。', status: '后续接入' },
]
</script>

<template>
  <section class="dashboard page-container">
    <div class="hero-panel">
      <div>
        <span class="eyebrow">DASHBOARD</span>
        <h1>你好，{{ displayName }}</h1>
        <p>认证闭环已经打通。接下来，我们会逐步把后端的知识库、RAG 和模拟面试能力接入这里。</p>
      </div>
      <div class="status-card">
        <span class="status-dot"></span>
        <div>
          <strong>账号连接正常</strong>
          <small>JWT 身份认证已生效</small>
        </div>
      </div>
    </div>

    <div class="section-heading">
      <div>
        <span class="eyebrow">LEARNING MODULES</span>
        <h2>训练模块</h2>
      </div>
    </div>

    <div class="module-grid">
      <RouterLink
        v-for="module in modules"
        :key="module.title"
        class="module-card module-card-link"
        :to="module.title === '知识库' ? { name: 'knowledge' } : module.title === 'RAG 问答' ? { name: 'rag' } : module.title === '模拟面试' ? { name: 'interview' } : undefined"
      >
        <span class="module-icon">{{ module.icon }}</span>
        <h3>{{ module.title }}</h3>
        <p>{{ module.description }}</p>
        <span class="module-status">{{ module.status }}</span>
      </RouterLink>
    </div>
  </section>
</template>
