<template>
  <div
    class="ai-fab"
    :style="{ left: `${fabPosition.x}px`, top: `${fabPosition.y}px` }"
    @mousedown="startFabDrag"
    @touchstart.prevent="startFabTouchDrag"
    @click="toggleDialog"
  >
    AI
  </div>

  <div
    v-if="visible"
    class="ai-panel"
    :style="{
      left: `${panelPosition.x}px`,
      top: `${panelPosition.y}px`,
      width: `${panelSize.width}px`,
      height: `${panelSize.height}px`
    }"
  >
    <div class="ai-header" @mousedown="startPanelDrag" @touchstart.prevent="startPanelTouchDrag">
      <span>AI助手</span>
      <button @click.stop="visible = false">关闭</button>
    </div>

    <div ref="messageRef" class="ai-messages">
      <div v-for="(item, idx) in messages" :key="idx" :class="['msg', item.role]">
        <div v-if="item.role === 'assistant'" class="msg-markdown" v-html="renderMarkdown(item.content)"></div>
        <div v-else class="msg-user">{{ item.content }}</div>
      </div>
      <div v-if="thinking" class="thinking">
        <span>思考中</span>
        <span class="dots"><i></i><i></i><i></i></span>
      </div>
    </div>

    <div class="ai-quick">
      <button @click="askDefault" :disabled="loading">分析热销商品</button>
      <button class="thinking-switch" @click="enableThinking = !enableThinking" :disabled="loading">
        {{ enableThinking ? '深度思考: 开' : '深度思考: 关' }}
      </button>
      <select v-model="selectedModel" class="model-select" :disabled="loading">
        <option v-for="item in modelOptions" :key="item" :value="item">{{ item }}</option>
      </select>
    </div>

    <div class="ai-input">
      <input
        v-model="question"
        placeholder="输入问题，例如：推荐现在最值得买的3款商品"
        @keydown.enter="sendQuestion"
      />
      <button :disabled="loading || !question.trim()" @click="sendQuestion">{{ loading ? '分析中...' : '发送' }}</button>
    </div>

    <div class="ai-resizer" @mousedown.stop="startResizeMouse" @touchstart.prevent.stop="startResizeTouch"></div>
  </div>
</template>

<script setup>
import { nextTick, onBeforeUnmount, reactive, ref } from 'vue'
import { streamHotProductAiAnswer } from '@/api/ai'

const visible = ref(false)
const loading = ref(false)
const thinking = ref(false)
const enableThinking = ref(true)
const modelOptions = ['qwen3.6-max-preview', 'qwen3.6-plus', 'qwen3.6-flash', 'deepseek-v4-pro', 'glm-5.1']
const selectedModel = ref('qwen3.6-plus')
const question = ref('')
const messageRef = ref(null)
const messages = ref([{ role: 'assistant', content: '你好，我可以分析当前热销商品，帮你选择。' }])

const fabPosition = reactive({ x: window.innerWidth - 88, y: window.innerHeight - 120 })
const panelSize = reactive({ width: 400, height: 500 })
const panelPosition = reactive({
  x: Math.max(12, window.innerWidth - panelSize.width - 24),
  y: Math.max(12, window.innerHeight - panelSize.height - 24)
})

let activeAiMsg = null

const dragState = reactive({
  target: '',
  dragging: false,
  moved: false,
  offsetX: 0,
  offsetY: 0
})
const resizeState = reactive({
  resizing: false,
  startX: 0,
  startY: 0,
  startWidth: 0,
  startHeight: 0
})

const keepInViewport = (x, y, w, h) => {
  const maxX = window.innerWidth - w
  const maxY = window.innerHeight - h
  return { x: Math.max(0, Math.min(maxX, x)), y: Math.max(0, Math.min(maxY, y)) }
}

