<script setup>
import { computed, onMounted, ref } from 'vue'
import { useKnowledgeStore } from '../stores/knowledge'
import { getApiErrorMessage } from '../utils/apiError'

const knowledgeStore = useKnowledgeStore()
const fileInput = ref(null)
const pageError = ref('')
const successMessage = ref('')
const editingId = ref(null)
const editingTitle = ref('')
const allowedExtensions = ['txt', 'md', 'pdf']
const maxFileSize = 10 * 1024 * 1024
const documents = computed(() => knowledgeStore.documents)

function extensionOf(fileName) {
  return fileName?.split('.').pop()?.toLowerCase() ?? ''
}

function formatDate(value) {
  if (!value) return '-'
  return new Intl.DateTimeFormat('zh-CN', { dateStyle: 'medium', timeStyle: 'short' }).format(new Date(value))
}

function triggerFileSelect() {
  fileInput.value?.click()
}

async function handleFileChange(event) {
  const file = event.target.files?.[0]
  event.target.value = ''
  if (!file) return
  pageError.value = ''
  successMessage.value = ''
  const extension = extensionOf(file.name)
  if (!allowedExtensions.includes(extension)) {
    pageError.value = '只支持 TXT、Markdown 和 PDF 文件'
    return
  }
  if (file.size === 0) {
    pageError.value = '不能上传空文件'
    return
  }
  if (file.size > maxFileSize) {
    pageError.value = '文件大小不能超过 10MB'
    return
  }
  try {
    const document = await knowledgeStore.uploadDocument(file)
    successMessage.value = `“${document.title}”上传并处理成功`
  } catch (error) {
    pageError.value = getApiErrorMessage(error, '文档上传失败，请稍后重试')
  }
}

function startRename(document) {
  editingId.value = document.id
  editingTitle.value = document.title
}

function cancelRename() {
  editingId.value = null
  editingTitle.value = ''
}

async function saveRename(document) {
  const title = editingTitle.value.trim()
  if (!title) {
    pageError.value = '文档标题不能为空'
    return
  }
  try {
    await knowledgeStore.renameDocument(document, title)
    successMessage.value = '文档标题已更新'
    cancelRename()
  } catch (error) {
    pageError.value = getApiErrorMessage(error, '文档标题更新失败')
  }
}

async function removeDocument(document) {
  if (!window.confirm(`确定删除“${document.title}”吗？`)) return
  try {
    await knowledgeStore.deleteDocument(document.id)
    successMessage.value = '文档已删除'
  } catch (error) {
    pageError.value = getApiErrorMessage(error, '文档删除失败')
  }
}

onMounted(async () => {
  try {
    await knowledgeStore.loadDocuments()
  } catch (error) {
    pageError.value = getApiErrorMessage(error, '知识库加载失败')
  }
})
</script>

<template>
  <section class="page-container knowledge-page">
    <div class="knowledge-hero">
      <div>
        <span class="eyebrow">KNOWLEDGE BASE</span>
        <h1>我的知识库</h1>
        <p>上传资料，后端会自动完成解析、分块、向量化和入库。</p>
      </div>
      <div class="knowledge-stat"><strong>{{ knowledgeStore.readyCount }}</strong><span>个可检索文档</span></div>
    </div>

    <div class="upload-toolbar content-card">
      <div><h2>添加知识文档</h2><p class="muted">支持 TXT、Markdown、PDF，单个文件不超过 10MB。</p></div>
      <input ref="fileInput" class="visually-hidden" type="file" accept=".txt,.md,.pdf,text/plain,text/markdown,application/pdf" @change="handleFileChange" />
      <button class="primary-button" type="button" :disabled="knowledgeStore.uploading" @click="triggerFileSelect">{{ knowledgeStore.uploading ? '处理中…' : '选择文件上传' }}</button>
    </div>

    <p v-if="pageError" class="error-message">{{ pageError }}</p>
    <p v-if="successMessage" class="success-message">{{ successMessage }}</p>

    <div class="section-heading knowledge-heading"><div><span class="eyebrow">DOCUMENTS</span><h2>文档列表</h2></div><span class="muted">共 {{ documents.length }} 个文档</span></div>
    <div v-if="knowledgeStore.loading" class="content-card loading-card">正在加载知识库…</div>
    <div v-else-if="documents.length === 0" class="content-card empty-knowledge"><span class="module-icon">KB</span><h2>还没有知识文档</h2><p class="muted">上传第一份资料，开始构建个人知识库。</p><button class="secondary-button" type="button" @click="triggerFileSelect">上传第一份文档</button></div>
    <div v-else class="document-list">
      <article v-for="document in documents" :key="document.id" class="content-card document-card">
        <div class="document-icon">{{ document.sourceType || extensionOf(document.fileName).toUpperCase() }}</div>
        <div v-if="editingId === document.id" class="document-main editing-document"><input v-model="editingTitle" aria-label="文档标题" @keyup.enter="saveRename(document)" @keyup.esc="cancelRename" /><small>{{ document.fileName }}</small></div>
        <div v-else class="document-main"><h3>{{ document.title }}</h3><small>{{ document.fileName }} · {{ formatDate(document.updatedAt || document.createdAt) }}</small></div>
        <span class="document-status" :class="`status-${document.status?.toLowerCase()}`">{{ document.status }}</span>
        <div class="document-actions">
          <template v-if="editingId === document.id"><button class="link-button action-primary" type="button" @click="saveRename(document)">保存</button><button class="link-button" type="button" @click="cancelRename">取消</button></template>
          <template v-else><button class="link-button" type="button" @click="startRename(document)">重命名</button><button class="link-button action-danger" type="button" @click="removeDocument(document)">删除</button></template>
        </div>
      </article>
    </div>
    <div class="knowledge-note"><strong>当前处理链路</strong><span>文件保存 → 文本解析 → TextChunk 分块 → BGE-M3 向量化 → PGVector 入库</span></div>
  </section>
</template>

