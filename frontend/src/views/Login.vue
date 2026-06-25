<template>
  <div class="login-container">
    <TechBackground />
    <div class="login-box">
      <div class="logo">
        <div class="logo-icon">
          <el-icon><component :is="OfficeBuilding" /></el-icon>
        </div>
      </div>
      <h2>小微客户经理展业工作台</h2>
      <el-form ref="loginFormRef" :model="loginForm" label-width="80px" @submit.prevent="handleLogin">
        <el-form-item label="用户名" prop="userId">
          <el-input v-model="loginForm.userId" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLogin" class="login-button">登录</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { OfficeBuilding } from '@element-plus/icons-vue'
import TechBackground from '../components/TechBackground.vue'
import api from '../utils/api.js'
import { usePermission } from '../composables/usePermission.js'

const { setLoginData } = usePermission()

const loginForm = ref({
  userId: 'user_admin',
  password: ''
})

const handleLogin = async () => {
  try {
    const result = await api.post('/auth/login', loginForm.value)
    localStorage.setItem('token', result.token)
    localStorage.setItem('manager', JSON.stringify({
      userId: result.userId,
      userName: result.userName,
      orgId: result.orgId,
      userType: result.userType
    }))
    setLoginData({
      roles: result.roles || [],
      permissions: result.permissions || []
    })
    ElMessage.success('登录成功')
    window.location.href = '/'
  } catch (error) {
    ElMessage.error(error.message || '登录失败')
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.login-box {
  position: relative;
  z-index: 10;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  padding: 40px;
  border-radius: 20px;
  box-shadow: 
    0 25px 50px -12px rgba(0, 0, 0, 0.25),
    0 0 40px rgba(99, 102, 241, 0.1);
  width: 420px;
  max-width: 90vw;
  text-align: center;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.logo-icon {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #6366f1 0%, #a855f7 100%);
  border-radius: 50%;
  margin: 0 auto 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36px;
  color: white;
  box-shadow: 0 10px 40px rgba(99, 102, 241, 0.4);
}

h2 {
  margin-bottom: 30px;
  color: #1a1a2e;
  font-weight: 600;
  font-size: 20px;
}

.login-button {
  width: 100%;
  height: 48px;
  font-size: 16px;
  background: linear-gradient(135deg, #6366f1 0%, #a855f7 100%);
  border: none;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 30px rgba(99, 102, 241, 0.4);
}

.login-button:active {
  transform: translateY(0);
}

@media (max-width: 768px) {
  .login-box {
    padding: 30px 20px;
    border-radius: 16px;
    width: 90%;
  }

  .logo-icon {
    width: 60px;
    height: 60px;
    font-size: 28px;
  }

  h2 {
    font-size: 18px;
    margin-bottom: 20px;
  }
}
</style>