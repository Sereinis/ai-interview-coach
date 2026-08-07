import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { knowledgeApi } from '../api/knowledge'

export const useKnowledgeStore = defineStore('knowledge', () => {
  const documents = ref([])
  const loading = ref(false)
  const uploading = ref(false)
  const readyCount = computed(() =>
    documents.value.filter((document) => document.status === 'READY').length,
  )

  async function loadDocuments() {
    loading.value = true
    try {
      documents.value = await knowledgeApi.listDocuments()
    } finally {
      loading.value = false
    }
  }

  async function uploadDocument(file) {
    uploading.value = true
    try {
      const document = await knowledgeApi.uploadDocument(file)
      documents.value = [document, ...documents.value]
      return document
    } finally {
      uploading.value = false
    }
  }

  async function renameDocument(document, title) {
    const updated = await knowledgeApi.updateDocument(document.id, {
      title,
      sourceType: document.sourceType,
      fileName: document.fileName,
      status: document.status,
    })
    const index = documents.value.findIndex((item) => item.id === document.id)
    if (index >= 0) documents.value[index] = updated
    return updated
  }

  async function deleteDocument(id) {
    await knowledgeApi.deleteDocument(id)
    documents.value = documents.value.filter((document) => document.id !== id)
  }

  return {
    documents,
    loading,
    uploading,
    readyCount,
    loadDocuments,
    uploadDocument,
    renameDocument,
    deleteDocument,
  }
})

