<script setup>
import { computed, onBeforeUnmount, ref } from 'vue'
import { useRouter } from 'vue-router'
import { chatRag, streamRag } from '../api/rag'
import { getApiErrorMessage } from '../utils/apiError'

const router = useRouter()
const question = ref('')
const topK = ref(3)
const minScore = ref(0.55)
const answer = ref('')
const sources = ref([])
const loading = ref(false)
const errorMessage = ref('')
const activeMode = ref('stream')
let abortController = null

const canAsk = computed(() => question.value.trim().length > 0 && !loading.value)

function resetAnswer() {
  answer.value = ''
  sources.value = []
  errorMessage.value = ''
}

function handleEvent(event) {
  if (event.type === 'sources') {
    sources.value = Array.isArray(event.data) ? event.data : []
  } else if (event.type === 'content') {
    answer.value += typeof event.data === 'string' ? event.data : ''
  } else if (event.type === 'error') {
    errorMessage.value = typeof event.data === 'string' ? event.data : 'RAG 回答生成失败'
  }
}

async function ask() {
  if (!canAsk.value) return
  resetAnswer()
  loading.value = true
  abortController = new AbortController()
  const payload = {
    question: question.value.trim(),
    topK: Number(topK.value),
    minScore: Number(minScore.value),
  }

  try {
    if (activeMode.value === 'normal') {
      const response = await chatRag(payload)
      answer.value = response.answer || ''
      sources.value = response.sources || []
    } else {
      await streamRag(payload, {
        signal: abortController.signal,
        onEvent: handleEvent,
      })
    }
  } catch (error) {
    if (error.name !== 'AbortError') {
      errorMessage.value = getApiErrorMessage(error, 'RAG 请求失败，请稍后重试')
    }
  } finally {
    loading.value = false
    abortController = null
  }
}

function stop() {
  abortController?.abort()
  loading.value = false
}

function formatScore(score) {
  return typeof score === 'number' ? score.toFixed(3) : '-'
}

onBeforeUnmount(() => abortController?.abort())
</script>

<template>
  <section class="page-container rag-page">
    <div class="rag-hero">
      <div>
        <span class="eyebrow">RAG KNOWLEDGE CHAT</span>
        <h1>向你的知识库提问</h1>
        <p>问题会先进行向量检索，再将相关文本块交给大模型回答。</p>
      </div>
      <div class="rag-flow-badge"><span>检索</span><b>→</b><span>增强</span><b>→</b><span>回答</span></div>
    </div>

    <div class="rag-layout">
      <section class="content-card rag-input-card">
        <div class="section-heading compact-heading">
          <div><span class="eyebrow">ASK QUESTION</span><h2>开始提问</h2></div>
        </div>
        <form @submit.prevent="ask">
          <textarea v-model="question" rows="5" placeholder="例如：请解释 Spring Boot 自动配置的原理" :disabled="loading"></textarea>
          <div class="rag-options">
            <label><span>Top K</span><input v-model.number="topK" type="number" min="1" max="10" :disabled="loading" /></label>
            <label><span>最低相似度</span><input v-model.number="minScore" type="number" min="0" max="1" step="0.05" :disabled="loading" /></label>
          </div>
          <div class="mode-switch" role="group" aria-label="回答模式">
            <button type="button" :class="{ active: activeMode === 'stream' }" :disabled="loading" @click="activeMode = 'stream'">流式回答</button>
            <button type="button" :class="{ active: activeMode === 'normal' }" :disabled="loading" @click="activeMode = 'normal'">完整回答</button>
          </div>
          <div class="rag-actions">
            <button v-if="loading" class="secondary-button" type="button" @click="stop">停止生成</button>
            <button v-else class="primary-button" type="submit" :disabled="!canAsk">发送问题</button>
            <RouterLink class="secondary-button" :to="{ name: 'knowledge' }">管理知识库</RouterLink>
          </div>
        </form>
      </section>

      <section class="content-card answer-card">
        <div class="section-heading compact-heading"><div><span class="eyebrow">ANSWER</span><h2>回答</h2></div><span v-if="loading" class="answer-loading">生成中…</span></div>
        <div v-if="!answer && !loading && !errorMessage" class="answer-empty"><span class="module-icon">AI</span><p>你的回答会显示在这里</p></div>
        <div v-else class="answer-content"><p v-if="answer">{{ answer }}</p><span v-if="loading && !answer" class="typing-indicator">正在检索知识库…</span></div>
        <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>
      </section>
    </div>

    <section v-if="sources.length" class="sources-section">
      <div class="section-heading compact-heading"><div><span class="eyebrow">SOURCES</span><h2>参考资料</h2></div><span class="muted">{{ sources.length }} 个相关文本块</span></div>
      <div class="source-list">
        <article v-for="(source, index) in sources" :key="source.id || `${source.documentId}-${source.chunkIndex}`" class="content-card source-card">
          <div class="source-index">{{ index + 1 }}</div>
          <div><h3>{{ source.documentTitle || '未命名文档' }}</h3><p>{{ source.content }}</p><small>相似度 {{ formatScore(source.score) }} · 分块 {{ source.chunkIndex }}</small></div>
        </article>
      </div>
    </section>
  </section>
</template>

