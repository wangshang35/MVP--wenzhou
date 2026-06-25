<template>
  <div class="mobile-login">
    <div class="login-bg">
      <div class="login-header">
        <div class="logo-icon">
          <van-icon name="manager-o" size="40" color="#fff" />
        </div>
        <h1 class="app-title">小微客户经理</h1>
        <p class="app-subtitle">展业工作台</p>
      </div>
      <div class="login-card">
        <van-form @submit="handleLogin" class="login-form">
          <van-cell-group inset>
            <van-field
              v-model="loginForm.userId"
              name="userId"
              label="账号"
              placeholder="请输入用户名"
              :rules="[{ required: true, message: '请输入用户名' }]"
              left-icon="contact"
              clearable
            />
            <van-field
              v-model="loginForm.password"
              name="password"
              label="密码"
              type="password"
              placeholder="请输入密码"
              :rules="[{ required: true, message: '请输入密码' }]"
              left-icon="lock"
              clearable
            />
          </van-cell-group>
          <div class="login-actions">
            <van-button
              round
              block
              type="primary"
              native-type="submit"
              class="login-btn"
              :loading="loading"
              loading-text="登录中..."
            >
              登录
            </van-button>
          </div>
        </van-form>
        <div class="theme-toggle">
          <van-button
            size="small"
            plain
            round
            @click="onToggleTheme"
            icon="setting-o"
          >
            {{ themeLabel }}
          </van-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { useTheme } from '../../theme/index.js'
import api from '../../utils/api.js'

var router = useRouter()
var { currentTheme, toggleTheme, getThemeInfo } = useTheme()

var loginForm = ref({
  userId: '',
  password: ''
})

var loading = ref(false)

var themeLabel = computed(function() {
  return getThemeInfo(currentTheme.value).label
})

function onToggleTheme() {
  toggleTheme()
}

async function handleLogin() {
  loading.value = true
  try {
    const result = await api.post('/auth/login', loginForm.value)
    localStorage.setItem('token', result.token)
    localStorage.setItem('refreshToken', result.refreshToken)
    localStorage.setItem('manager', JSON.stringify({
      userId: result.userId,
      userName: result.userName,
      orgId: result.orgId,
      userType: result.userType
    }))
    loading.value = false
    showToast({ message: '登录成功', type: 'success' })
    router.replace('/m/home')
  } catch (error) {
    loading.value = false
    showToast({ message: error.message || '登录失败', type: 'fail' })
  }
}
</script>

<style scoped>
.mobile-login {
  min-height: 100vh;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-dark) 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.login-bg {
  width: 100%;
  max-width: 400px;
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.logo-icon {
  width: 72px;
  height: 72px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  backdrop-filter: blur(10px);
}

.app-title {
  color: #FFFFFF;
  font-size: var(--font-xl);
  font-weight: 700;
  margin: 0 0 4px;
}

.app-subtitle {
  color: rgba(255, 255, 255, 0.8);
  font-size: var(--font-md);
  margin: 0;
}

.login-card {
  background: var(--card-bg);
  border-radius: var(--radius-lg);
  padding: 28px 16px 20px;
  box-shadow: var(--shadow-md);
}

.login-form {
  margin-top: 8px;
}

.login-form :deep(.van-cell-group--inset) {
  margin: 0;
  border-radius: var(--radius-md);
  overflow: hidden;
}

.login-form :deep(.van-field__label) {
  width: 50px;
  color: var(--text-secondary);
}

.login-form :deep(.van-cell) {
  background: var(--card-bg);
  padding: 12px 16px;
}

.login-actions {
  padding: 24px 16px 0;
}

.login-btn {
  height: 48px;
  font-size: var(--font-lg);
  font-weight: 600;
}

.theme-toggle {
  text-align: center;
  margin-top: 20px;
}

.theme-toggle :deep(.van-button) {
  border-color: var(--border-color);
  color: var(--text-secondary);
}
</style>
