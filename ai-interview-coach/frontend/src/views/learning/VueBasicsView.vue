<script setup>
import { computed, reactive, ref } from 'vue'

const count = ref(0)
const showModules = ref(true)
const name = ref('Serein')
const newModuleName = ref('')

const profile = reactive({
  role: 'Java 后端实习生',
  goal: '完成 AI + 后端项目',
})

const modules = ref([
  { id: 1, name: 'Java 基础', enabled: true },
  { id: 2, name: 'Spring Boot', enabled: true },
  { id: 3, name: 'RAG 应用', enabled: false },
])

const enabledCount = computed(() => modules.value.filter((module) => module.enabled).length)
const greeting = computed(() => name.value.trim() ? `你好，${name.value.trim()}` : '请输入你的名字')

function increment() {
  count.value += 1
}

function addModule() {
  const moduleName = newModuleName.value.trim()
  if (!moduleName) return

  modules.value.push({
    id: Date.now(),
    name: moduleName,
    enabled: true,
  })
  newModuleName.value = ''
}

function reset() {
  count.value = 0
  name.value = 'Serein'
  showModules.value = true
  newModuleName.value = ''
  profile.role = 'Java 后端实习生'
  profile.goal = '完成 AI + 后端项目'
}
</script>

<template>
  <main class="learning-page page-container">
    <div class="learning-banner">
      <div>
        <span class="eyebrow">10-2A-3 / VUE BASICS</span>
        <h1>Vue 响应式实验室</h1>
        <p>边操作边观察：数据变化后，模板为什么会自动更新？</p>
      </div>
      <RouterLink class="secondary-button light-button" to="/login">返回登录页</RouterLink>
    </div>

    <div class="concept-grid">
      <section class="content-card experiment-card">
        <span class="module-icon">ref</span>
        <h2>ref：包装一个会变化的值</h2>
        <p class="muted">JavaScript 中修改 <code>count.value</code>，模板里的数字会同步变化。</p>
        <div class="counter-display">{{ count }}</div>
        <div class="button-row">
          <button class="secondary-button" type="button" @click="count--">减少</button>
          <button class="primary-button" type="button" @click="increment">增加</button>
        </div>
      </section>

      <section class="content-card experiment-card">
        <span class="module-icon">v-model</span>
        <h2>v-model：表单双向绑定</h2>
        <p class="muted">输入框改变 <code>name.value</code>，下面的问候语会立即更新。</p>
        <label class="form-stack compact">
          <span>你的名字</span>
          <input v-model="name" placeholder="输入名字" />
        </label>
        <div class="preview-box">{{ greeting }}</div>
      </section>

      <section class="content-card experiment-card">
        <span class="module-icon">reactive</span>
        <h2>reactive：包装对象</h2>
        <p class="muted">对象字段变化时，依赖它的模板会自动更新。</p>
        <label class="form-stack compact">
          <span>目标身份</span>
          <input v-model="profile.role" />
          <span>学习目标</span>
          <input v-model="profile.goal" />
        </label>
        <div class="profile-preview">
          <strong>{{ profile.role }}</strong>
          <span>{{ profile.goal }}</span>
        </div>
      </section>

      <section class="content-card experiment-card wide-card">
        <div class="card-heading-row">
          <div>
            <span class="module-icon">v-for</span>
            <h2>v-for：把数组渲染成列表</h2>
          </div>
          <button class="secondary-button" type="button" @click="showModules = !showModules">
            {{ showModules ? '隐藏列表' : '显示列表' }}
          </button>
        </div>
        <p class="muted">当前启用模块：{{ enabledCount }} 个。勾选状态会修改数组对象。</p>
        <div v-if="showModules" class="module-list">
          <label v-for="module in modules" :key="module.id" class="module-row">
            <input v-model="module.enabled" type="checkbox" />
            <span :class="{ disabled: !module.enabled }">{{ module.name }}</span>
            <small>{{ module.enabled ? '已启用' : '未启用' }}</small>
          </label>
        </div>
        <div v-else class="empty-state">v-if 暂时隐藏了列表</div>
        <form class="inline-form" @submit.prevent="addModule">
          <input v-model="newModuleName" placeholder="输入新模块名称" />
          <button class="primary-button" type="submit">添加模块</button>
        </form>
      </section>
    </div>

    <div class="learning-footer">
      <p>完成观察后，打开飞书文档回答每个问题，再点击重置恢复初始状态。</p>
      <button class="link-button" type="button" @click="reset">重置实验</button>
    </div>
  </main>
</template>