const onPointerMove = (clientX, clientY) => {
  if (resizeState.resizing) {
    const minWidth = 320
    const minHeight = 360
    const maxWidth = Math.max(minWidth, window.innerWidth - panelPosition.x - 8)
    const maxHeight = Math.max(minHeight, window.innerHeight - panelPosition.y - 8)
    panelSize.width = Math.max(minWidth, Math.min(maxWidth, resizeState.startWidth + (clientX - resizeState.startX)))
    panelSize.height = Math.max(minHeight, Math.min(maxHeight, resizeState.startHeight + (clientY - resizeState.startY)))
    return
  }

  if (!dragState.dragging) return
  if (dragState.target === 'fab') {
    const next = keepInViewport(clientX - dragState.offsetX, clientY - dragState.offsetY, 56, 56)
    if (Math.abs(next.x - fabPosition.x) > 2 || Math.abs(next.y - fabPosition.y) > 2) dragState.moved = true
    fabPosition.x = next.x
    fabPosition.y = next.y
    return
  }
  if (dragState.target === 'panel') {
    const next = keepInViewport(clientX - dragState.offsetX, clientY - dragState.offsetY, panelSize.width, panelSize.height)
    if (Math.abs(next.x - panelPosition.x) > 2 || Math.abs(next.y - panelPosition.y) > 2) dragState.moved = true
    panelPosition.x = next.x
    panelPosition.y = next.y
  }
}

const startDrag = (target, clientX, clientY) => {
  dragState.target = target
  dragState.dragging = true
  dragState.moved = false
  if (target === 'fab') {
    dragState.offsetX = clientX - fabPosition.x
    dragState.offsetY = clientY - fabPosition.y
  } else {
    dragState.offsetX = clientX - panelPosition.x
    dragState.offsetY = clientY - panelPosition.y
  }
}

const stopAllActions = () => {
  dragState.dragging = false
  resizeState.resizing = false
}

const startFabDrag = (e) => startDrag('fab', e.clientX, e.clientY)
const startPanelDrag = (e) => startDrag('panel', e.clientX, e.clientY)
const startFabTouchDrag = (e) => {
  const p = e.touches && e.touches[0]
  if (p) startDrag('fab', p.clientX, p.clientY)
}
const startPanelTouchDrag = (e) => {
  const p = e.touches && e.touches[0]
  if (p) startDrag('panel', p.clientX, p.clientY)
}
const startResizeMouse = (e) => {
  resizeState.resizing = true
  resizeState.startX = e.clientX
  resizeState.startY = e.clientY
  resizeState.startWidth = panelSize.width
  resizeState.startHeight = panelSize.height
}
const startResizeTouch = (e) => {
  const p = e.touches && e.touches[0]
  if (!p) return
  resizeState.resizing = true
  resizeState.startX = p.clientX
  resizeState.startY = p.clientY
  resizeState.startWidth = panelSize.width
  resizeState.startHeight = panelSize.height
}

const mouseMoveHandler = (e) => onPointerMove(e.clientX, e.clientY)
const touchMoveHandler = (e) => {
  const p = e.touches && e.touches[0]
  if (p) onPointerMove(p.clientX, p.clientY)
}

window.addEventListener('mousemove', mouseMoveHandler)
window.addEventListener('mouseup', stopAllActions)
window.addEventListener('touchmove', touchMoveHandler, { passive: false })
window.addEventListener('touchend', stopAllActions)

onBeforeUnmount(() => {
  window.removeEventListener('mousemove', mouseMoveHandler)
  window.removeEventListener('mouseup', stopAllActions)
  window.removeEventListener('touchmove', touchMoveHandler)
  window.removeEventListener('touchend', stopAllActions)
})

const toggleDialog = () => {
  if (dragState.dragging || dragState.moved || resizeState.resizing) {
    dragState.moved = false
    return
  }
  visible.value = !visible.value
}

const scrollToBottom = async () => {
  await nextTick()
  if (messageRef.value) messageRef.value.scrollTop = messageRef.value.scrollHeight
}

const askDefault = () => {
  question.value = '请分析当前哪些商品卖得最好，给出购买建议。'
  sendQuestion()
}

