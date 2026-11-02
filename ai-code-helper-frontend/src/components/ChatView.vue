<script setup>
import { nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { chatStream } from '../api/chat'
import {
  createSession,
  deleteSession,
  listMessages,
  listSessions,
} from '../api/session'
import { renderMarkdown } from '../utils/markdown'

const props = defineProps({
  user: { type: Object, default: null },
})
const emit = defineEmits(['logout'])

const ROLE_USER = 'user'
const ROLE_AI = 'ai'

const sessions = ref([])            // 会话列表
const activeSessionId = ref(null)   // 当前会话 id（即 memoryId）
const messages = reactive([])       // 当前会话的消息
const inputText = ref('')
const streaming = ref(false)        // 是否正在接收 AI 流式回复
const loadingSessions = ref(false)
const loadingMessages = ref(false)
const errorMessage = ref('')

const messageListRef = ref(null)
const inputRef = ref(null)
let abortCurrent = null

const suggestions = [
  'Java HashMap 的底层原理是什么？',
  '介绍几种常见的 JVM 垃圾回收器',
  'MySQL 索引为什么会失效？',
  '小程序 + 高并发系统如何设计？',
]

/* ---------------- 工具方法 ---------------- */

const formatTime = () => {
  const now = new Date()
  const hh = String(now.getHours()).padStart(2, '0')
  const mm = String(now.getMinutes()).padStart(2, '0')
  return `${hh}:${mm}`
}

// 后端返回 ISO 时间（2026-10-31T17:36:04），转成「10-31 17:36」
const formatUpdatedAt = (value) => {
  if (!value) return ''
  return String(value).replace('T', ' ').slice(5, 16)
}

const scrollToBottom = () => {
  nextTick(() => {
    const el = messageListRef.value
    if (el) el.scrollTop = el.scrollHeight
  })
}

const appendMessage = (role, content, time) => {
  messages.push({ role, content, time: time || formatTime() })
  scrollToBottom()
}

const isAuthError = (err) => err?.response?.status === 401

const handleRequestError = (err) => {
  if (isAuthError(err)) {
    emit('logout')
    return
  }
  errorMessage.value = err.response?.data?.message || err.message || '请求失败'
}

/* ---------------- 会话管理 ---------------- */

const refreshSessions = async () => {
  loadingSessions.value = true
  try {
    const { data } = await listSessions()
    sessions.value = data
  } catch (err) {
    handleRequestError(err)
  } finally {
    loadingSessions.value = false
  }
}

const stopStreaming = () => {
  if (abortCurrent) abortCurrent()
  abortCurrent = null
  streaming.value = false
}

const selectSession = async (sessionId) => {
  if (sessionId === activeSessionId.value && messages.length) return
  if (streaming.value) stopStreaming()

  activeSessionId.value = sessionId
  messages.length = 0
  errorMessage.value = ''
  loadingMessages.value = true
  try {
    const { data } = await listMessages(sessionId)
    messages.length = 0
    data.forEach((item) => {
      messages.push({ role: item.role, content: item.content, time: item.time })
    })
    scrollToBottom()
  } catch (err) {
    handleRequestError(err)
  } finally {
    loadingMessages.value = false
  }
}

// 新建会话：只创建空会话，等用户发第一条消息后由后端生成标题
const newSession = async () => {
  if (streaming.value) stopStreaming()
  errorMessage.value = ''
  try {
    const { data } = await createSession()
    activeSessionId.value = data.sessionId
    messages.length = 0
    await refreshSessions()
    inputRef.value?.focus()
  } catch (err) {
    handleRequestError(err)
  }
}

const removeSession = async (sessionId) => {
  if (!window.confirm('确定删除这个会话吗？删除后无法恢复。')) return
  try {
    await deleteSession(sessionId)
    if (sessionId === activeSessionId.value) {
      if (streaming.value) stopStreaming()
      activeSessionId.value = null
      messages.length = 0
    }
    await refreshSessions()
    // 删除当前会话后自动选中最近的一个
    if (!activeSessionId.value && sessions.value.length) {
      await selectSession(sessions.value[0].id)
    }
  } catch (err) {
    handleRequestError(err)
  }
}

/* ---------------- 发送消息 ---------------- */

const ensureSession = async () => {
  if (activeSessionId.value) return activeSessionId.value
  const { data } = await createSession()
  activeSessionId.value = data.sessionId
  return data.sessionId
}

const send = async () => {
  const message = inputText.value.trim()
  if (!message || streaming.value || loadingMessages.value) return

  errorMessage.value = ''
  streaming.value = true

  let sessionId
  try {
    sessionId = await ensureSession()
  } catch (err) {
    streaming.value = false
    handleRequestError(err)
    return
  }

  appendMessage(ROLE_USER, message)
  inputText.value = ''

  // 追加一条空的 AI 消息，流式分片将持续追加到 content 上
  const aiMessage = reactive({ role: ROLE_AI, content: '', time: formatTime() })
  messages.push(aiMessage)
  scrollToBottom()

  abortCurrent = chatStream(sessionId, message, {
    onChunk: (chunk) => {
      aiMessage.content += chunk
      scrollToBottom()
    },
    onDone: () => {
      streaming.value = false
      abortCurrent = null
      inputRef.value?.focus()
      // 刷新会话列表：标题（首条消息）和更新时间会变化
      refreshSessions()
    },
    onError: (err) => {
      aiMessage.content +=
        aiMessage.content ? '\n\n[连接中断]' : '[抱歉，连接服务失败，请确认后端已启动！]'
      errorMessage.value = `请求失败：${err.message}`
      streaming.value = false
      abortCurrent = null
      scrollToBottom()
    },
  })
}

/* ---------------- 复制代码块 ---------------- */

const copyText = async (text) => {
  if (navigator.clipboard?.writeText) {
    try {
      await navigator.clipboard.writeText(text)
      return
    } catch {
      // NotAllowedError 等情况：继续走下方兜底方案
    }
  }
  const textarea = document.createElement('textarea')
  textarea.value = text
  textarea.style.position = 'fixed'
  textarea.style.opacity = '0'
  document.body.appendChild(textarea)
  textarea.focus()
  textarea.select()
  const ok = document.execCommand('copy')
  document.body.removeChild(textarea)
  if (!ok) throw new Error('copy failed')
}

const handleChatListClick = async (e) => {
  const btn = e.target.closest('.code-copy-btn')
  if (!btn) return
  const code = btn.closest('.code-block')?.querySelector('pre code')
  if (!code) return

  try {
    await copyText(code.innerText)
    btn.textContent = '已复制'
    btn.classList.add('copied')
  } catch {
    btn.textContent = '复制失败'
  }
  clearTimeout(btn._copyTimer)
  btn._copyTimer = setTimeout(() => {
    btn.textContent = '复制'
    btn.classList.remove('copied')
  }, 1500)
}

/* ---------------- 生命周期 ---------------- */

onMounted(async () => {
  await refreshSessions()
  if (sessions.value.length) {
    await selectSession(sessions.value[0].id)
  }
  inputRef.value?.focus()
})

onBeforeUnmount(() => {
  if (abortCurrent) abortCurrent()
})
</script>

<template>
  <div class="app-shell">
    <!-- 左侧：历史会话列表 -->
    <aside class="sidebar">
      <div class="sidebar-brand">
        <span class="sidebar-logo">🤖</span>
        <div>
          <h2>AI 编程小助手</h2>
          <span>历史会话</span>
        </div>
      </div>

      <button class="btn-new-session" @click="newSession">＋ 新建会话</button>

      <div class="session-list">
        <div
          v-for="item in sessions"
          :key="item.id"
          :class="['session-item', { active: item.id === activeSessionId }]"
          @click="selectSession(item.id)"
        >
          <div class="session-title">{{ item.title || '新会话' }}</div>
          <div class="session-meta">{{ formatUpdatedAt(item.updatedAt) }}</div>
          <button class="session-del" title="删除会话" @click.stop="removeSession(item.id)">✕</button>
        </div>
        <div v-if="!sessions.length && !loadingSessions" class="session-empty">
          暂无会话，点击上方「新建会话」开始
        </div>
      </div>

      <div class="sidebar-footer">
        <span class="user-name">👤 {{ user?.username }}</span>
        <button class="btn-logout" @click="$emit('logout')">退出登录</button>
      </div>
    </aside>

    <!-- 右侧：对话区域 -->
    <div class="chat-app">
      <header class="chat-header">
        <div class="header-left">
          <span class="logo">💬</span>
          <div class="header-title">
            <h1>{{ sessions.find((s) => s.id === activeSessionId)?.title || '新会话' }}</h1>
            <span v-if="activeSessionId" class="sub-title">会话 ID：{{ activeSessionId }}</span>
            <span v-else class="sub-title">发送第一条消息即可开始</span>
          </div>
        </div>
        <div class="header-right">
          <button class="btn-reset" :disabled="streaming" @click="newSession">新建会话</button>
        </div>
      </header>

      <main ref="messageListRef" class="chat-list" @click="handleChatListClick">
        <div v-if="loadingMessages" class="list-hint">正在加载历史消息…</div>

        <div
          v-for="(msg, index) in messages"
          :key="index"
          class="chat-row"
          :class="msg.role === 'user' ? 'chat-row--user' : 'chat-row--ai'"
        >
          <div v-if="msg.role === 'ai'" class="avatar">🤖</div>
          <div class="bubble-wrap">
            <div class="bubble">
              <!-- AI 消息：渲染为 Markdown（含代码高亮），内容已经 DOMPurify 消毒 -->
              <template v-if="msg.role === 'ai'">
                <div class="md-body" v-html="renderMarkdown(msg.content)"></div>
                <span
                  v-if="streaming && index === messages.length - 1 && msg.content"
                  class="cursor"
                ></span>
              </template>
              <!-- 用户消息：纯文本展示，避免 XSS -->
              <span v-else class="bubble-text">{{ msg.content }}</span>
            </div>
            <div class="meta">{{ msg.role === 'user' ? '我' : 'AI 助手' }} · {{ msg.time }}</div>
          </div>
          <div v-if="msg.role === 'user'" class="avatar avatar--user">🙋</div>
        </div>

        <!-- 空会话引导 -->
        <div v-if="!messages.length && !loadingMessages" class="welcome">
          <div class="welcome-logo">🤖</div>
          <p class="welcome-title">您好，我是 AI 编程小助手</p>
          <p class="welcome-text">
            可以问我编程学习、框架原理、求职面试等相关问题，支持多轮连续对话，<br />
            会话记录会按用户保存，下次登录可继续。
          </p>
          <div class="welcome-suggestions">
            <button v-for="item in suggestions" :key="item" class="suggestion" @click="inputText = item">
              {{ item }}
            </button>
          </div>
        </div>

        <div v-if="streaming && !messages[messages.length - 1]?.content" class="typing-hint">
          AI 助手正在思考中<span class="dot">.</span><span class="dot">.</span><span class="dot">.</span>
        </div>
      </main>

      <div v-if="errorMessage" class="error-bar">{{ errorMessage }}</div>

      <footer class="chat-input">
        <div class="input-row">
          <input
            ref="inputRef"
            v-model="inputText"
            type="text"
            placeholder="请输入你的编程 / 面试问题，Enter 发送"
            :disabled="streaming"
            maxlength="2000"
            @keydown.enter.exact.prevent="send"
          />
          <button class="btn-send" :disabled="streaming || !inputText.trim()" @click="send">
            {{ streaming ? '回复中…' : '发送' }}
          </button>
        </div>
      </footer>
    </div>
  </div>
</template>
