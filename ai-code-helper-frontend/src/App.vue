<script setup>
import { onMounted, ref } from 'vue'
import { currentUser, logout } from './api/user'
import ChatView from './components/ChatView.vue'
import LoginView from './components/LoginView.vue'

// checking | guest | loggedIn
const status = ref('checking')
const user = ref(null)

onMounted(async () => {
  try {
    const { data } = await currentUser()
    user.value = data
    status.value = 'loggedIn'
  } catch {
    // 401 表示尚未登录
    status.value = 'guest'
  }
})

const handleLoggedIn = (loggedUser) => {
  user.value = loggedUser
  status.value = 'loggedIn'
}

const handleLogout = async () => {
  try {
    await logout()
  } catch {
    // 忽略登出接口异常，前端仍然回到登录页
  }
  user.value = null
  status.value = 'guest'
}
</script>

<template>
  <div v-if="status === 'checking'" class="boot-view">
    <span class="boot-spinner"></span>
    <span>正在加载…</span>
  </div>
  <ChatView
    v-else-if="status === 'loggedIn'"
    :user="user"
    @logout="handleLogout"
  />
  <LoginView v-else @logged-in="handleLoggedIn" />
</template>

<style scoped>
.boot-view {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-size: 14px;
  color: #8a97ab;
  background: #eef2f7;
}

.boot-spinner {
  width: 16px;
  height: 16px;
  border: 2px solid #d3dbe6;
  border-top-color: #6a5cff;
  border-radius: 50%;
  animation: boot-rotate 0.8s linear infinite;
}

@keyframes boot-rotate {
  to {
    transform: rotate(360deg);
  }
}
</style>