const sendQuestion = async () => {
  const text = question.value.trim()
  if (!text || loading.value) return

  visible.value = true
  loading.value = true
  thinking.value = true
  question.value = ''

  messages.value.push({ role: 'user', content: text })
  activeAiMsg = { role: 'assistant', content: '' }
  messages.value.push(activeAiMsg)
  await scrollToBottom()

  try {
    await streamHotProductAiAnswer(text, enableThinking.value, selectedModel.value, async (chunk) => {
      const value = chunk || ''
      if (!value || !activeAiMsg) return
      activeAiMsg.content += value
      if (value.trim()) thinking.value = false
      await scrollToBottom()
    })
  } catch (e) {
    if (activeAiMsg) {
      activeAiMsg.content += `请求失败：${e.message || '未知错误'}`
    }
  } finally {
    thinking.value = false
    loading.value = false
    if (activeAiMsg && !activeAiMsg.content.trim()) {
      activeAiMsg.content = '未收到AI返回内容，请稍后重试。'
    }
    await scrollToBottom()
    activeAiMsg = null
  }
}

const escapeHtml = (text) => text
  .replace(/&/g, '&amp;')
  .replace(/</g, '&lt;')
  .replace(/>/g, '&gt;')
  .replace(/"/g, '&quot;')
  .replace(/'/g, '&#39;')

const renderInline = (text) => {
  let html = escapeHtml(text)
  html = html.replace(/`([^`]+)`/g, '<code>$1</code>')
  html = html.replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
  html = html.replace(/\*([^*]+)\*/g, '<em>$1</em>')
  return html
}

const normalizeMarkdownSource = (source) => {
  const text = (source || '').trim()
  if (!text) return ''
  if (/^(\s*[-*]\s+)|(^\s*#{1,6}\s+)|(```)|(\n)/m.test(text)) return text
  if (/(\d+\.\s+)/.test(text)) return text.replace(/(\d+\.\s+)/g, '\n$1').trim()
  if (/[。；;]/.test(text)) {
    const parts = text.split(/(?<=[。；;])/).map(s => s.trim()).filter(Boolean)
    if (parts.length > 1) return parts.map(item => `- ${item}`).join('\n')
  }
  return text
}

