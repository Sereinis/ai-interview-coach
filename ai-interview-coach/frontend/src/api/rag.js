import { getAccessToken } from '../utils/tokenStorage'
import { apiUrl } from './config'

export async function chatRag(payload) {
  const response = await fetch(apiUrl('/rag/chat'), {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${getAccessToken()}`,
    },
    body: JSON.stringify(payload),
  })

  if (!response.ok) {
    throw await toHttpError(response)
  }
  return response.json()
}

function parseEventBlock(block) {
  const lines = block.split(/\r?\n/)
  const eventName = lines.find((line) => line.startsWith('event:'))?.slice(6).trim()
  const data = lines
    .filter((line) => line.startsWith('data:'))
    .map((line) => line.slice(5).trimStart())
    .join('\n')

  if (!data) return null

  try {
    const parsed = JSON.parse(data)
    return { eventName, type: parsed.type ?? eventName, data: parsed.data }
  } catch {
    return { eventName, type: eventName, data }
  }
}

async function toHttpError(response) {
  let body = null
  try {
    body = await response.json()
  } catch {
    // 保留状态码作为兜底错误。
  }
  const error = new Error(body?.message || `RAG 请求失败（HTTP ${response.status}）`)
  error.response = { status: response.status, data: body }
  return error
}

export async function streamRag(payload, { signal, onEvent } = {}) {
  const response = await fetch(apiUrl('/rag/chat/stream'), {
    method: 'POST',
    headers: {
      Accept: 'text/event-stream',
      'Content-Type': 'application/json',
      Authorization: `Bearer ${getAccessToken()}`,
    },
    body: JSON.stringify(payload),
    signal,
  })

  if (!response.ok) {
    throw await toHttpError(response)
  }
  if (!response.body) throw new Error('浏览器不支持流式响应')

  const reader = response.body.getReader()
  const decoder = new TextDecoder()
  let buffer = ''

  while (true) {
    const { value, done } = await reader.read()
    buffer += decoder.decode(value || new Uint8Array(), { stream: !done })
    const blocks = buffer.split(/\r?\n\r?\n/)
    buffer = blocks.pop() || ''

    for (const block of blocks) {
      const event = parseEventBlock(block)
      if (event) onEvent?.(event)
    }

    if (done) break
  }

  const finalEvent = parseEventBlock(buffer)
  if (finalEvent) onEvent?.(finalEvent)
}
