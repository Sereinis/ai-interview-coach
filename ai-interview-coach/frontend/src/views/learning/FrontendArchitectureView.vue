<script setup>
import { computed, ref } from 'vue'

const selectedLayer = ref('view')
const completedSteps = ref([])

const layers = [
  {
    id: 'view',
    shortName: 'View',
    title: '页面层：LoginView.vue',
    file: 'src/views/LoginView.vue',
    color: 'purple',
    summary: '接收用户输入，调用 Store，显示加载和错误状态。',
    input: '用户名、密码、点击事件',
    output: '页面跳转或错误提示',
    code: 'await authStore.login(form)',
  },
  {
    id: 'store',
    shortName: 'Store',
    title: '状态层：stores/auth.js',
    file: 'src/stores/auth.js',
    color: 'blue',
    summary: '保存全局用户状态，编排登录、注册、退出和会话恢复。',
    input: '页面传入的表单数据',
    output: 'user、Token 和业务结果',
    code: 'const response = await authApi.login(credentials)',
  },
  {
    id: 'api',
    shortName: 'API',
    title: '接口层：api/auth.js',
    file: 'src/api/auth.js',
    color: 'green',
    summary: '集中管理后端 URL、HTTP 方法和请求体，返回业务数据。',
    input: 'payload、refreshToken',
    output: 'response.data 或请求异常',
    code: "publicClient.post('/auth/login', payload)",
  },
  {
    id: 'http',
    shortName: 'HTTP',
    title: 'HTTP 层：api/http.js',
    file: 'src/api/http.js',
    color: 'orange',
    summary: '统一 Axios 实例、Base URL、JWT 请求头和 Token 自动刷新。',
    input: 'HTTP 请求配置',
    output: '后端 HTTP 响应',
    code: 'config.headers.Authorization = `Bearer ${accessToken}`',
  },
  {
    id: 'backend',
    shortName: 'Backend',
    title: '后端层：AuthController',
    file: 'src/main/java/.../AuthController.java',
    color: 'dark',
    summary: '真正接收 HTTP 请求，交给 AuthService 验证账号并生成 Token。',
    input: 'POST /api/auth/login',
    output: 'LoginResponse 或 ErrorResponse',
    code: 'return authService.login(request)',
  },
]

const currentLayer = computed(() => layers.find((layer) => layer.id === selectedLayer.value))
const currentIndex = computed(() => layers.findIndex((layer) => layer.id === selectedLayer.value))
const progressText = computed(() => `${completedSteps.value.length}/${layers.length} 层已理解`)

function selectLayer(layerId) {
  selectedLayer.value = layerId
}

function toggleCompleted() {
  if (completedSteps.value.includes(selectedLayer.value)) {
    completedSteps.value = completedSteps.value.filter((id) => id !== selectedLayer.value)
  } else {
    completedSteps.value = [...completedSteps.value, selectedLayer.value]
  }
}

function resetProgress() {
  completedSteps.value = []
  selectedLayer.value = 'view'
}
</script>

<template>
  <main class="learning-page page-container architecture-page">
    <div class="learning-banner">
      <div>
        <span class="eyebrow">10-2A-4 / ARCHITECTURE</span>
        <h1>前端认证调用链</h1>
        <p>点击每一层，理解登录请求从页面到 Spring Boot 的完整路径。</p>
      </div>
      <RouterLink class="secondary-button light-button" to="/learning/vue-basics">上一节实验</RouterLink>
    </div>

    <section class="architecture-flow content-card">
      <div class="flow-line"></div>
      <button
        v-for="(layer, index) in layers"
        :key="layer.id"
        type="button"
        class="flow-node"
        :class="[`node-${layer.color}`, { active: selectedLayer === layer.id, completed: completedSteps.includes(layer.id) }]"
        @click="selectLayer(layer.id)"
      >
        <span class="node-number">{{ index + 1 }}</span>
        <strong>{{ layer.shortName }}</strong>
        <small>{{ completedSteps.includes(layer.id) ? '已理解' : '点击查看' }}</small>
      </button>
    </section>

    <section class="architecture-detail">
      <article class="content-card detail-card">
        <div class="detail-heading">
          <div>
            <span class="eyebrow">LAYER {{ currentIndex + 1 }}</span>
            <h2>{{ currentLayer.title }}</h2>
            <code>{{ currentLayer.file }}</code>
          </div>
          <span class="detail-badge" :class="`badge-${currentLayer.color}`">{{ currentLayer.shortName }}</span>
        </div>

        <p class="detail-summary">{{ currentLayer.summary }}</p>

        <div class="io-grid">
          <div>
            <span>输入</span>
            <strong>{{ currentLayer.input }}</strong>
          </div>
          <div>
            <span>输出</span>
            <strong>{{ currentLayer.output }}</strong>
          </div>
        </div>

        <div class="code-preview">
          <span>核心代码</span>
          <pre><code>{{ currentLayer.code }}</code></pre>
        </div>

        <div class="detail-actions">
          <button class="primary-button" type="button" @click="toggleCompleted">
            {{ completedSteps.includes(selectedLayer) ? '取消已理解' : '标记为已理解' }}
          </button>
          <span>{{ progressText }}</span>
        </div>
      </article>

      <aside class="content-card checklist-card">
        <span class="eyebrow">READING METHOD</span>
        <h2>每层只问三个问题</h2>
        <ol>
          <li>它接收什么参数？</li>
          <li>它调用了哪个函数或接口？</li>
          <li>它返回或修改了什么？</li>
        </ol>
        <div class="architecture-tip">
          <strong>当前重点</strong>
          <p>先理解数据如何向下流动、结果如何向上返回，不需要马上背诵 Pinia 或 Axios 源码。</p>
        </div>
        <button class="link-button" type="button" @click="resetProgress">重置理解进度</button>
      </aside>
    </section>

    <div class="learning-footer">
      <p>建议边看页面边打开飞书文档中的对应代码块，逐层对照。</p>
      <RouterLink class="secondary-button" to="/login">返回认证页面</RouterLink>
    </div>
  </main>
</template>