const renderMarkdown = (source) => {
  const normalized = normalizeMarkdownSource(source)
  if (!normalized) return ''
  const lines = normalized.replace(/\r/g, '').split('\n')
  let html = ''
  let inUl = false
  let inCode = false
  for (const line of lines) {
    if (line.trim().startsWith('```')) {
      if (inCode) html += '</code></pre>'
      else html += '<pre><code>'
      inCode = !inCode
      continue
    }
    if (inCode) {
      html += `${escapeHtml(line)}\n`
      continue
    }
    const trimmed = line.trim()
    if (!trimmed) {
      if (inUl) {
        html += '</ul>'
        inUl = false
      }
      html += '<br />'
      continue
    }
    if (/^#{1,6}\s+/.test(trimmed)) {
      if (inUl) {
        html += '</ul>'
        inUl = false
      }
      const level = trimmed.match(/^#+/)[0].length
      html += `<h${level}>${renderInline(trimmed.replace(/^#{1,6}\s+/, ''))}</h${level}>`
      continue
    }
    if (/^[-*]\s+/.test(trimmed)) {
      if (!inUl) {
        html += '<ul>'
        inUl = true
      }
      html += `<li>${renderInline(trimmed.replace(/^[-*]\s+/, ''))}</li>`
      continue
    }
    if (inUl) {
      html += '</ul>'
      inUl = false
    }
    html += `<p>${renderInline(trimmed)}</p>`
  }
  if (inUl) html += '</ul>'
  if (inCode) html += '</code></pre>'
  return html
}
</script>

<style scoped>
.ai-fab {
  position: fixed;
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: linear-gradient(135deg, #1d4ed8, #14b8a6);
  color: #fff;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: grab;
  user-select: none;
  z-index: 1200;
  box-shadow: 0 10px 20px rgba(29, 78, 216, 0.3);
}

.ai-panel {
  position: fixed;
  min-width: 320px;
  min-height: 360px;
  max-width: calc(100vw - 8px);
  max-height: calc(100vh - 8px);
  background: linear-gradient(180deg, #ffffff 0%, #f8fbff 100%);
  border: 1px solid #e5ecff;
  border-radius: 12px;
  box-shadow: 0 18px 34px rgba(16, 24, 40, 0.2);
  z-index: 1200;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.ai-header {
  height: 46px;
  padding: 0 12px;
  border-bottom: 1px solid #e8efff;
  background: linear-gradient(90deg, #eef4ff, #f0fffb);
  display: flex;
  align-items: center;
  justify-content: space-between;
  cursor: move;
}

.ai-header button {
  border: none;
  background: transparent;
  color: #666;
  cursor: pointer;
}

.ai-messages {
  flex: 1;
  overflow-y: auto;
  padding: 10px;
}

.msg {
  margin-bottom: 10px;
  padding: 10px 12px;
  border-radius: 10px;
  line-height: 1.5;
}

.assistant {
  background: #f4f8ff;
  color: #1f2937;
  border: 1px solid #e4edff;
}

.user {
  background: #e8f3ff;
  color: #1e3a8a;
  border: 1px solid #cde2ff;
}

.msg-user {
  white-space: pre-wrap;
  word-break: break-word;
}

.msg-markdown :deep(p) { margin: 0 0 6px; }
.msg-markdown :deep(h1),
.msg-markdown :deep(h2),
.msg-markdown :deep(h3),
.msg-markdown :deep(h4),
.msg-markdown :deep(h5),
.msg-markdown :deep(h6) {
  margin: 0 0 6px;
  font-size: 14px;
}
.msg-markdown :deep(ul) {
  margin: 0;
  padding-left: 18px;
}
.msg-markdown :deep(li) { margin: 0 0 4px; }
.msg-markdown :deep(code) {
  background: #eef2ff;
  border-radius: 4px;
  padding: 1px 4px;
  font-family: Consolas, monospace;
}
.msg-markdown :deep(pre) {
  margin: 0 0 6px;
  background: #111827;
  color: #e5e7eb;
  border-radius: 8px;
  padding: 8px;
  overflow-x: auto;
}

.thinking {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: #6b7280;
  font-size: 13px;
  padding: 2px 2px 8px;
}

.dots {
  display: inline-flex;
  gap: 3px;
}

.dots i {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #9ca3af;
  animation: blink 1.1s infinite ease-in-out;
}

.dots i:nth-child(2) { animation-delay: 0.15s; }
.dots i:nth-child(3) { animation-delay: 0.3s; }

@keyframes blink {
  0%, 80%, 100% {
    opacity: 0.25;
    transform: translateY(0);
  }
  40% {
    opacity: 1;
    transform: translateY(-1px);
  }
}

.ai-quick {
  padding: 0 10px 8px;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.ai-quick button {
  border: 1px solid #dbeafe;
  background: #eff6ff;
  color: #1d4ed8;
  border-radius: 6px;
  padding: 6px 8px;
  cursor: pointer;
}

.thinking-switch {
  border-color: #bfdbfe;
  background: #f8fafc;
  color: #0f172a;
}

.model-select {
  border: 1px solid #dbeafe;
  background: #ffffff;
  color: #1f2937;
  border-radius: 6px;
  padding: 6px 8px;
  outline: none;
}

.ai-input {
  border-top: 1px solid #f0f0f0;
  padding: 10px;
  display: flex;
  gap: 8px;
}

.ai-input input {
  flex: 1;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  padding: 8px;
  outline: none;
}

.ai-input button {
  border: none;
  background: #1677ff;
  color: #fff;
  border-radius: 6px;
  padding: 0 12px;
  cursor: pointer;
}

.ai-input button:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.ai-resizer {
  position: absolute;
  right: 0;
  bottom: 0;
  width: 18px;
  height: 18px;
  cursor: nwse-resize;
  background:
    linear-gradient(135deg, transparent 0 45%, #9ca3af 45% 52%, transparent 52% 100%),
    linear-gradient(135deg, transparent 0 62%, #9ca3af 62% 69%, transparent 69% 100%),
    linear-gradient(135deg, transparent 0 79%, #9ca3af 79% 86%, transparent 86% 100%);
  opacity: 0.8;
}
</style>
