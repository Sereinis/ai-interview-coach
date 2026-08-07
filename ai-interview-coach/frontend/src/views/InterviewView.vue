<script setup>
import { computed, onMounted, ref } from 'vue'
import { useInterviewStore } from '../stores/interview'
import { getApiErrorMessage } from '../utils/apiError'

const store = useInterviewStore()
const topic = ref('Java、Spring Boot 与 MySQL')
const difficulty = ref('MEDIUM')
const maxRounds = ref(5)
const answer = ref('')
const pageError = ref('')
const successMessage = ref('')

const session = computed(() => store.session)
const round = computed(() => store.currentRound)
const finished = computed(() => session.value?.status === 'COMPLETED')

function scoreClass(score) {
  if (score >= 80) return 'score-good'
  if (score >= 60) return 'score-normal'
  return 'score-low'
}

async function createSession() {
  pageError.value = ''
  successMessage.value = ''
  try {
    await store.createSession({ topic: topic.value.trim(), difficulty: difficulty.value, maxRounds: Number(maxRounds.value) })
    answer.value = ''
  } catch (error) {
    pageError.value = getApiErrorMessage(error, '创建面试失败，请稍后重试')
  }
}

async function submitAnswer() {
  if (!answer.value.trim() || !round.value) return
  pageError.value = ''
  successMessage.value = ''
  try {
    await store.submitAnswer({ answer: answer.value.trim(), topK: 3, minScore: 0.55 })
    answer.value = ''
    successMessage.value = store.session?.status === 'COMPLETED' ? '面试已完成' : '回答已评估，进入下一轮'
  } catch (error) {
    pageError.value = getApiErrorMessage(error, '回答评估失败，请稍后重试')
  }
}

async function completeSession() {
  if (!session.value) return
  try {
    await store.completeSession()
    successMessage.value = '面试已结束'
  } catch (error) {
    pageError.value = getApiErrorMessage(error, '结束面试失败')
  }
}

async function openHistory(id) {
  pageError.value = ''
  try {
    await store.openSession(id)
    answer.value = ''
  } catch (error) {
    pageError.value = getApiErrorMessage(error, '面试详情加载失败')
  }
}

onMounted(async () => {
  try {
    await Promise.all([store.loadHistory(), store.loadStatistics()])
  } catch (error) {
    pageError.value = getApiErrorMessage(error, '面试历史加载失败')
  }
})
</script>

<template>
  <section class="page-container interview-page">
    <div class="interview-hero">
      <div><span class="eyebrow">AI MOCK INTERVIEW</span><h1>模拟面试工作台</h1><p>让 AI 根据你的知识库提问、评估回答，并针对薄弱点继续追问。</p></div>
      <div class="interview-stat"><strong>{{ store.statistics?.totalSessions ?? 0 }}</strong><span>次历史面试</span></div>
    </div>

    <p v-if="pageError" class="error-message">{{ pageError }}</p>
    <p v-if="successMessage" class="success-message">{{ successMessage }}</p>

    <div class="interview-layout">
      <aside class="interview-sidebar">
        <article class="content-card session-setup">
          <span class="eyebrow">NEW SESSION</span><h2>创建面试</h2>
          <form class="form-stack compact" @submit.prevent="createSession">
            <label><span>面试主题</span><input v-model.trim="topic" required maxlength="200" /></label>
            <label><span>难度</span><select v-model="difficulty"><option value="EASY">简单</option><option value="MEDIUM">中等</option><option value="HARD">困难</option></select></label>
            <label><span>最多轮数</span><input v-model.number="maxRounds" type="number" min="1" max="10" /></label>
            <button class="primary-button" type="submit" :disabled="store.loading">{{ store.loading ? '生成首题…' : '开始面试' }}</button>
          </form>
        </article>

        <article class="content-card history-card">
          <div class="card-heading-row"><div><span class="eyebrow">HISTORY</span><h2>历史面试</h2></div><span class="muted">{{ store.history.total }}</span></div>
          <div v-if="!store.history.items.length" class="small-empty">还没有面试记录</div>
          <button v-for="item in store.history.items" :key="item.id" class="history-item" type="button" @click="openHistory(item.id)">
            <span><strong>{{ item.topic }}</strong><small>{{ item.difficulty }} · {{ item.answeredRounds }}/{{ item.maxRounds }} 轮</small></span>
            <b :class="scoreClass(item.averageScore)">{{ item.averageScore == null ? '-' : item.averageScore.toFixed(0) }}</b>
          </button>
        </article>
      </aside>

      <main class="interview-main">
        <article v-if="!session" class="content-card interview-empty"><span class="module-icon">IV</span><h2>准备开始你的第一次模拟面试</h2><p class="muted">设置主题、难度和轮数，AI 会先生成第一道问题。</p></article>
        <template v-else>
          <article class="content-card session-header"><div><span class="eyebrow">{{ session.difficulty }} · {{ session.status }}</span><h2>{{ session.topic }}</h2></div><div class="round-progress">{{ store.answeredRounds }} / {{ session.maxRounds }} 轮</div></article>
          <article class="content-card question-card">
            <div class="question-label">第 {{ round?.roundNumber }} 轮 · {{ round?.questionType === 'FOLLOW_UP' ? '针对性追问' : '初始问题' }}</div>
            <h2>{{ round?.question }}</h2>
            <div v-if="round?.targetPoint" class="target-point">本轮关注：{{ round.targetPoint }}</div>
            <template v-if="round?.answer || finished">
              <div class="submitted-answer"><span>你的回答</span><p>{{ round.answer }}</p></div>
              <div v-if="round.totalScore != null" class="evaluation-panel">
                <div class="score-circle" :class="scoreClass(round.totalScore)">{{ round.totalScore }}<small>/100</small></div>
                <div class="score-grid"><span>准确性 <b>{{ round.accuracyScore }}</b></span><span>完整性 <b>{{ round.completenessScore }}</b></span><span>表达清晰度 <b>{{ round.clarityScore }}</b></span></div>
              </div>
              <div class="feedback-columns"><div><h3>做得好的地方</h3><ul><li v-for="item in round.strengths" :key="item">{{ item }}</li></ul></div><div><h3>需要加强</h3><ul><li v-for="item in round.missingPoints" :key="item">{{ item }}</li></ul></div></div>
              <div v-if="round.improvementAdvice" class="advice-box"><strong>改进建议</strong><p>{{ round.improvementAdvice }}</p></div>
            </template>
            <form v-else class="answer-form" @submit.prevent="submitAnswer">
              <textarea v-model="answer" rows="9" maxlength="10000" placeholder="在这里写下你的回答…"></textarea>
              <div class="answer-form-footer"><span class="muted">{{ answer.length }}/10000</span><div><button class="secondary-button" type="button" @click="completeSession">提前结束</button><button class="primary-button" type="submit" :disabled="store.submitting || !answer.trim()">{{ store.submitting ? 'AI 评估中…' : '提交回答' }}</button></div></div>
            </form>
          </article>
          <button v-if="finished" class="secondary-button new-session-button" type="button" @click="store.resetSession">开始新的面试</button>
        </template>
      </main>
    </div>
  </section>
</template>

