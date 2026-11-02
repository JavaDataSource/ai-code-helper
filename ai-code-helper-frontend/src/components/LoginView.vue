<script setup>
import { computed, nextTick, ref } from 'vue'
import { login, register } from '../api/user'

const emit = defineEmits(['logged-in'])

const mode = ref('login') // login | register
const username = ref('')
const password = ref('')
const confirmPassword = ref('')
const loading = ref(false)
const errorMessage = ref('')
const usernameRef = ref(null)

const isRegister = computed(() => mode.value === 'register')
const submitText = computed(() => {
  if (loading.value) return isRegister.value ? '注册中…' : '登录中…'
  return isRegister.value ? '注 册' : '登 录'
})

const switchMode = (next) => {
  mode.value = next
  errorMessage.value = ''
  nextTick(() => usernameRef.value?.focus())
}

const submit = async () => {
  if (loading.value) return
  errorMessage.value = ''

  const name = username.value.trim()
  if (name.length < 2 || name.length > 20) {
    errorMessage.value = '用户名长度需在 2-20 个字符之间'
    return
  }
  if (password.value.length < 6 || password.value.length > 64) {
    errorMessage.value = '密码长度需在 6-64 个字符之间'
    return
  }
  if (isRegister.value && password.value !== confirmPassword.value) {
    errorMessage.value = '两次输入的密码不一致'
    return
  }

  loading.value = true
  try {
    if (isRegister.value) {
      await register(name, password.value)
    }
    const { data } = await login(name, password.value)
    emit('logged-in', { id: data.id, username: data.username })
  } catch (err) {
    errorMessage.value = err.response?.data?.message || '请求失败，请确认后端已启动'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-view">
    <div class="login-card">
      <div class="login-brand">
        <span class="login-logo">🤖</span>
        <h1>AI 编程小助手</h1>
        <p>登录后即可保存并管理你的历史会话</p>
      </div>

      <div class="login-tabs">
        <button :class="['login-tab', { active: mode === 'login' }]" @click="switchMode('login')">登录</button>
        <button :class="['login-tab', { active: mode === 'register' }]" @click="switchMode('register')">注册</button>
      </div>

      <form class="login-form" @submit.prevent="submit">
        <label class="login-field">
          <span>用户名</span>
          <input
            ref="usernameRef"
            v-model="username"
            type="text"
            maxlength="20"
            autocomplete="username"
            placeholder="2-20 个字符"
          />
        </label>
        <label class="login-field">
          <span>密码</span>
          <input
            v-model="password"
            type="password"
            maxlength="64"
            :autocomplete="isRegister ? 'new-password' : 'current-password'"
            placeholder="6-64 个字符"
          />
        </label>
        <label v-if="isRegister" class="login-field">
          <span>确认密码</span>
          <input
            v-model="confirmPassword"
            type="password"
            maxlength="64"
            autocomplete="new-password"
            placeholder="请再次输入密码"
          />
        </label>

        <div v-if="errorMessage" class="login-error">{{ errorMessage }}</div>

        <button class="btn-login" type="submit" :disabled="loading">{{ submitText }}</button>
      </form>

      <p class="login-tip">
        {{ isRegister ? '注册成功后将自动登录' : '还没有账号？点击右上角「注册」创建' }}
      </p>
    </div>
  </div>
</template>

<style scoped>
.login-view {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  background: radial-gradient(circle at 20% 20%, #eaf0ff 0%, #eef2f7 45%, #f7f9fc 100%);
}

.login-card {
  width: 100%;
  max-width: 380px;
  background: #fff;
  border-radius: 16px;
  padding: 30px 28px 24px;
  box-shadow: 0 18px 46px rgba(31, 45, 61, 0.12);
}

.login-brand {
  text-align: center;
  margin-bottom: 22px;
}

.login-logo {
  font-size: 40px;
  display: block;
  margin-bottom: 6px;
}

.login-brand h1 {
  font-size: 20px;
  color: #2c3e50;
}

.login-brand p {
  margin-top: 6px;
  font-size: 12px;
  color: #8a97ab;
}

.login-tabs {
  display: flex;
  gap: 6px;
  background: #f2f5fa;
  border-radius: 10px;
  padding: 4px;
  margin-bottom: 20px;
}

.login-tab {
  flex: 1;
  height: 34px;
  border: none;
  border-radius: 8px;
  background: transparent;
  color: #6b7a90;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.login-tab.active {
  background: #fff;
  color: #4f7cff;
  font-weight: 600;
  box-shadow: 0 2px 6px rgba(31, 45, 61, 0.08);
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.login-field {
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 13px;
  color: #5a6b84;
}

.login-field input {
  height: 40px;
  border: 1px solid #dde4ee;
  border-radius: 9px;
  padding: 0 12px;
  font-size: 14px;
  outline: none;
  transition: border-color 0.2s, box-shadow 0.2s;
}

.login-field input:focus {
  border-color: #6a5cff;
  box-shadow: 0 0 0 3px rgba(106, 92, 255, 0.15);
}

.login-error {
  font-size: 12px;
  color: #d9363e;
  background: #fff1f0;
  border: 1px solid #ffd9d6;
  border-radius: 8px;
  padding: 8px 10px;
}

.btn-login {
  height: 42px;
  border: none;
  border-radius: 10px;
  background: linear-gradient(135deg, #4f7cff, #6a5cff);
  color: #fff;
  font-size: 15px;
  letter-spacing: 2px;
  cursor: pointer;
  transition: opacity 0.2s;
  margin-top: 4px;
}

.btn-login:hover:not(:disabled) {
  opacity: 0.9;
}

.btn-login:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

.login-tip {
  margin-top: 16px;
  text-align: center;
  font-size: 12px;
  color: #9aa7b8;
}
</style>
