import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { interviewApi } from '../api/interview'

export const useInterviewStore = defineStore('interview', () => {
  const session = ref(null)
  const history = ref({ items: [], total: 0, page: 1, totalPages: 0 })
  const statistics = ref(null)
  const loading = ref(false)
  const submitting = ref(false)
  const errorMessage = ref('')

  const currentRound = computed(() => {
    const rounds = session.value?.rounds ?? []
    return rounds.find((round) => !round.answer) ?? rounds[rounds.length - 1] ?? null
  })

  const answeredRounds = computed(() =>
    (session.value?.rounds ?? []).filter((round) => round.answer).length,
  )

  async function createSession(payload) {
    loading.value = true
    errorMessage.value = ''
    try {
      session.value = await interviewApi.createSession(payload)
      return session.value
    } finally {
      loading.value = false
    }
  }

  async function submitAnswer(payload) {
    if (!session.value) return
    submitting.value = true
    errorMessage.value = ''
    try {
      session.value = await interviewApi.submitAnswer(session.value.id, payload)
      return session.value
    } finally {
      submitting.value = false
    }
  }

  async function completeSession() {
    if (!session.value) return
    session.value = await interviewApi.completeSession(session.value.id)
  }

  async function loadHistory() {
    history.value = await interviewApi.listHistory()
  }

  async function loadStatistics() {
    statistics.value = await interviewApi.getStatistics()
  }

  async function openSession(id) {
    loading.value = true
    try {
      session.value = await interviewApi.getSession(id)
    } finally {
      loading.value = false
    }
  }

  function resetSession() {
    session.value = null
    errorMessage.value = ''
  }

  return {
    session,
    history,
    statistics,
    loading,
    submitting,
    errorMessage,
    currentRound,
    answeredRounds,
    createSession,
    submitAnswer,
    completeSession,
    loadHistory,
    loadStatistics,
    openSession,
    resetSession,
  }
})

