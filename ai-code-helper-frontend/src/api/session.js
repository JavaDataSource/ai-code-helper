import http from './http'

/** 新建会话，返回 { sessionId }（sessionId 即对话接口的 memoryId） */
export function createSession() {
  return http.post('/chat-session/create')
}

/** 当前用户的会话列表（最近更新的在前） */
export function listSessions() {
  return http.get('/chat-session/list')
}

/** 加载某个会话的历史消息 */
export function listMessages(sessionId) {
  return http.get(`/chat-session/${sessionId}/messages`)
}

/** 重命名会话 */
export function renameSession(sessionId, title) {
  return http.post(`/chat-session/${sessionId}/rename`, null, {
    params: { title },
  })
}

/** 删除会话（连同消息与会话记忆） */
export function deleteSession(sessionId) {
  return http.delete(`/chat-session/${sessionId}`)
}
